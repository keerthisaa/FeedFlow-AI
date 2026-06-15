package com.example.data

import com.example.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

data class SupabaseSession(
    val accessToken: String?,
    val tokenType: String?,
    val userEmail: String,
    val userId: String,
    val isMock: Boolean = false
)

object SupabaseClient {

    private val client = OkHttpClient()
    private val JSON = "application/json; charset=utf-8".toMediaType()

    val baseUrl: String
        get() = try {
            BuildConfig.SUPABASE_URL
        } catch (e: Exception) {
            "https://your-project.supabase.co"
        }

    val anonKey: String
        get() = try {
            BuildConfig.SUPABASE_ANON_KEY
        } catch (e: Exception) {
            "your-supabase-public-anon-key"
        }

    fun isConfigured(): Boolean {
        val url = baseUrl
        val key = anonKey
        return url.isNotBlank() && !url.contains("your-project") &&
                key.isNotBlank() && !key.contains("your-supabase")
    }

    /**
     * Sign up a new user with email and password via Supabase endpoint.
     */
    suspend fun signUp(email: String, password: String): Result<SupabaseSession> {
        if (!isConfigured()) {
            // High-fidelity local simulation for local-first mode
            if (email.isBlank() || password.length < 6) {
                return Result.failure(Exception("Password must be at least 6 characters."))
            }
            val mockSession = SupabaseSession(
                accessToken = "mock_access_token_" + System.currentTimeMillis(),
                tokenType = "bearer",
                userEmail = email,
                userId = "local_uid_" + email.hashCode().toString(),
                isMock = true
            )
            return Result.success(mockSession)
        }

        val url = "$baseUrl/auth/v1/signup"
        val json = JSONObject().apply {
            put("email", email)
            put("password", password)
        }

        val request = Request.Builder()
            .url(url)
            .addHeader("apikey", anonKey)
            .addHeader("Content-Type", "application/json")
            .post(json.toString().toRequestBody(JSON))
            .build()

        return executeRequest(request, email)
    }

    /**
     * Log in with email and password.
     */
    suspend fun login(email: String, password: String): Result<SupabaseSession> {
        if (!isConfigured()) {
            if (email.isBlank() || password.length < 6) {
                return Result.failure(Exception("Invalid credentials. Try test@example.com / 123456"))
            }
            val mockSession = SupabaseSession(
                accessToken = "mock_access_token_" + System.currentTimeMillis(),
                tokenType = "bearer",
                userEmail = email,
                userId = "local_uid_" + email.hashCode().toString(),
                isMock = true
            )
            return Result.success(mockSession)
        }

        val url = "$baseUrl/auth/v1/token?grant_type=password"
        val json = JSONObject().apply {
            put("email", email)
            put("password", password)
        }

        val request = Request.Builder()
            .url(url)
            .addHeader("apikey", anonKey)
            .addHeader("Content-Type", "application/json")
            .post(json.toString().toRequestBody(JSON))
            .build()

        return executeRequest(request, email)
    }

    /**
     * Request a password reset recovery email from Supabase.
     */
    suspend fun requestPasswordReset(email: String): Result<Boolean> {
        if (!isConfigured()) {
            if (email.isBlank()) return Result.failure(Exception("Please provide a valid email."))
            return Result.success(true)
        }

        val url = "$baseUrl/auth/v1/recover"
        val json = JSONObject().apply {
            put("email", email)
        }

        val request = Request.Builder()
            .url(url)
            .addHeader("apikey", anonKey)
            .addHeader("Content-Type", "application/json")
            .post(json.toString().toRequestBody(JSON))
            .build()

        return try {
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    Result.success(true)
                } else {
                    val bodyString = response.body?.string() ?: ""
                    val errorMsg = try {
                        JSONObject(bodyString).getString("msg")
                    } catch (e: Exception) {
                        "Recovery failed with response code ${response.code}"
                    }
                    Result.failure(Exception(errorMsg))
                }
            }
        } catch (e: IOException) {
            Result.failure(e)
        }
    }

    private fun executeRequest(request: Request, defaultEmail: String): Result<SupabaseSession> {
        return try {
            client.newCall(request).execute().use { response ->
                val bodyString = response.body?.string() ?: ""
                if (response.isSuccessful) {
                    val jsonObj = JSONObject(bodyString)
                    val accessToken = jsonObj.optString("access_token")
                    val tokenType = jsonObj.optString("token_type")
                    val userObj = jsonObj.optJSONObject("user")
                    val userId = userObj?.optString("id") ?: "uid_" + defaultEmail.hashCode().toString()
                    val email = userObj?.optString("email") ?: defaultEmail

                    Result.success(
                        SupabaseSession(
                            accessToken = accessToken,
                            tokenType = tokenType,
                            userEmail = email,
                            userId = userId,
                            isMock = false
                        )
                    )
                } else {
                    val errorMsg = try {
                        val parsed = JSONObject(bodyString)
                        parsed.optString("error_description", parsed.optString("msg", "Authentication failed."))
                    } catch (e: Exception) {
                        "Failed with HTTP ${response.code}"
                    }
                    Result.failure(Exception(errorMsg))
                }
            }
        } catch (e: IOException) {
            Result.failure(e)
        }
    }
}

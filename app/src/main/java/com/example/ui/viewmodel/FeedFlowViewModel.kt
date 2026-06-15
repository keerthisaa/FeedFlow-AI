package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

class FeedFlowViewModel(application: Application) : AndroidViewModel(application) {

    private val db = FeedFlowDatabase.getDatabase(application)
    private val repository = FeedFlowRepository(db)

    // Reactive lists from database
    val interests: StateFlow<List<Interest>> = repository.interests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val logs: StateFlow<List<ActivityLog>> = repository.getRecentLogs(80)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val metrics: StateFlow<List<AnalyticsMetric>> = repository.metrics
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Navigation & Onboarding States
    private val _currentTab = MutableStateFlow("dashboard") // dashboard | activity | analytics | preferences | settings
    val currentTab: StateFlow<String> = _currentTab.asStateFlow()

    private val _isOnboarded = MutableStateFlow(false)
    val isOnboarded: StateFlow<Boolean> = _isOnboarded.asStateFlow()

    private val _onboardingStep = MutableStateFlow(1) // 1 to 4
    val onboardingStep: StateFlow<Int> = _onboardingStep.asStateFlow()

    // Supabase Session Management
    private val _sessionState = MutableStateFlow<SupabaseSession?>(null)
    val sessionState: StateFlow<SupabaseSession?> = _sessionState.asStateFlow()

    private val _supabaseUrlInput = MutableStateFlow(SupabaseClient.baseUrl)
    val supabaseUrlInput = _supabaseUrlInput.asStateFlow()

    private val _supabaseKeyInput = MutableStateFlow(SupabaseClient.anonKey)
    val supabaseKeyInput = _supabaseKeyInput.asStateFlow()

    // Light/Dark Theme preference toggling. The Light Theme is the default as per design policy
    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
        viewModelScope.launch {
            val themeModeName = if (_isDarkTheme.value) "Elegant Dark Mode" else "Soft Light Mode"
            repository.addLog("Theme preference toggled to $themeModeName.", "SYNC", "SUCCESS")
        }
    }

    fun setSupabaseConfig(url: String, key: String) {
        _supabaseUrlInput.value = url
        _supabaseKeyInput.value = key
        viewModelScope.launch {
            repository.addLog("Supabase endpoint registry modified in client configurations.", "SYNC", "SUCCESS")
        }
    }

    fun signUpWithSupabase(email: String, psw: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addLog("Executing web security signUp with Supabase API...", "SYNC", "RUNNING")
            val result = SupabaseClient.signUp(email, psw)
            if (result.isSuccess) {
                val session = result.getOrNull()
                _sessionState.value = session
                repository.addLog("Supabase user session registered: ${session?.userEmail}", "SYNC", "SUCCESS")
                onResult(true, "Authentication successful! Account registered via Supabase.")
            } else {
                val err = result.exceptionOrNull()?.message ?: "Sign up failed."
                repository.addLog("Supabase account creation failed: $err", "SYNC", "WARNING")
                onResult(false, err)
            }
        }
    }

    fun loginWithSupabase(email: String, psw: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addLog("Authorizing credentials against Supabase directory...", "SYNC", "RUNNING")
            val result = SupabaseClient.login(email, psw)
            if (result.isSuccess) {
                val session = result.getOrNull()
                _sessionState.value = session
                repository.addLog("Supabase session token retrieved: ${session?.userEmail}", "SYNC", "SUCCESS")
                onResult(true, "Authentication successful! Welcome back.")
            } else {
                val err = result.exceptionOrNull()?.message ?: "Login failed."
                repository.addLog("Supabase session recovery rejected: $err", "SYNC", "WARNING")
                onResult(false, err)
            }
        }
    }

    fun recoverPassword(email: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addLog("Triggering secure authentication recovery for $email...", "SYNC", "RUNNING")
            val result = SupabaseClient.requestPasswordReset(email)
            if (result.isSuccess) {
                repository.addLog("Sent password recovery email to $email using Supabase OTP", "SYNC", "SUCCESS")
                onResult(true, "Recovery email dispatched successfully.")
            } else {
                val err = result.exceptionOrNull()?.message ?: "Recovery failed."
                repository.addLog("Supabase password recovery failed: $err", "SYNC", "WARNING")
                onResult(false, err)
            }
        }
    }

    fun logOut() {
        val lastUser = _sessionState.value?.userEmail ?: "User"
        _sessionState.value = null
        viewModelScope.launch {
            repository.addLog("Active user $lastUser safely signed out.", "SYNC", "SUCCESS")
        }
    }

    // Active Engine configuration
    private val _isAutomationEnabled = MutableStateFlow(true)
    val isAutomationEnabled: StateFlow<Boolean> = _isAutomationEnabled.asStateFlow()

    private val _connectionStatus = MutableStateFlow("CONNECTED") // CONNECTING | CONNECTED | DISCONNECTED
    val connectionStatus: StateFlow<String> = _connectionStatus.asStateFlow()

    private val _isAIPressing = MutableStateFlow(false)
    val isAIPressing: StateFlow<Boolean> = _isAIPressing.asStateFlow()

    private val _notificationMessage = MutableStateFlow<String?>(null)
    val notificationMessage: StateFlow<String?> = _notificationMessage.asStateFlow()

    // Engine Simulation Job
    private var simulationJob: Job? = null

    init {
        viewModelScope.launch {
            // Seed database
            repository.seedDatabaseIfEmpty()
            // Start simulation
            startSimulationLoop()
        }
    }

    fun setTab(tab: String) {
        _currentTab.value = tab
    }

    fun setOnboarded(onboarded: Boolean) {
        _isOnboarded.value = onboarded
    }

    fun setOnboardingStep(step: Int) {
        _onboardingStep.value = step
    }

    fun toggleAutomation(enabled: Boolean) {
        _isAutomationEnabled.value = enabled
        viewModelScope.launch {
            if (enabled) {
                repository.addLog("Intelligent Automation engine resumed by user.", "SYNC", "SUCCESS")
                startSimulationLoop()
            } else {
                repository.addLog("Intelligent Automation engine paused by user.", "SYNC", "WARNING")
                simulationJob?.cancel()
            }
        }
    }

    fun setConnectionStatus(status: String) {
        _connectionStatus.value = status
        viewModelScope.launch {
            repository.addLog("Instagram link status modified: $status", "SYNC", "SUCCESS")
        }
    }

    fun updateInterestSelection(id: String, isSelected: Boolean) {
        viewModelScope.launch {
            repository.setInterestSelected(id, isSelected)
            val name = interests.value.find { it.id == id }?.name ?: id
            val action = if (isSelected) "Subscribed to" else "Unsubscribed from"
            repository.addLog("$action dynamic reinforcement for $name.", "OPTIMIZE", "SUCCESS")
        }
    }

    fun updateInterestWeight(id: String, weight: Float) {
        viewModelScope.launch {
            repository.setInterestWeight(id, weight)
            val name = interests.value.find { it.id == id }?.name ?: id
            repository.addLog("Adjusted feed reinforcement weight for $name to ${(weight * 100).toInt()}%.", "FILTER", "SUCCESS")
        }
    }

    fun triggerOneOffOptimization() {
        viewModelScope.launch {
            repository.addLog("Manual optimization cycle triggered.", "OPTIMIZE", "RUNNING")
            delay(1500)
            val active = interests.value.filter { it.isSelected }
            if (active.isEmpty()) {
                repository.addLog("Manual optimization completed. (No active categories to reinforce)", "OPTIMIZE", "WARNING")
            } else {
                val target = active.random()
                repository.addLog("Successfully optimized feed vectors for '${target.name}' with tag boost.", "OPTIMIZE", "SUCCESS")
                triggerNotification("Successfully reinforced feeds for ${target.name}!")
            }
        }
    }

    fun promptCustomAIIntent(intent: String) {
        if (intent.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            _isAIPressing.value = true
            repository.addLog("Analyzing user-defined AI persona request: \"$intent\"", "SYNC", "RUNNING")
            
            val geminiResult = callGeminiAPI(intent)
            
            if (geminiResult != null) {
                // Succeeded! Add to database and select them
                db.runInTransaction {
                    viewModelScope.launch(Dispatchers.IO) {
                        for (item in geminiResult) {
                            db.interestDao().insertAll(listOf(item))
                            repository.addLog("Extracted custom AI feed category: ${item.name}", "OPTIMIZE", "SUCCESS")
                        }
                    }
                }
                triggerNotification("AI generated ${geminiResult.size} custom interests for you!")
            } else {
                // Fallback simulation if offline or error
                delay(2000)
                val cleanWord = intent.trim().take(15) + "..."
                val fallbackItem = Interest(
                    id = "ai_" + System.currentTimeMillis().toString().takeLast(5),
                    name = "Custom: $cleanWord",
                    category = "AI Extracted",
                    weight = 0.9f,
                    isSelected = true,
                    logoChar = "🧠"
                )
                db.interestDao().insertAll(listOf(fallbackItem))
                repository.addLog("Simulated AI intent translation parsed: \"$intent\"", "OPTIMIZE", "SUCCESS")
                triggerNotification("Created custom interest: $cleanWord")
            }
            _isAIPressing.value = false
        }
    }

    fun dismissNotification() {
        _notificationMessage.value = null
    }

    private fun triggerNotification(msg: String) {
        _notificationMessage.value = msg
    }

    fun clearLogs() {
        viewModelScope.launch {
            repository.clearLogs()
        }
    }

    // Standard Gemini Rest implementation as instructed in gemini-api skill
    private suspend fun callGeminiAPI(intent: String): List<Interest>? {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return null
        }

        val client = OkHttpClient()
        val mediaType = "application/json".toMediaType()

        val prompt = """
            The user wants to personalize their Instagram feed. Their raw input intent is: "$intent".
            Return exactly 3 relevant and focused categories/interests they want to see, formatted as a JSON array of objects.
            Each object must represent a Jetpack Room Entity of Interest inside database:
            - id: lowercase string, e.g. "python_dev", "healthy_baking", "minimalist_design"
            - name: Short human name, e.g. "Python Development", "Healthy Baking", "Minimalist Design"
            - category: Tag category like "Tech", "Food", "Design", "Business", "Hobbies"
            - logoChar: One emoji that describes this.
            
            Format response strictly as a JSON list. Do not code block wrap. Return ONLY the array:
            [{"id":"id1","name":"Name 1","category":"Category","logoChar":"🚀","weight":0.8,"isSelected":true}]
        """.trimIndent()

        val requestBodyJson = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", prompt)
                        })
                    })
                })
            })
        }

        val request = okhttp3.Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
            .post(requestBodyJson.toString().toRequestBody(mediaType))
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val bodyString = response.body?.string() ?: return null
                
                val rootJson = JSONObject(bodyString)
                val candidates = rootJson.getJSONArray("candidates")
                val textResponse = candidates.getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")

                // Extract array from possible markdown blocks
                val jsonStartIndex = textResponse.indexOf("[")
                val jsonEndIndex = textResponse.lastIndexOf("]") + 1
                if (jsonStartIndex == -1 || jsonEndIndex == -1) return null
                val jsonArrayOnly = textResponse.substring(jsonStartIndex, jsonEndIndex)

                val array = JSONArray(jsonArrayOnly)
                val list = mutableListOf<Interest>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        Interest(
                            id = obj.getString("id"),
                            name = obj.getString("name"),
                            category = obj.getString("category"),
                            weight = if (obj.has("weight")) obj.getDouble("weight").toFloat() else 0.8f,
                            isSelected = true,
                            logoChar = if (obj.has("logoChar")) obj.getString("logoChar") else "✨"
                        )
                    )
                }
                return list
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    // Engine cycle worker loop utilizing the advanced PersonalizationEngine
    private fun startSimulationLoop() {
        simulationJob?.cancel()
        simulationJob = viewModelScope.launch(Dispatchers.IO) {
            while (true) {
                delay(12000) // Sleep/run cycle
                if (!_isAutomationEnabled.value) break

                val rawInterests = interests.value
                val active = rawInterests.filter { it.isSelected }
                
                if (active.isNotEmpty()) {
                    // 1. Build Dynamic Interest Graph using relation weighting
                    val interestGraph = PersonalizationEngine.buildInterestGraph(rawInterests)
                    
                    // 2. Fetch live inflow simulated feeds
                    val incomingPosts = PersonalizationEngine.getSimulatedInflow()
                    if (incomingPosts.isNotEmpty()) {
                        // Score a random incoming post using the advanced scoring logic
                        val targetPost = incomingPosts.random()
                        val profile = UserProfile(
                            userId = _sessionState.value?.userId ?: "anonymous_user",
                            focusLevel = 0.82f,
                            biasFactor = 0.15f
                        )
                        
                        val signal = PersonalizationEngine.calculateAlignmentScore(targetPost, profile, interestGraph)
                        
                        // Formulate a beautiful logging outcome showing the mathematical result
                        val logMsg = when (signal.decision) {
                            "PRIORITIZE" -> "🚨 PRIORITY RANK: Inbound feed from ${signal.contentItem.author} matched active interests flawlessly! Weighted match score: ${String.format("%.1f", signal.finalScore)}%."
                            "REINFORCE" -> "✨ TAG ALIGNMENT: Content by ${signal.contentItem.author} successfully reinforced. ExactMatch: ${String.format("%.1f", signal.exactMatchScore)}% | GraphBoost: ${String.format("%.1f", signal.graphBoostScore)}%."
                            "PASS" -> "☕ SYSTEM PASS: Content by ${signal.contentItem.author} passed without optimization (Score: ${String.format("%.1f", signal.finalScore)}%)."
                            else -> "🛡️ SIGNAL MUTED: Feed by ${signal.contentItem.author} was filtered automatically. Match score was ${String.format("%.1f", signal.finalScore)}% (below safety threshold)."
                        }
                        
                        val logStatus = if (signal.decision == "MUTED") "WARNING" else "SUCCESS"
                        repository.addLog(logMsg, "OPTIMIZE", logStatus)

                        // 3. Increment historical metrics progressively with actual data
                        val currentMetrics = metrics.value
                        if (currentMetrics.isNotEmpty()) {
                            val last = currentMetrics.last()
                            val scoreDelta = if (signal.decision == "PRIORITIZE" || signal.decision == "REINFORCE") 0.18f else -0.05f
                            val newScore = (last.personalizationScore + scoreDelta).coerceIn(40.0f, 99.4f)
                            val newVolume = last.volumeProcessed + 1
                            val newReduced = last.noiseReduced + (if (signal.decision == "MUTED") 1 else 0)

                            db.analyticsMetricDao().insertMetric(
                                AnalyticsMetric(
                                    timestamp = System.currentTimeMillis(),
                                    personalizationScore = newScore,
                                    volumeProcessed = newVolume,
                                    noiseReduced = newReduced
                                )
                            )
                        }
                    }
                } else {
                    repository.addLog("No active personalization tags selected. Recommendation optimization resting.", "SYNC", "WARNING")
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        simulationJob?.cancel()
    }
}

package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.*
import com.example.ui.viewmodel.FeedFlowViewModel

enum class AuthMode {
    LOGIN, SIGN_UP, RECOVER
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupabaseAuthScreen(
    viewModel: FeedFlowViewModel,
    modifier: Modifier = Modifier
) {
    var mode by remember { mutableStateOf(AuthMode.LOGIN) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    
    var infoMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val isDark by viewModel.isDarkTheme.collectAsStateWithLifecycle()

    // Determine typography/palette colors based on current mode
    val primaryText = if (isDark) DarkPrimaryText else LightPrimaryText
    val secondaryText = if (isDark) DarkSecondaryText else LightSecondaryText
    val background = if (isDark) DarkBackground else LightBackground
    val cardBackground = if (isDark) DarkCards else LightCards
    val borderCol = if (isDark) DarkBorders else LightBorders
    val accentColor = if (isDark) DarkPrimaryAccent else LightPrimaryAccent
    val secondaryAccent = if (isDark) DarkSecondaryAccent else LightSecondaryAccent
    val dangerColor = if (isDark) DarkDanger else LightDanger
    val successColor = if (isDark) DarkSuccess else LightSuccess

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = background,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(accentColor)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (isDark) Color.Black else Color.White,
                                modifier = Modifier.size(16.dp).align(Alignment.Center)
                            )
                        }
                        Text(
                            text = "FeedFlow Secure",
                            color = primaryText,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.toggleTheme() },
                        modifier = Modifier.testTag("auth_theme_toggle")
                    ) {
                        Icon(
                            imageVector = if (isDark) Icons.Default.Settings else Icons.Default.Star,
                            contentDescription = "Toggle Theme",
                            tint = primaryText
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = primaryText
                )
            )
        }
    ) { padValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padValues)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .animateContentSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Display
                Text(
                    text = when (mode) {
                        AuthMode.LOGIN -> "Welcome back"
                        AuthMode.SIGN_UP -> "Create secure account"
                        AuthMode.RECOVER -> "Reset your key"
                    },
                    color = primaryText,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    letterSpacing = (-0.5).sp
                )

                Text(
                    text = when (mode) {
                        AuthMode.LOGIN -> "Enter your credentials to restore your personal feed graphs."
                        AuthMode.SIGN_UP -> "Initialize dynamic filters synced safely on private database streams."
                        AuthMode.RECOVER -> "Supabase will route a recovery verification email shortly."
                    },
                    color = secondaryText,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Beautiful, tactile floating input card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .border(BorderStroke(1.dp, borderCol), RoundedCornerShape(28.dp)),
                    colors = CardDefaults.cardColors(containerColor = cardBackground),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Email Field
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it; errorMessage = null; infoMessage = null },
                            label = { Text("Email address") },
                            placeholder = { Text("e.g. test@example.com") },
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accentColor,
                                unfocusedBorderColor = borderCol,
                                focusedLabelColor = accentColor,
                                unfocusedLabelColor = secondaryText,
                                focusedTextColor = primaryText,
                                unfocusedTextColor = primaryText,
                                focusedContainerColor = background,
                                unfocusedContainerColor = background
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("auth_email_input")
                        )

                        // Password Field (Hidden in Recovery mode)
                        if (mode != AuthMode.RECOVER) {
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it; errorMessage = null; infoMessage = null },
                                label = { Text("Password") },
                                leadingIcon = { Icon(Icons.Default.Lock, null, tint = secondaryText) },
                                trailingIcon = {
                                    IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                        Icon(
                                            imageVector = if (isPasswordVisible) Icons.Default.Search else Icons.Default.Lock,
                                            contentDescription = "Toggle password view",
                                            tint = secondaryText
                                        )
                                    }
                                },
                                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = accentColor,
                                    unfocusedBorderColor = borderCol,
                                    focusedLabelColor = accentColor,
                                    unfocusedLabelColor = secondaryText,
                                    focusedTextColor = primaryText,
                                    unfocusedTextColor = primaryText,
                                    focusedContainerColor = background,
                                    unfocusedContainerColor = background
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("auth_password_input")
                            )
                        }

                        // Confirm Password (Sign up only)
                        if (mode == AuthMode.SIGN_UP) {
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it; errorMessage = null },
                                label = { Text("Confirm Password") },
                                leadingIcon = { Icon(Icons.Default.Lock, null, tint = secondaryText) },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = accentColor,
                                    unfocusedBorderColor = borderCol,
                                    focusedLabelColor = accentColor,
                                    unfocusedLabelColor = secondaryText,
                                    focusedTextColor = primaryText,
                                    unfocusedTextColor = primaryText,
                                    focusedContainerColor = background,
                                    unfocusedContainerColor = background
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("auth_confirm_password_input")
                            )
                        }

                        // Status Alerts
                        if (errorMessage != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = dangerColor.copy(alpha = 0.1f),
                                border = BorderStroke(1.dp, dangerColor.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.Warning, null, tint = dangerColor, modifier = Modifier.size(16.dp))
                                    Text(text = errorMessage!!, color = dangerColor, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }

                        if (infoMessage != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = successColor.copy(alpha = 0.1f),
                                border = BorderStroke(1.dp, successColor.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, null, tint = successColor, modifier = Modifier.size(16.dp))
                                    Text(text = infoMessage!!, color = successColor, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }

                        // Submit Button
                        Button(
                            onClick = {
                                if (email.isBlank()) {
                                    errorMessage = "Email cannot be empty."
                                    return@Button
                                }
                                if (mode != AuthMode.RECOVER && password.isBlank()) {
                                    errorMessage = "Password cannot be empty."
                                    return@Button
                                }
                                if (mode == AuthMode.SIGN_UP && password != confirmPassword) {
                                    errorMessage = "Passwords do not match."
                                    return@Button
                                }

                                isLoading = true
                                errorMessage = null
                                infoMessage = null

                                when (mode) {
                                    AuthMode.LOGIN -> {
                                        viewModel.loginWithSupabase(email, password) { success, msg ->
                                            isLoading = false
                                            if (success) {
                                                infoMessage = msg
                                            } else {
                                                errorMessage = msg
                                            }
                                        }
                                    }
                                    AuthMode.SIGN_UP -> {
                                        viewModel.signUpWithSupabase(email, password) { success, msg ->
                                            isLoading = false
                                            if (success) {
                                                infoMessage = msg
                                            } else {
                                                errorMessage = msg
                                            }
                                        }
                                    }
                                    AuthMode.RECOVER -> {
                                        viewModel.recoverPassword(email) { success, msg ->
                                            isLoading = false
                                            if (success) {
                                                infoMessage = msg
                                            } else {
                                                errorMessage = msg
                                            }
                                        }
                                    }
                                }
                            },
                            enabled = !isLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("auth_submit_button")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                            } else {
                                Text(
                                    text = when (mode) {
                                        AuthMode.LOGIN -> "Access Account"
                                        AuthMode.SIGN_UP -> "Initialize Credentials"
                                        AuthMode.RECOVER -> "Dispatch Reset Email"
                                    },
                                    color = if (isDark) Color.Black else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }

                // Sub controls / Footer Links
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (mode) {
                            AuthMode.LOGIN -> "Missing account? Sign Up"
                            AuthMode.SIGN_UP -> "Have credentials? Sign In"
                            AuthMode.RECOVER -> "Back to Sign In"
                        },
                        color = secondaryAccent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable {
                                mode = when (mode) {
                                    AuthMode.LOGIN -> AuthMode.SIGN_UP
                                    AuthMode.SIGN_UP -> AuthMode.LOGIN
                                    AuthMode.RECOVER -> AuthMode.LOGIN
                                }
                                errorMessage = null
                                infoMessage = null
                            }
                            .padding(8.dp)
                            .testTag("auth_toggle_mode_link")
                    )

                    if (mode == AuthMode.LOGIN) {
                        Text(
                            text = "Lost password?",
                            color = secondaryText,
                            fontSize = 13.sp,
                            modifier = Modifier
                                .clickable {
                                    mode = AuthMode.RECOVER
                                    errorMessage = null
                                    infoMessage = null
                                }
                                .padding(8.dp)
                                .testTag("auth_forgot_password_link")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Informational prompt explaining RLS row level security setup
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = cardBackground.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, borderCol.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Lock, null, tint = accentColor, modifier = Modifier.size(16.dp))
                            Text("Database Encryption Alert", color = primaryText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Your telemetry signals are guarded behind strict PostgreSQL Row-Level Security (RLS) policies. Only matching authenticated JWT tokens possess select/update rights.",
                            color = secondaryText,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    }
}

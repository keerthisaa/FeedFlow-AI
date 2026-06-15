package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.FeedFlowViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: FeedFlowViewModel = viewModel()
            val isDark by viewModel.isDarkTheme.collectAsStateWithLifecycle()
            val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
            val isOnboarded by viewModel.isOnboarded.collectAsStateWithLifecycle()
            val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
            val notificationMessage by viewModel.notificationMessage.collectAsStateWithLifecycle()

            MyApplicationTheme(darkTheme = isDark) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    if (sessionState == null) {
                        SupabaseAuthScreen(viewModel = viewModel)
                    } else if (!isOnboarded) {
                        OnboardingScreen(viewModel = viewModel)
                    } else {
                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            bottomBar = {
                                NavigationBar(
                                    modifier = Modifier
                                        .windowInsetsPadding(WindowInsets.navigationBars)
                                        .testTag("bottom_nav_bar"),
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 6.dp
                                ) {
                                    val activeColor = MaterialTheme.colorScheme.primary
                                    val inactiveColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                    val itemColors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = if (isDark) Color.Black else Color.White,
                                        selectedTextColor = activeColor,
                                        indicatorColor = activeColor,
                                        unselectedIconColor = inactiveColor,
                                        unselectedTextColor = inactiveColor
                                    )

                                    // 1. Dashboard Console
                                    NavigationBarItem(
                                        selected = currentTab == "dashboard",
                                        onClick = { viewModel.setTab("dashboard") },
                                        icon = { Icon(Icons.Default.Home, contentDescription = "Console") },
                                        label = { Text("DASH", fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp) },
                                        colors = itemColors,
                                        modifier = Modifier.testTag("nav_tab_dashboard")
                                    )

                                    // 2. Activity Timeline
                                    NavigationBarItem(
                                        selected = currentTab == "activity",
                                        onClick = { viewModel.setTab("activity") },
                                        icon = { Icon(Icons.Default.List, contentDescription = "Telemetry") },
                                        label = { Text("LOGS", fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp) },
                                        colors = itemColors,
                                        modifier = Modifier.testTag("nav_tab_activity")
                                    )

                                    // 3. Analytics Highlights
                                    NavigationBarItem(
                                        selected = currentTab == "analytics",
                                        onClick = { viewModel.setTab("analytics") },
                                        icon = { Icon(Icons.Default.Star, contentDescription = "Analytics") },
                                        label = { Text("STATS", fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp) },
                                        colors = itemColors,
                                        modifier = Modifier.testTag("nav_tab_analytics")
                                    )

                                    // 4. Preferences Tuning
                                    NavigationBarItem(
                                        selected = currentTab == "preferences",
                                        onClick = { viewModel.setTab("preferences") },
                                        icon = { Icon(Icons.Default.Edit, contentDescription = "Tuning") },
                                        label = { Text("PREFS", fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp) },
                                        colors = itemColors,
                                        modifier = Modifier.testTag("nav_tab_preferences")
                                    )

                                    // 5. Settings Configuration
                                    NavigationBarItem(
                                        selected = currentTab == "settings",
                                        onClick = { viewModel.setTab("settings") },
                                        icon = { Icon(Icons.Default.Settings, contentDescription = "System") },
                                        label = { Text("SET", fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp) },
                                        colors = itemColors,
                                        modifier = Modifier.testTag("nav_tab_settings")
                                    )
                                }
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                                    .statusBarsPadding()
                            ) {
                                // Content Router
                                Crossfade(targetState = currentTab, label = "TabSwitchView") { tab ->
                                    when (tab) {
                                        "dashboard" -> DashboardTabScreen(viewModel = viewModel) { targetTab ->
                                            viewModel.setTab(targetTab)
                                        }
                                        "activity" -> ActivityTabScreen(viewModel = viewModel)
                                        "analytics" -> AnalyticsTabScreen(viewModel = viewModel)
                                        "preferences" -> PreferencesTabScreen(viewModel = viewModel)
                                        "settings" -> SettingsTabScreen(viewModel = viewModel)
                                    }
                                }
                            }
                        }
                    }

                    // Floating Alerts / Success Banners at the top
                    AnimatedVisibility(
                        visible = notificationMessage != null,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 40.dp)
                            .padding(horizontal = 24.dp)
                    ) {
                        notificationMessage?.let { msg ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ElectricPurple,
                                tonalElevation = 12.dp,
                                shadowElevation = 12.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Info, contentDescription = null, tint = Color.White)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = msg,
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.dismissNotification() },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Dismiss status notification",
                                            tint = Color.White.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                            }
                            
                            // Auto dismiss notification banner after 3 seconds
                            LaunchedEffect(msg) {
                                delay(3000)
                                viewModel.dismissNotification()
                            }
                        }
                    }
                }
            }
        }
    }
}

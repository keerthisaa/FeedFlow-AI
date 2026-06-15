package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ActivityLog
import com.example.data.AnalyticsMetric
import com.example.data.Interest
import com.example.ui.theme.*
import com.example.ui.viewmodel.FeedFlowViewModel
import java.text.SimpleDateFormat
import java.util.*

// ==========================================
// ONBOARDING VIEW
// ==========================================
@Composable
fun OnboardingScreen(
    viewModel: FeedFlowViewModel,
    modifier: Modifier = Modifier
) {
    val step by viewModel.onboardingStep.collectAsStateWithLifecycle()
    val interests by viewModel.interests.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
            .systemBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Indicator
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                for (i in 1..4) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .padding(horizontal = 4.dp)
                            .clip(CircleShape)
                            .background(if (i <= step) ElectricPurple else BorderSlate)
                    )
                }
            }

            // Step Content
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Crossfade(targetState = step, label = "OnboardingTransition") { targetStep ->
                    when (targetStep) {
                        1 -> OnboardingStepVision()
                        2 -> OnboardingStepInterests(interests) { id, isSelected ->
                            viewModel.updateInterestSelection(id, isSelected)
                        }
                        3 -> OnboardingStepEngine()
                        4 -> OnboardingStepActivation()
                    }
                }
            }

            // Footer Navigation Controls
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 1) {
                    TextButton(
                        onClick = { viewModel.setOnboardingStep(step - 1) },
                        modifier = Modifier.testTag("onboarding_back_button")
                    ) {
                        Text("Back", color = SubtitleGray, fontSize = 16.sp)
                    }
                } else {
                    Spacer(modifier = Modifier.width(80.dp))
                }

                Button(
                    onClick = {
                        if (step < 4) {
                            viewModel.setOnboardingStep(step + 1)
                        } else {
                            viewModel.setOnboarded(true)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("onboarding_next_button")
                ) {
                    Text(
                        text = if (step == 4) "Deploy System" else "Continue",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.0.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun OnboardingStepVision() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(140.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(ElectricPurple.copy(alpha = 0.4f), Color.Transparent)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                imageVector = Icons.Default.Edit,
                contentDescription = null,
                modifier = Modifier.size(72.dp),
                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(ElectricPurple)
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = "Take control of your recommendations.",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center,
                lineHeight = 36.sp
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "FeedFlow executes intelligent, real-time background personalization directly for your Instagram interests, removing noise and amplifying value automatically.",
            style = MaterialTheme.typography.bodyLarge.copy(
                color = SubtitleGray,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
        )
    }
}

@Composable
fun OnboardingStepInterests(
    interests: List<Interest>,
    onInterestToggle: (String, Boolean) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = "Select your priority interests",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "FeedFlow's automation engine is tuned into these topics.",
            style = MaterialTheme.typography.bodyMedium.copy(color = SubtitleGray),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(interests) { interest ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (interest.isSelected) ElectricPurple.copy(alpha = 0.15f) else ElevatedCharcoal)
                        .border(
                            width = 1.dp,
                            color = if (interest.isSelected) ElectricPurple else BorderSlate,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { onInterestToggle(interest.id, !interest.isSelected) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = BorderSlate,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(interest.logoChar, fontSize = 18.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(interest.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(interest.category, color = SubtitleGray, fontSize = 12.sp)
                        }
                    }
                    Checkbox(
                        checked = interest.isSelected,
                        onCheckedChange = { onInterestToggle(interest.id, it) },
                        colors = CheckboxDefaults.colors(checkedColor = ElectricPurple)
                    )
                }
            }
        }
    }
}

@Composable
fun OnboardingStepEngine() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(16.dp)
    ) {
        Text(
            text = "Continuous Optimization Loop",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "How the personalization is reinforced:",
            style = MaterialTheme.typography.bodyMedium.copy(color = SubtitleGray)
        )
        Spacer(modifier = Modifier.height(32.dp))

        // Visual Pipeline representing flow
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(ElevatedCharcoal)
                .border(1.dp, BorderSlate, RoundedCornerShape(20.dp))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FlowBoxLine("1. Define Interests", "Assign raw weight parameters to selected topics.", ElectricCyan)
            Text("↓", color = SubtitleGray, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            FlowBoxLine("2. Automation Sweeper", "Background processes scan recommendation logs.", IndigoAccent)
            Text("↓", color = SubtitleGray, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            FlowBoxLine("3. Gemini Refinement", "Calculates optimal hashtag weight mutations.", ElectricPurple)
        }
    }
}

@Composable
fun FlowBoxLine(title: String, desc: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(8.dp).clip(CircleShape).background(color)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(desc, color = SubtitleGray, fontSize = 13.sp)
        }
    }
}

@Composable
fun OnboardingStepActivation() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(NeonGreen.copy(alpha = 0.15f))
                .border(2.dp, NeonGreen, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = NeonGreen,
                modifier = Modifier.size(64.dp)
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = "System Ready for Launch",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "The background simulation scheduler has been established. You can now access full personalization scores, live engine execution logs, custom AI prompt inputs and historic category weights.",
            style = MaterialTheme.typography.bodyLarge.copy(color = SubtitleGray, textAlign = TextAlign.Center, lineHeight = 24.sp)
        )
    }
}

// ==========================================
// MAIN DASHBOARD TAB VIEW
// ==========================================
@Composable
fun DashboardTabScreen(
    viewModel: FeedFlowViewModel,
    onTabRequest: (String) -> Unit
) {
    val interests by viewModel.interests.collectAsStateWithLifecycle()
    val logs by viewModel.logs.collectAsStateWithLifecycle()
    val metrics by viewModel.metrics.collectAsStateWithLifecycle()
    val isAutoEnabled by viewModel.isAutomationEnabled.collectAsStateWithLifecycle()
    val connStatus by viewModel.connectionStatus.collectAsStateWithLifecycle()

    var triggerProgress by remember { mutableStateOf(false) }
    val progressAnim = remember { Animatable(0f) }

    LaunchedEffect(triggerProgress) {
        if (triggerProgress) {
            progressAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1500, easing = LinearEasing)
            )
            triggerProgress = false
            progressAnim.snapTo(0f)
        }
    }

    val activeInterestsCount = interests.count { it.isSelected }
    val latestMetric = metrics.lastOrNull()
    val perfScore = latestMetric?.personalizationScore ?: 91.5f

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp, top = 16.dp)
    ) {
        // Welcome Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "FeedFlow Console",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Instagram Personalization Engine",
                        color = SubtitleGray,
                        fontSize = 14.sp
                    )
                }

                // Small Status Badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when (connStatus) {
                        "CONNECTED" -> NeonGreen.copy(alpha = 0.15f)
                        "CONNECTING" -> WarningAmber.copy(alpha = 0.15f)
                        else -> SubtitleGray.copy(alpha = 0.15f)
                    },
                    border = BorderStroke(
                        width = 1.dp,
                        color = when (connStatus) {
                            "CONNECTED" -> NeonGreen
                            "CONNECTING" -> WarningAmber
                            else -> SubtitleGray
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    when (connStatus) {
                                        "CONNECTED" -> NeonGreen
                                        "CONNECTING" -> WarningAmber
                                        else -> SubtitleGray
                                    }
                                )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = connStatus,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Hero Score Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(ElevatedCharcoal)
                    .border(1.dp, BorderSlate, RoundedCornerShape(28.dp))
                    .padding(24.dp)
            ) {
                // Background subtle ambient glow
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 50.dp, y = (-50).dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(ElectricPurple.copy(alpha = 0.12f), Color.Transparent)
                            )
                        )
                )

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PERSONALIZATION SCORE",
                            color = SubtitleGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        // Live badge
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = NeonGreen.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(NeonGreen)
                                )
                                Text(
                                    text = "LIVE ENGINE",
                                    color = NeonGreen,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.height(IntrinsicSize.Min)
                    ) {
                        Text(
                            text = String.format("%.0f", perfScore),
                            color = Color.White,
                            fontSize = 62.sp,
                            fontWeight = FontWeight.Black,
                            lineHeight = 62.sp
                        )
                        Text(
                            text = "%",
                            color = ElectricPurple,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Feed optimization is performing 12% better than last week under persistent local intelligence constraints.",
                        color = SubtitleGray,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // Active Automation Tuning Widget
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(ElevatedCharcoal)
                    .border(1.dp, BorderSlate, RoundedCornerShape(24.dp))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (isAutoEnabled) ElectricPurple.copy(alpha = 0.15f) else BorderSlate),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            tint = if (isAutoEnabled) ElectricPurple else SubtitleGray,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Intelligent Automation Engine",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = if (isAutoEnabled) "Active swarming running" else "Paused by user preference",
                            color = if (isAutoEnabled) NeonGreen else SubtitleGray,
                            fontSize = 12.sp
                        )
                    }
                }
                Switch(
                    checked = isAutoEnabled,
                    onCheckedChange = { viewModel.toggleAutomation(it) },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ElectricPurple),
                    modifier = Modifier.testTag("automation_switch")
                )
            }
        }

        // Bento Middle Row: Grid of 2 key analytics stats
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Stat 1: Actions Taken
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(28.dp))
                        .background(ElevatedCharcoal)
                        .border(1.dp, BorderSlate, RoundedCornerShape(28.dp))
                        .padding(20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ElectricCyan.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "${latestMetric?.volumeProcessed ?: 842}",
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 30.sp
                        )
                        Text(
                            text = "Actions Taken",
                            color = SubtitleGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Stat 2: System Health
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(28.dp))
                        .background(ElevatedCharcoal)
                        .border(1.dp, BorderSlate, RoundedCornerShape(28.dp))
                        .padding(20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(WarningAmber.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = WarningAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            // Dynamic Equalizer Indicator
                            Row(
                                modifier = Modifier.height(18.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Box(modifier = Modifier.width(3.dp).height(8.dp).background(SubtitleGray.copy(alpha = 0.3f)))
                                Box(modifier = Modifier.width(3.dp).height(12.dp).background(SubtitleGray.copy(alpha = 0.3f)))
                                Box(modifier = Modifier.width(3.dp).height(10.dp).background(WarningAmber))
                                Box(modifier = Modifier.width(3.dp).height(16.dp).background(WarningAmber))
                            }
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "High",
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 30.sp
                        )
                        Text(
                            text = "System Health",
                            color = SubtitleGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Immediate One-off Tag Sweep Control
        item {
            Button(
                onClick = {
                    triggerProgress = true
                    viewModel.triggerOneOffOptimization()
                },
                enabled = !triggerProgress,
                colors = ButtonDefaults.buttonColors(containerColor = ElevatedCharcoal),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, BorderSlate),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("manual_sweep_button")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (triggerProgress) {
                        CircularProgressIndicator(
                            color = ElectricPurple,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Scanning Feeds...",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(Icons.Default.Star, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Execute Quick Feed Sweep",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Consolidated Bento Activity Block
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp)),
                colors = CardDefaults.cardColors(containerColor = ElevatedCharcoal),
                border = BorderStroke(1.dp, BorderSlate)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Activity",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        TextButton(
                            onClick = { onTabRequest("activity") },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("View All", color = ElectricPurple, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    if (logs.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No recent optimization cycles logged.", color = SubtitleGray, fontSize = 12.sp)
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            logs.take(3).forEach { log ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.5f))
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when (log.type) {
                                                    "SYNC" -> ElectricCyan.copy(alpha = 0.15f)
                                                    "FILTER" -> WarningAmber.copy(alpha = 0.15f)
                                                    else -> ElectricPurple.copy(alpha = 0.15f)
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = when (log.type) {
                                                "SYNC" -> Icons.Default.Refresh
                                                "FILTER" -> Icons.Default.Close
                                                else -> Icons.Default.Star
                                            },
                                            contentDescription = null,
                                            tint = when (log.type) {
                                                "SYNC" -> ElectricCyan
                                                "FILTER" -> WarningAmber
                                                else -> ElectricPurple
                                            },
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = log.message,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(log.timestamp)),
                                            color = SubtitleGray,
                                            fontSize = 10.sp
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = NeonGreen,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// ACTIVITY TIMELINE VIEW
// ==========================================
@Composable
fun ActivityTabScreen(
    viewModel: FeedFlowViewModel
) {
    val logs by viewModel.logs.collectAsStateWithLifecycle()
    val isAutoEnabled by viewModel.isAutomationEnabled.collectAsStateWithLifecycle()

    Column(
         modifier = Modifier
             .fillMaxSize()
             .background(MaterialTheme.colorScheme.background)
             .padding(horizontal = 20.dp)
     ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Optimization Logs",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isAutoEnabled) "Live engine telemetry active" else "Automation sweep suspended",
                    color = if (isAutoEnabled) NeonGreen else SubtitleGray,
                    fontSize = 12.sp
                )
            }
            IconButton(
                onClick = { viewModel.clearLogs() },
                modifier = Modifier.testTag("clear_logs_button")
            ) {
                Icon(Icons.Default.Delete, contentDescription = "Clear telemetry logs", tint = SubtitleGray)
            }
        }

        if (logs.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = SubtitleGray, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No optimization logs collected yet.", color = SubtitleGray, fontSize = 14.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(logs) { log ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(ElevatedCharcoal)
                            .border(1.dp, BorderSlate, RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    when (log.type) {
                                        "SYNC" -> ElectricCyan.copy(alpha = 0.15f)
                                        "FILTER" -> WarningAmber.copy(alpha = 0.15f)
                                        else -> ElectricPurple.copy(alpha = 0.15f)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (log.type) {
                                    "SYNC" -> Icons.Default.Refresh
                                    "FILTER" -> Icons.Default.Close
                                    else -> Icons.Default.Star
                                },
                                contentDescription = null,
                                tint = when (log.type) {
                                    "SYNC" -> ElectricCyan
                                    "FILTER" -> WarningAmber
                                    else -> ElectricPurple
                                },
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = log.type,
                                    color = when (log.type) {
                                        "SYNC" -> ElectricCyan
                                        "FILTER" -> WarningAmber
                                        else -> ElectricPurple
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                val timeStr = SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault()).format(Date(log.timestamp))
                                Text(
                                    text = timeStr,
                                    color = SubtitleGray,
                                    fontSize = 10.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = log.message,
                                color = Color.White,
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(5.dp).clip(CircleShape).background(NeonGreen)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("On-Device Verified", color = SubtitleGray, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// ANALYTICS TREND VIEW + CUSTOM CANVAS GRAPH
// ==========================================
@Composable
fun AnalyticsTabScreen(
    viewModel: FeedFlowViewModel
) {
    val metrics by viewModel.metrics.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp, top = 16.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                Text(
                    text = "Personalization Analytics",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Score acceleration and filter metrics",
                    color = SubtitleGray,
                    fontSize = 12.sp
                )
            }
        }

        // Custom M3 Canvas Area Graph !
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = ElevatedCharcoal),
                border = BorderStroke(1.dp, BorderSlate)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Tag Customization Alignment Target",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "91.5% average precision score",
                        color = ElectricPurple,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    // Draw Graph
                    CustomM3AreaChart(metrics)

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Day -6", color = SubtitleGray, fontSize = 10.sp)
                        Text("Day -3", color = SubtitleGray, fontSize = 10.sp)
                        Text("Today", color = SubtitleGray, fontSize = 10.sp)
                    }
                }
            }
        }

        // Bottom Grid metrics
        item {
            val totalSaved = metrics.lastOrNull()?.noiseReduced ?: 502
            val totalPr = metrics.lastOrNull()?.volumeProcessed ?: 842
            val percent = if (totalPr > 0) (totalSaved.toFloat() / totalPr.toFloat() * 100).toInt() else 60

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Secondary Card 1
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ElevatedCharcoal)
                        .border(1.dp, BorderSlate, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Text("Off-Topic Filtered", color = SubtitleGray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("$totalSaved posts", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("Unwanted feeds muted", color = WarningAmber, fontSize = 11.sp)
                }

                // Secondary Card 2
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ElevatedCharcoal)
                        .border(1.dp, BorderSlate, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Text("Personalization Rate", color = SubtitleGray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("$percent%", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("Relevance filter quotient", color = NeonGreen, fontSize = 11.sp)
                }
            }
        }

        // Recommendation Integrity Report Status
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(ElevatedCharcoal)
                    .border(1.dp, BorderSlate, RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                Text(
                    text = "Relevance Signature Status",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = 0.91f,
                    trackColor = BorderSlate,
                    color = ElectricPurple,
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Calculations derived relative to 10 localized Instagram hashtag vectors mapping on our dynamic Room indices. Muted posts bypass standard caches successfully.",
                    color = SubtitleGray,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
fun CustomM3AreaChart(metrics: List<AnalyticsMetric>) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
    ) {
        if (metrics.isEmpty()) return@Canvas

        val maxScore = 100f
        val points = metrics.map { it.personalizationScore }
        val strokePath = Path()
        val fillPath = Path()

        val widthStep = size.width / (points.size - 1).coerceAtLeast(1)

        points.forEachIndexed { index, score ->
            // Invert scale because standard canvas coordinates are (0,0) at top-left
            val x = index * widthStep
            val y = size.height - (score / maxScore) * size.height

            if (index == 0) {
                strokePath.moveTo(x, y)
                fillPath.moveTo(x, size.height)
                fillPath.lineTo(x, y)
            } else {
                strokePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }

            if (index == points.size - 1) {
                fillPath.lineTo(x, size.height)
                fillPath.close()
            }
        }

        // Draw Area Fill
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(ElectricPurple.copy(alpha = 0.4f), Color.Transparent)
            )
        )

        // Draw Line Stroke
        drawPath(
            path = strokePath,
            color = ElectricPurple,
            style = Stroke(width = 3.dp.toPx())
        )

        // Draw data circles at points
        points.forEachIndexed { index, score ->
            val x = index * widthStep
            val y = size.height - (score / maxScore) * size.height
            drawCircle(
                color = ElectricCyan,
                radius = 4.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}

// ==========================================
// PREFERENCES / WEIGHT ADJUSTING VIEW
// ==========================================
@Composable
fun PreferencesTabScreen(
    viewModel: FeedFlowViewModel
) {
    val interests by viewModel.interests.collectAsStateWithLifecycle()
    val isAIPressing by viewModel.isAIPressing.collectAsStateWithLifecycle()
    var rawAIIntentText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp, top = 16.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                Text(
                    text = "Reinforcement Tuning",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Assign individual weights to guide feed relevance",
                    color = SubtitleGray,
                    fontSize = 12.sp
                )
            }
        }

        // Gemini custom focus input card!
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp)),
                colors = CardDefaults.cardColors(containerColor = ElevatedCharcoal),
                border = BorderStroke(1.dp, BorderSlate)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = ElectricPurple,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AI Intent Persona Alignment",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Don't see your specific topic? Describe your ideal feed focus in normal English, and Gemini will compile 3 selective interests instantly.",
                        color = SubtitleGray,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = rawAIIntentText,
                        onValueChange = { rawAIIntentText = it },
                        placeholder = { Text("e.g. Minimalist UI/UX design, Rust tutorial hacks...", color = SubtitleGray, fontSize = 13.sp) },
                        modifier = Modifier.fillMaxWidth().testTag("ai_intent_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricPurple,
                            unfocusedBorderColor = BorderSlate,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            viewModel.promptCustomAIIntent(rawAIIntentText)
                            rawAIIntentText = ""
                        },
                        enabled = !isAIPressing && rawAIIntentText.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("ai_compile_button")
                    ) {
                        if (isAIPressing) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Compiling via Gemini...")
                        } else {
                            Text("Process AI Intent Alignment", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Section header
        item {
            Text(
                "Dynamic Category Matrices",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // Interests weight list
        items(interests) { interest ->
            var sliderVal by remember(interest.weight) { mutableStateOf(interest.weight) }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(ElevatedCharcoal)
                    .border(
                        1.dp,
                        if (interest.isSelected) ElectricPurple.copy(alpha = 0.5f) else BorderSlate,
                        RoundedCornerShape(18.dp)
                    )
                    .padding(16.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = BorderSlate,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(interest.logoChar, fontSize = 16.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = interest.name,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = interest.category,
                                color = SubtitleGray,
                                fontSize = 11.sp
                            )
                        }
                    }

                    // On Off Checkbox
                    Checkbox(
                        checked = interest.isSelected,
                        onCheckedChange = { viewModel.updateInterestSelection(interest.id, it) },
                        colors = CheckboxDefaults.colors(checkedColor = ElectricPurple),
                        modifier = Modifier.testTag("tag_checkbox_${interest.id}")
                    )
                }

                if (interest.isSelected) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Filter Reinforcement Weight",
                            color = SubtitleGray,
                            fontSize = 12.sp
                        )
                        Text(
                            text = String.format("%.0f%%", sliderVal * 100),
                            color = ElectricCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Slider(
                        value = sliderVal,
                        onValueChange = { sliderVal = it },
                        onValueChangeFinished = {
                            viewModel.updateInterestWeight(interest.id, sliderVal)
                        },
                        valueRange = 0.1f..1.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = ElectricPurple,
                            activeTrackColor = ElectricPurple,
                            inactiveTrackColor = BorderSlate
                        ),
                        modifier = Modifier.testTag("tag_slider_${interest.id}")
                    )
                }
            }
        }
    }
}

// ==========================================
// SETTINGS / TRUST ENVIRONMENT VIEW
// ==========================================
@Composable
fun SettingsTabScreen(
    viewModel: FeedFlowViewModel,
    modifier: Modifier = Modifier
) {
    val isAutoEnabled by viewModel.isAutomationEnabled.collectAsStateWithLifecycle()
    val connStatus by viewModel.connectionStatus.collectAsStateWithLifecycle()
    
    val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
    val isDark by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    val urlInput by viewModel.supabaseUrlInput.collectAsStateWithLifecycle()
    val keyInput by viewModel.supabaseKeyInput.collectAsStateWithLifecycle()

    var editUrl by remember { mutableStateOf(urlInput) }
    var editKey by remember { mutableStateOf(keyInput) }
    var showRls by remember { mutableStateOf(false) }

    LaunchedEffect(urlInput, keyInput) {
        editUrl = urlInput
        editKey = keyInput
    }

    val primaryTextColor = if (isDark) DarkPrimaryText else LightPrimaryText
    val secondaryTextColor = if (isDark) DarkSecondaryText else LightSecondaryText
    val cardBackground = if (isDark) DarkCards else LightCards
    val borderCol = if (isDark) DarkBorders else LightBorders
    val accentColor = if (isDark) DarkPrimaryAccent else LightPrimaryAccent
    val secondaryAccent = if (isDark) DarkSecondaryAccent else LightSecondaryAccent
    val dangerColor = if (isDark) DarkDanger else LightDanger
    val successColor = if (isDark) DarkSuccess else LightSuccess

    LazyColumn(
         modifier = modifier
             .fillMaxSize()
             .background(MaterialTheme.colorScheme.background)
             .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp, top = 16.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                Text(
                    text = "System Settings",
                    color = primaryTextColor,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Platform connectivity configurations and credentials",
                    color = secondaryTextColor,
                    fontSize = 12.sp
                )
            }
        }

        // Active Authentication & User Session Module
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(BorderStroke(1.dp, borderCol), RoundedCornerShape(20.dp)),
                colors = CardDefaults.cardColors(containerColor = cardBackground)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Active User Profile",
                                color = primaryTextColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Live Supabase authenticated token context",
                                color = secondaryTextColor,
                                fontSize = 11.sp
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = successColor.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, successColor.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = if (sessionState != null) "Sync Mode" else "Sandbox",
                                color = successColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (sessionState != null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Lock, null, tint = accentColor, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "JWT Encrypted Session Active",
                                        color = primaryTextColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Email: ${sessionState!!.userEmail}",
                                    color = secondaryTextColor,
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "Client ID: ${sessionState!!.userId}",
                                    color = secondaryTextColor,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { viewModel.logOut() },
                            modifier = Modifier.fillMaxWidth().height(40.dp).testTag("settings_logout_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = dangerColor),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Lock, null, tint = if (isDark) Color.Black else Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Disconnect Session Info", color = if (isDark) Color.Black else Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text(
                            text = "Currently logged under unauthenticated guest context. Feed flow personalization calculations remain localized entirely in local Sandbox DB partitions.",
                            color = secondaryTextColor,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                }
            }
        }

        // Live Supabase Backend & Credentials Customization Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(BorderStroke(1.dp, borderCol), RoundedCornerShape(20.dp)),
                colors = CardDefaults.cardColors(containerColor = cardBackground)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Supabase Endpoint Adjuster",
                        color = primaryTextColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Override connection endpoints to link companion React Native fronts or live databases.",
                        color = secondaryTextColor,
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = editUrl,
                        onValueChange = { editUrl = it },
                        label = { Text("Supabase API URL") },
                        placeholder = { Text("https://your-project.supabase.co") },
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentColor,
                            unfocusedBorderColor = borderCol,
                            focusedTextColor = primaryTextColor,
                            unfocusedTextColor = primaryTextColor
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("settings_supabase_url")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = editKey,
                        onValueChange = { editKey = it },
                        label = { Text("Anon API Key") },
                        placeholder = { Text("your-sb-anon-key-here") },
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentColor,
                            unfocusedBorderColor = borderCol,
                            focusedTextColor = primaryTextColor,
                            unfocusedTextColor = primaryTextColor
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("settings_supabase_key")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            viewModel.setSupabaseConfig(editUrl, editKey)
                        },
                        modifier = Modifier.fillMaxWidth().height(40.dp).testTag("settings_sync_keys_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Check, null, tint = if (isDark) Color.Black else Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Apply Dynamic Credentials", color = if (isDark) Color.Black else Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // PostgREST Row Level Security Policy (RLS) Guideline
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(BorderStroke(1.dp, borderCol), RoundedCornerShape(20.dp)),
                colors = CardDefaults.cardColors(containerColor = cardBackground)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showRls = !showRls },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.Star, null, tint = accentColor, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Row Level Security Schema",
                                    color = primaryTextColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                            Text(
                                text = "How user telemetry is protected in PostgreSQL",
                                color = secondaryTextColor,
                                fontSize = 11.sp
                            )
                        }
                        Icon(
                            imageVector = if (showRls) Icons.Default.Lock else Icons.Default.Edit,
                            contentDescription = "Toggle SQL info",
                            tint = accentColor
                        )
                    }

                    if (showRls) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = borderCol)
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "To guarantee absolute private access to interest weights, users must execute the following Row Level Security (RLS) statements on their companion Supabase dashboard:",
                            color = secondaryTextColor,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, borderCol)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "-- Enable RLS on telemetry streams\n" +
                                            "alter table public.interests\n" +
                                            "  enable row level security;\n\n" +
                                            "-- RLS policies filtering owner credentials\n" +
                                            "create policy \"Users can read their own row\"\n" +
                                            "  on public.interests\n" +
                                            "  for select\n" +
                                            "  to authenticated\n" +
                                            "  using (auth.uid() = user_id);\n\n" +
                                            "create policy \"Users can edit their own row\"\n" +
                                            "  on public.interests\n" +
                                            "  for update\n" +
                                            "  to authenticated\n" +
                                            "  using (auth.uid() = user_id)\n" +
                                            "  with check (auth.uid() = user_id);",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = secondaryTextColor,
                                    lineHeight = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Connection profiles card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp)),
                colors = CardDefaults.cardColors(containerColor = ElevatedCharcoal),
                border = BorderStroke(1.dp, BorderSlate)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Instagram Profile Syncing link",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Adjust connection simulation profiles below. This sets API background sync speeds.",
                        color = SubtitleGray,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // CONNECTED
                        Button(
                            onClick = { viewModel.setConnectionStatus("CONNECTED") },
                            modifier = Modifier.weight(1f).height(40.dp).testTag("select_conn_connected"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (connStatus == "CONNECTED") NeonGreen else BorderSlate
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Online", fontSize = 12.sp, color = if (connStatus == "CONNECTED") Color.Black else Color.White, fontWeight = FontWeight.Bold)
                        }

                        // CONNECTING
                        Button(
                            onClick = { viewModel.setConnectionStatus("CONNECTING") },
                            modifier = Modifier.weight(1f).height(40.dp).testTag("select_conn_connecting"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (connStatus == "CONNECTING") WarningAmber else BorderSlate
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Roaming", fontSize = 12.sp, color = if (connStatus == "CONNECTING") Color.Black else Color.White, fontWeight = FontWeight.Bold)
                        }

                        // DISCONNECTED
                        Button(
                            onClick = { viewModel.setConnectionStatus("DISCONNECTED") },
                            modifier = Modifier.weight(1f).height(40.dp).testTag("select_conn_disconnected"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (connStatus == "DISCONNECTED") Color.White else BorderSlate
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Offline", fontSize = 12.sp, color = if (connStatus == "DISCONNECTED") Color.Black else Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Project / Hackathon metadata info
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(ElevatedCharcoal)
                    .border(1.dp, BorderSlate, RoundedCornerShape(20.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Hackathon Deployment Spec",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                Divider(color = BorderSlate)

                SpecLabelRow("Project", "FeedFlow Platform")
                SpecLabelRow("Version", "v1.0.4-hackathon")
                SpecLabelRow("Backend Engine", "Room database persistence with dynamic Flows")
                SpecLabelRow("AI Model", "Gemini 3.5 Flash")
                SpecLabelRow("Auth Framework", "Direct Sandbox Security Key")
                SpecLabelRow("Developer Email", "keerthisaaofficial@gmail.com")
            }
        }

        // Clear State Reset Button
        item {
            OutlinedButton(
                onClick = {
                    viewModel.setOnboarded(false)
                    viewModel.setOnboardingStep(1)
                },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("reset_onboarding_btn"),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = WarningAmber),
                border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = WarningAmber)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Re-run Onboarding Onboarding Simulation", color = WarningAmber, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SpecLabelRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = SubtitleGray, fontSize = 13.sp)
        Text(value, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

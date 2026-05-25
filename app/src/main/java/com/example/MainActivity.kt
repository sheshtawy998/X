package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.DailyProgressRepository
import com.example.receiver.NotificationReceiver
import com.example.ui.MainViewModel
import com.example.ui.MainViewModelFactory
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.*

enum class AppTab {
    HOME,
    STATS
}

class MainActivity : ComponentActivity() {

    // Launcher for handling standard notification runtime permissions
    private val requestNotificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Kickstart notifications loop after permissions granted
            NotificationReceiver.scheduleNextAlarm(this)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Core Room persistence initialization
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = DailyProgressRepository(database.dailyProgressDao())
        val factory = MainViewModelFactory(repository)

        // Request runtime permission for Android 13+ (Post Notifications)
        checkAndRequestNotificationsPermission()

        // Schedule first offline notification tracker alarm
        NotificationReceiver.scheduleNextAlarm(this)

        setContent {
            MyApplicationTheme {
                var showSplash by remember { mutableStateOf(true) }

                if (showSplash) {
                    SplashScreen(
                        onSplashComplete = { showSplash = false }
                    )
                } else {
                    AppShell(factory)
                }
            }
        }
    }

    private fun checkAndRequestNotificationsPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val status = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            )
            if (status != PackageManager.PERMISSION_GRANTED) {
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}

@Composable
fun AppShell(
    viewModelFactory: MainViewModelFactory,
    viewModel: MainViewModel = viewModel(factory = viewModelFactory)
) {
    var activeTab by remember { mutableStateOf(AppTab.HOME) }
    
    // Collecting flows from ViewModel safely
    val allProgress by viewModel.allProgressFlow.collectAsState()
    val activeDay by viewModel.activeDayFlow.collectAsState()
    val currentDayProgress by viewModel.currentDayProgressFlow.collectAsState()

    // Calculating streak from all days for clean status updates
    val streakDays = remember(allProgress) {
        var maxStreak = 0
        var currentStreak = 0
        val sorted = allProgress.sortedBy { it.dayNumber }
        for (day in sorted) {
            if (day.isConcluded) {
                currentStreak++
                if (currentStreak > maxStreak) {
                    maxStreak = currentStreak
                }
            } else {
                currentStreak = 0
            }
        }
        maxStreak
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CarbonBlack
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Sleek Interface Top Main App Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Glowing Commit/Streak Counter Badge Pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(DeepSlate)
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Glowing Green dot with inner/outer simulated shine
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(EmeraldGreen)
                    )
                    Text(
                        text = if (streakDays > 0) "$streakDays DAY STREAK" else "DISCIPLINE",
                        color = EmeraldGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = (-0.5).sp
                    )
                }

                // Right: High Contrast Custom Typography for Tatbeea (العربية والانجليزية)
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "تطبيع",
                        color = TextWhite.copy(alpha = 0.90f),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "TATBEE'A • DISCIPLINE",
                        color = TextMutedDark,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                // Screen contents based on active tab state
                Crossfade(
                    targetState = activeTab,
                    animationSpec = tween(durationMillis = 300),
                    label = "screen_navigation"
                ) { tab ->
                    when (tab) {
                        AppTab.HOME -> {
                            HomeScreen(
                                currentDayProgress = currentDayProgress,
                                streakDays = streakDays,
                                onToggleTask = { taskIndex -> viewModel.toggleTask(taskIndex) },
                                onConcludeDay = { allTasksCompleted ->
                                    viewModel.concludeDay {
                                        // Smoothly navigate/refresh views
                                    }
                                }
                            )
                        }
                        AppTab.STATS -> {
                            StatsScreen(
                                allProgress = allProgress,
                                onResetChallenge = {
                                    viewModel.resetAllChallenge()
                                    activeTab = AppTab.HOME
                                }
                            )
                        }
                    }
                }

                // Beautiful Floating Glassmorphic Bottom Navigation Bar matching design specification
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 24.dp, start = 32.dp, end = 32.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                            .clip(RoundedCornerShape(36.dp))
                            .background(DarkCardBg.copy(alpha = 0.90f))
                            .border(
                                width = 1.dp,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.10f),
                                        Color.White.copy(alpha = 0.02f)
                                    )
                                ),
                                shape = RoundedCornerShape(36.dp)
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Home Tab button with Sleek Indicator background
                        BottomNavTabButton(
                            label = "الرئيسية",
                            icon = Icons.Default.Home,
                            isSelected = activeTab == AppTab.HOME,
                            onClick = { activeTab = AppTab.HOME },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_tab")
                        )

                        // Divider line from design system
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(28.dp)
                                .background(Color.White.copy(alpha = 0.05f))
                        )

                        // Stats Tab button with Sleek Indicator background
                        BottomNavTabButton(
                            label = "الإحصائيات",
                            icon = Icons.Default.Star,
                            isSelected = activeTab == AppTab.STATS,
                            onClick = { activeTab = AppTab.STATS },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("stats_tab")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BottomNavTabButton(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Elegant opacity transition based on active status
    val activeColor = if (isSelected) EmeraldGreen else TextMuted.copy(alpha = 0.5f)
    val fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Round icon background wrapper matches custom HTML navbar highlights
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (isSelected) EmeraldGreen.copy(alpha = 0.10f) else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = activeColor,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = activeColor,
            fontSize = 10.sp,
            fontWeight = fontWeight,
            fontFamily = FontFamily.SansSerif
        )
    }
}

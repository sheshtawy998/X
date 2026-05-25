package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.DailyProgress
import com.example.ui.components.CustomLineChart
import com.example.ui.components.GlassmorphicCard
import com.example.ui.theme.*

@Composable
fun StatsScreen(
    allProgress: List<DailyProgress>,
    onResetChallenge: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Core statistics calculations
    val concludedDaysCount = remember(allProgress) {
        allProgress.count { it.isConcluded }
    }

    val totalCompletedTasks = remember(allProgress) {
        allProgress.sumOf { it.completedTasksCount }
    }

    val commitmentPercentage = remember(concludedDaysCount) {
        ((concludedDaysCount.toFloat() / 60f) * 100f).toInt().coerceIn(0, 100)
    }

    val bestStreak = remember(allProgress) {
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

    var showResetDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Main Screen Header with localized layout
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End // RTL Alignment
            ) {
                Text(
                    text = "إحصائيات الانضباط",
                    color = TextWhite.copy(alpha = 0.90f),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif
                )
                Text(
                    text = "رصد متكامل لالتزامك وبناء عاداتك الجديدة",
                    color = TextWhite.copy(alpha = 0.50f),
                    fontSize = 12.sp,
                    fontFamily = FontFamily.SansSerif,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Summary Statistics Cards Grid layout row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Best Streak Metric CARD
                StatMetricCard(
                    title = "أفضل سلسلة أيام",
                    value = "$bestStreak أيام",
                    icon = Icons.Default.Star,
                    tint = EmeraldGreen,
                    modifier = Modifier.weight(1f)
                )

                // Completed Days Metric CARD
                StatMetricCard(
                    title = "الأيام المكتملة",
                    value = "$concludedDaysCount من ٦٠",
                    icon = Icons.Default.Home,
                    tint = EmeraldGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Total completed individual tasks CARD
                StatMetricCard(
                    title = "إجمالي العادات المنجزة",
                    value = "$totalCompletedTasks عادة",
                    icon = Icons.Default.Check,
                    tint = EmeraldGreen,
                    modifier = Modifier.weight(1f)
                )

                // Committment Percentage CARD
                StatMetricCard(
                    title = "نسبة الالتزام الكلية",
                    value = "$commitmentPercentage%",
                    icon = Icons.Default.Notifications, // represents recurring checks progress
                    tint = EmeraldGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Vector line plotting visual Canvas component
        item {
            GlassmorphicCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp
            ) {
                CustomLineChart(
                    progressList = allProgress,
                    modifier = Modifier.padding(18.dp)
                )
            }
        }

        // Informative coaching card describing the philosophy
        item {
            GlassmorphicCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "فلسفة تطبيق تطبيع",
                        color = EmeraldGreen,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        textAlign = TextAlign.End
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "هدف التطبيق هو إدراك الانضباط الذاتي الداخلي عبر حماية هدوئك وصمتك وعدم الدخول في مبررات أو نقاشات تسلب السلام الداخلي. بناء عادات جديدة يحتاج إلى ممارسة يومية مستمرة لمدة ٦٠ يومًا متتالية لإرساء قواعد الشخصية الأهدى والأكثر صلابة وتأملًا.",
                        color = TextWhite.copy(alpha = 0.60f),
                        fontSize = 12.sp,
                        fontFamily = FontFamily.SansSerif,
                        lineHeight = 18.sp,
                        textAlign = TextAlign.End
                    )
                }
            }
        }

        // Restart/Reset Challenge CTA
        item {
            Button(
                onClick = { showResetDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("reset_challenge_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White.copy(alpha = 0.05f),
                    contentColor = TextWhite
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "إعادة ضبط التحدي والبدء من جديد",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "جاري البدء مجددًا",
                        tint = TextWhite,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(100.dp)) // padding overlay bottom tab list spacing
        }
    }

    // Confirmation trigger overlay dialog
    if (showResetDialog) {
        Dialog(onDismissRequest = { showResetDialog = false }) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "تنبيه",
                        tint = EmeraldGreen,
                        modifier = Modifier.size(48.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "هل أنت متأكد من إعادة الضبط؟",
                        color = TextWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "إعادة الضبط ستقوم بمسح كامل تقدمك الحالي خلال الـ ٦٠ يومًا وإعادة التحدي لليوم الأول بالكامل. هذا الإجراء غير قابل للتراجع.",
                        color = TextMuted,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.SansSerif,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { showResetDialog = false },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.08f),
                                contentColor = TextWhite
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "إلغاء الأمر",
                                fontSize = 13.sp,
                                fontFamily = FontFamily.SansSerif
                            )
                        }

                        Button(
                            onClick = {
                                showResetDialog = false
                                onResetChallenge()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldGreen,
                                contentColor = CarbonBlack
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "نعم، أعد الضبط",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatMetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    GlassmorphicCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.End // RTL Align
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(tint.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = value,
                color = TextWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Right
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = title,
                color = TextMuted,
                fontSize = 12.sp,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Right
            )
        }
    }
}

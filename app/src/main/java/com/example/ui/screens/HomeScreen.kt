package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.DailyProgress
import com.example.ui.components.GlassmorphicCard
import com.example.ui.theme.*

// Data representation for tasks
data class TaskItem(
    val id: Int,
    val text: String,
    val detail: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun HomeScreen(
    currentDayProgress: DailyProgress?,
    streakDays: Int,
    onToggleTask: (Int) -> Unit,
    onConcludeDay: (Boolean) -> Unit, // Boolean indicating if all tasks were done
    modifier: Modifier = Modifier
) {
    var showSuccessDialog by remember { mutableStateOf(false) }

    // Static list of tasks for "تطبيع"
    val tasks = remember {
        listOf(
            TaskItem(
                1,
                "١٥ دقيقة هدوء بدون موبايل",
                "فترة هدوء تام وتأمل تبتعد فيها تمامًا عن الهاتف والإنترنت لتصفية ذهنك.",
                Icons.Default.Notifications // Simple representation of silence
            ),
            TaskItem(
                2,
                "راقب سرعة كلامك",
                "الوعي بنبرة صوتك وإيقاع الكلمات لمنع التحدث المتسرع والانفعالي.",
                Icons.Default.Lock // Speech self-control
            ),
            TaskItem(
                3,
                "pause قبل الرد",
                "التوقف الاختياري لثانيتين كعازل للتفكير والهدوء قبل التلفظ بأي إجابة.",
                Icons.Default.Refresh // Refresh/Pause moment
            ),
            TaskItem(
                4,
                "متشرحش نفسك",
                "الامتناع عن المبالغة في تفسير دوافعك أو تبرير أفعالك للآخرين؛ دع ثقتك تتحدث.",
                Icons.Default.Lock // Protection of inner state
            ),
            TaskItem(
                5,
                "اسمع كليًا أكثر",
                "إعطاء كامل حضورك واستماعك للمتحدث بدون التفكير في ردك التالي أو مقاطعته.",
                Icons.Default.Favorite // Sincere listening
            ),
            TaskItem(
                6,
                "رياضة أو مشي هادئ",
                "تنشيط جسدك بممارسة رياضة أو مشي خفيف لمدة ٢٠ دقيقة على الأقل لتحرير التوتر والضغوط.",
                Icons.Default.Star // Self development
            ),
            TaskItem(
                7,
                "متحاولش تكسب الكل",
                "تقبل الاختلاف وسوء فهم البعض بصدر رحب. لا تجعل إرضاء الآخرين قيدًا لشخصيتك.",
                Icons.Default.Home // Boundaries
            )
        )
    }

    if (currentDayProgress == null) {
        // App completed or loading state
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "🏆 تهانينا الحارة!",
                    color = EmeraldGreen,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "لقد أكملت رحلة الانضباط وتطوير الشخصية لمدة ٦٠ يومًا بالكامل بنجاح.\n\nأصبحت الآن شخصية أهدى، أقوى، وأكثر سيطرة على ذاتك.",
                    color = TextWhite,
                    fontSize = 16.sp,
                    fontFamily = FontFamily.SansSerif,
                    textAlign = TextAlign.Center,
                    lineHeight = 26.sp
                )
            }
        }
        return
    }

    val completedCount = currentDayProgress.completedTasksCount
    val totalCount = currentDayProgress.totalTasksCount
    val progressPercentage = (completedCount.toFloat() / totalCount.toFloat())
    
    // Animate the progress bar expansion
    val animatedProgress by animateFloatAsState(
        targetValue = progressPercentage,
        animationSpec = tween(durationMillis = 800),
        label = "progressBar"
    )

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header stats block matching Sleek Interface's progress container
            item {
                Spacer(modifier = Modifier.height(10.dp))
                
                GlassmorphicCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            // Left side: Sleek dynamic progress percent
                            Text(
                                text = "${(progressPercentage * 100).toInt()}%",
                                color = EmeraldGreen,
                                fontSize = 38.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-1.5).sp,
                                fontFamily = FontFamily.SansSerif
                            )

                            // Right side: RTL alignment with Day progress
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "التقدم الحالي",
                                    color = TextWhite.copy(alpha = 0.50f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.SansSerif,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Text(
                                        text = "/ ٦٠",
                                        color = TextWhite.copy(alpha = 0.40f),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Light,
                                        fontFamily = FontFamily.SansSerif
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "${currentDayProgress.dayNumber}",
                                        color = TextWhite,
                                        fontSize = 30.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.SansSerif
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "اليوم",
                                        color = TextWhite.copy(alpha = 0.90f),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.SansSerif
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Progress bar loader
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.10f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(animatedProgress)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                EmeraldGreen,
                                                AccentGreenGlow
                                            )
                                        )
                                    )
                            )
                        }
                    }
                }
            }

            // Beautiful dual-sided section header from Sleek Design Spec
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left side details: dynamic ratio counter badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$completedCount/$totalCount مكتمل",
                            color = TextWhite.copy(alpha = 0.40f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = FontFamily.SansSerif
                        )
                    }

                    // Right side details: label
                    Text(
                        text = "مهام اليوم",
                        color = TextWhite.copy(alpha = 0.60f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.SansSerif
                    )
                }
            }

            // Checklist tasks layout conforming to custom container styles
            items(tasks) { task ->
                val isCompleted = when (task.id) {
                    1 -> currentDayProgress.task1
                    2 -> currentDayProgress.task2
                    3 -> currentDayProgress.task3
                    4 -> currentDayProgress.task4
                    5 -> currentDayProgress.task5
                    6 -> currentDayProgress.task6
                    7 -> currentDayProgress.task7
                    else -> false
                }

                // Smooth color transitions
                val animatedCardBorderColor by animateColorAsState(
                    targetValue = if (isCompleted) EmeraldGreen.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.05f),
                    animationSpec = tween(durationMillis = 300),
                    label = "border"
                )

                val cardBackgroundAlpha by animateFloatAsState(
                    targetValue = if (isCompleted) 0.08f else 0.03f,
                    animationSpec = tween(durationMillis = 300),
                    label = "bg"
                )

                // High fidelity responsive container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_card_${task.id}")
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onToggleTask(task.id) }
                        .background(DarkCardBg)
                        .border(
                            width = 1.dp,
                            color = animatedCardBorderColor,
                            shape = RoundedCornerShape(18.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (isCompleted) EmeraldGreen.copy(alpha = cardBackgroundAlpha)
                                else Color.Transparent
                            )
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Custom Round Square Checkbox from Sleek Interface CSS spec
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isCompleted) EmeraldGreen.copy(alpha = 0.15f)
                                    else Color.Transparent
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isCompleted) EmeraldGreen.copy(alpha = 0.40f) else Color.White.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(8.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isCompleted) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(EmeraldGreen)
                                )
                            }
                        }

                        // Task descriptions
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp, end = 16.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = task.text,
                                color = if (isCompleted) EmeraldGreen else TextWhite.copy(alpha = 0.85f),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif,
                                textAlign = TextAlign.End
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = task.detail,
                                color = if (isCompleted) TextMuted.copy(alpha = 0.70f) else TextMuted,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.SansSerif,
                                textAlign = TextAlign.End,
                                lineHeight = 18.sp
                            )
                        }

                        // Decorative high class Icon shell on right
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.04f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = task.icon,
                                contentDescription = null,
                                tint = if (isCompleted) EmeraldGreen else TextWhite.copy(alpha = 0.70f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Bottom action bar: CTA to conclude daily challenge
            item {
                Spacer(modifier = Modifier.height(12.dp))
                
                Button(
                    onClick = {
                        val allCompleted = currentDayProgress.isAllTasksCompleted
                        if (allCompleted) {
                            showSuccessDialog = true
                        } else {
                            onConcludeDay(false)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .testTag("end_day_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldGreen,
                        contentColor = CarbonBlack
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = CarbonBlack,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "إنهاء اليوم",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.SansSerif
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(96.dp)) // Safe padding for custom bottom float navigation bar
            }
        }

        // Animated overlay Dialog matching complete goals success criteria
        if (showSuccessDialog) {
            Dialog(
                onDismissRequest = {
                    showSuccessDialog = false
                    onConcludeDay(true)
                }
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Glowing target/success badge
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(EmeraldGreen.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "أحسنت",
                                tint = EmeraldGreen,
                                modifier = Modifier.size(38.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Success Message Header
                        Text(
                            text = "أحسنت صنعًا!",
                            color = EmeraldGreen,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Specific Arabic motivational success message
                        Text(
                            text = "“يوم منضبط = شخصية أهدى وأقوى”",
                            color = TextWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "لقد أكملت جميع مهام الانضباط اليوم بنجاح وواصلت السير على الطريق الصحيح لبناء ذاتك الجديدة.",
                            color = TextMuted,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.SansSerif,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                showSuccessDialog = false
                                onConcludeDay(true)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Text(
                                text = "انتقل لليوم التالي",
                                color = CarbonBlack,
                                fontSize = 14.sp,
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

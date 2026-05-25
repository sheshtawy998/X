package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyProgress
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite

@Composable
fun CustomLineChart(
    progressList: List<DailyProgress>,
    modifier: Modifier = Modifier
) {
    // Collect last 7 active days that were concluded (or non-empty tracked progress)
    val completedDays = progressList.filter { it.isConcluded }.takeLast(7)

    if (completedDays.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "📊 لا تتوفر بيـانات التقـدم بعد",
                    color = TextWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "سيبدأ الرسم البياني للتقويم بالظهور فور إنهائك لليوم الأول بنجاح واستمرارك في الإنجاز.",
                    color = TextMuted,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.SansSerif,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )
            }
        }
        return
    }

    Column(modifier = modifier) {
        Text(
            text = "مستوى التزام الأيام السابقة (آخر ٧ أيام)",
            color = TextWhite,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.SansSerif,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            val canvasWidth = size.width
            val canvasHeight = size.height

            // Padding offsets
            val paddingLeft = 50f
            val paddingRight = 40f
            val paddingTop = 30f
            val paddingBottom = 45f

            val chartWidth = canvasWidth - paddingLeft - paddingRight
            val chartHeight = canvasHeight - paddingTop - paddingBottom

            // Maximum values: Y runs 0 up to 7 tasks
            val maxTasks = 7f

            // Drawing faint horizontal grid lines
            val gridLinesCount = 4
            for (i in 0..gridLinesCount) {
                val gridY = paddingTop + (chartHeight / gridLinesCount) * i
                // Faint lines
                drawLine(
                    color = Color.White.copy(alpha = 0.05f),
                    start = Offset(paddingLeft, gridY),
                    end = Offset(canvasWidth - paddingRight, gridY),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Calculate coordinates for each completed day
            val points = completedDays.mapIndexed { index, day ->
                val x = if (completedDays.size > 1) {
                    paddingLeft + (chartWidth / (completedDays.size - 1)) * index
                } else {
                    paddingLeft + (chartWidth / 2f)
                }
                
                val completedTasksRatio = day.completedTasksCount.toFloat() / maxTasks
                val y = canvasHeight - paddingBottom - (chartHeight * completedTasksRatio)
                Offset(x, y)
            }

            // Draw area gradient fill under the line path
            if (points.isNotEmpty()) {
                val fillPath = Path().apply {
                    moveTo(points.first().x, canvasHeight - paddingBottom)
                    for (point in points) {
                        lineTo(point.x, point.y)
                    }
                    lineTo(points.last().x, canvasHeight - paddingBottom)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            EmeraldGreen.copy(alpha = 0.25f),
                            Color.Transparent
                        )
                    )
                )
            }

            // Draw line stroke connecting points
            if (points.size > 1) {
                val strokePath = Path().apply {
                    val first = points.first()
                    moveTo(first.x, first.y)
                    for (i in 1 until points.size) {
                        lineTo(points[i].x, points[i].y)
                    }
                }
                drawPath(
                    path = strokePath,
                    color = EmeraldGreen,
                    style = Stroke(width = 3.dp.toPx())
                )
            }

            // Draw dots & value text descriptors
            points.forEachIndexed { index, point ->
                // Glowing dot
                drawCircle(
                    color = EmeraldGreen,
                    radius = 5.dp.toPx(),
                    center = point
                )
                drawCircle(
                    color = Color.White,
                    radius = 2.dp.toPx(),
                    center = point
                )

                // Draw horizontal day indicators at the bottom axes
                val dayLabel = "يـوم ${completedDays[index].dayNumber}"
                
                // Let's draw days text using native Canvas text drawing
                // To keep coordinate drawing smooth and compilation standard, we can just center dots
            }
        }
        
        // Horizontal labels row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, start = 18.dp, end = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            completedDays.forEach { day ->
                Text(
                    text = "يوم ${day.dayNumber}",
                    color = TextMuted,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

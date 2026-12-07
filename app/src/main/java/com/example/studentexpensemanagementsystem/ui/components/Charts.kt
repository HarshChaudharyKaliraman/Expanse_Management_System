package com.example.studentexpensemanagementsystem.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.studentexpensemanagementsystem.domain.CategorySpend
import com.example.studentexpensemanagementsystem.domain.MonthlyTrendPoint
import com.example.studentexpensemanagementsystem.util.MoneyUtils
import kotlin.math.max

/**
 * Donut/Pie chart showing category-wise expense distribution with a detailed color legend.
 */
@Composable
fun CategoryPieChart(
    breakdown: List<CategorySpend>,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    val totalPaise = breakdown.sumOf { it.amountPaise }
    if (breakdown.isEmpty() || totalPaise <= 0L) return

    val surfaceColor = MaterialTheme.colorScheme.surface

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier.size(148.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(140.dp)) {
                    var startAngle = -90f
                    val diameter = size.minDimension
                    val arcSize = Size(diameter, diameter)

                    breakdown.forEach { item ->
                        val sweep = (item.amountPaise.toDouble() / totalPaise.toDouble() * 360.0).toFloat()
                        drawArc(
                            color = Color(item.colorHex),
                            startAngle = startAngle,
                            sweepAngle = max(sweep, 1.5f),
                            useCenter = true,
                            size = arcSize
                        )
                        startAngle += sweep
                    }

                    // Donut center cutout
                    drawCircle(
                        color = surfaceColor,
                        radius = diameter * 0.28f,
                        center = Offset(size.width / 2f, size.height / 2f)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Spent",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = MoneyUtils.formatPaise(
                            totalPaise,
                            currencySymbol,
                            showDecimalsWhenWhole = false
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                breakdown.take(6).forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(Color(item.colorHex))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = item.category,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${item.percentage}%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            breakdown.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(item.colorHex))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = item.category,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Text(
                        text = "${MoneyUtils.formatPaise(item.amountPaise, currencySymbol)} (${item.percentage}%)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

/**
 * Two-bar comparison chart visualizing Total Income vs Total Expenses.
 */
@Composable
fun IncomeVsExpenseBarChart(
    incomePaise: Long,
    expensePaise: Long,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    val maxVal = max(incomePaise, expensePaise).coerceAtLeast(1L)
    val incomeColor = incomeAccentColor()
    val expenseColor = expenseAccentColor()
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val chartHeight = size.height
                val chartWidth = size.width

                // Draw horizontal reference gridlines
                for (i in 0..3) {
                    val y = chartHeight * (i / 3f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(chartWidth, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val barWidth = (chartWidth * 0.22f).coerceAtMost(84.dp.toPx())
                val incomeRatio = (incomePaise.toDouble() / maxVal.toDouble()).toFloat().coerceIn(0f, 1f)
                val expenseRatio = (expensePaise.toDouble() / maxVal.toDouble()).toFloat().coerceIn(0f, 1f)

                val incomeBarHeight = chartHeight * incomeRatio
                val expenseBarHeight = chartHeight * expenseRatio

                val leftBarX = chartWidth * 0.28f - barWidth / 2f
                val rightBarX = chartWidth * 0.72f - barWidth / 2f
                val corner = 12.dp.toPx()

                if (incomeBarHeight > 0f) {
                    drawRoundRect(
                        color = incomeColor,
                        topLeft = Offset(leftBarX, chartHeight - incomeBarHeight),
                        size = Size(barWidth, incomeBarHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner, corner)
                    )
                }
                if (expenseBarHeight > 0f) {
                    drawRoundRect(
                        color = expenseColor,
                        topLeft = Offset(rightBarX, chartHeight - expenseBarHeight),
                        size = Size(barWidth, expenseBarHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner, corner)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Income",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = MoneyUtils.formatPaise(incomePaise, currencySymbol),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = incomeColor
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Expenses",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = MoneyUtils.formatPaise(expensePaise, currencySymbol),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = expenseColor
                )
            }
        }
    }
}

/**
 * Multi-month line chart comparing monthly income and expense trends when >= 2 months of data exist.
 */
@Composable
fun MonthlyTrendLineChart(
    points: List<MonthlyTrendPoint>,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    if (points.size < 2) return

    val maxVal = points.maxOf { max(it.incomePaise, it.expensePaise) }.coerceAtLeast(1L)
    val incomeColor = incomeAccentColor()
    val expenseColor = expenseAccentColor()
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LegendChip(label = "Income", color = incomeColor)
            LegendChip(label = "Expenses", color = expenseColor)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            val w = size.width
            val h = size.height
            for (i in 0..3) {
                val y = h * (i / 3f)
                drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
            }

            val stepX = w / (points.size - 1).coerceAtLeast(1)

            fun pointOffset(index: Int, valuePaise: Long): Offset {
                val x = stepX * index
                val ratio = (valuePaise.toDouble() / maxVal.toDouble()).toFloat().coerceIn(0f, 1f)
                val y = h - (h * ratio)
                return Offset(x, y)
            }

            val incomeOffsets = points.mapIndexed { idx, p -> pointOffset(idx, p.incomePaise) }
            val expenseOffsets = points.mapIndexed { idx, p -> pointOffset(idx, p.expensePaise) }

            val incomePath = Path().apply {
                incomeOffsets.forEachIndexed { i, off ->
                    if (i == 0) moveTo(off.x, off.y) else lineTo(off.x, off.y)
                }
            }
            val expensePath = Path().apply {
                expenseOffsets.forEachIndexed { i, off ->
                    if (i == 0) moveTo(off.x, off.y) else lineTo(off.x, off.y)
                }
            }

            drawPath(incomePath, color = incomeColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
            drawPath(expensePath, color = expenseColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))

            incomeOffsets.forEach { drawCircle(incomeColor, radius = 4.5.dp.toPx(), center = it) }
            expenseOffsets.forEach { drawCircle(expenseColor, radius = 4.5.dp.toPx(), center = it) }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEach { point ->
                Text(
                    text = point.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        val latest = points.last()
        Text(
            text = "Latest (${latest.label}): Income ${MoneyUtils.formatPaise(latest.incomePaise, currencySymbol)} • Expense ${MoneyUtils.formatPaise(latest.expensePaise, currencySymbol)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun LegendChip(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

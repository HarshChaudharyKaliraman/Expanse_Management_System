package com.example.studentexpensemanagementsystem.ui.screens.reports

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studentexpensemanagementsystem.domain.CategorySpend
import com.example.studentexpensemanagementsystem.domain.MonthlyReportSummary
import com.example.studentexpensemanagementsystem.domain.YearlyReportSummary
import com.example.studentexpensemanagementsystem.ui.components.EmptyStateCard
import com.example.studentexpensemanagementsystem.ui.components.MonthYearSelectorDialog
import com.example.studentexpensemanagementsystem.ui.components.ScreenTopHeader
import com.example.studentexpensemanagementsystem.ui.components.expenseAccentColor
import com.example.studentexpensemanagementsystem.ui.components.incomeAccentColor
import com.example.studentexpensemanagementsystem.util.DateUtils
import com.example.studentexpensemanagementsystem.util.MoneyUtils
import com.example.studentexpensemanagementsystem.util.PdfReportExporter
import com.example.studentexpensemanagementsystem.viewmodel.ReportsUiState

private enum class ReportTab(val label: String) {
    MONTHLY("Monthly Report"),
    YEARLY("Yearly Report")
}

/**
 * Financial Reports screen supporting Monthly & Yearly reports, category breakdowns,
 * month-over-month comparison, and offline PDF export/sharing.
 */
@Composable
fun ReportsScreen(
    uiState: ReportsUiState,
    onBackClick: () -> Unit,
    onSelectMonthYear: (Int, Int) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(ReportTab.MONTHLY) }
    var showMonthPicker by remember { mutableStateOf(false) }

    val monthly = uiState.monthlyReport
    val yearly = uiState.yearlyReport

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenTopHeader(
                title = "Reports",
                subtitle = "Monthly & yearly financial summaries.",
                onBackClick = onBackClick,
                trailingContent = {
                    if (monthly != null && yearly != null && (monthly.totalTransactions > 0 || yearly.totalTransactions > 0)) {
                        Button(
                            onClick = {
                                PdfReportExporter.exportAndShareReport(
                                    context = context,
                                    monthlyReport = monthly,
                                    yearlyReport = yearly,
                                    currencySymbol = uiState.currencySymbol
                                ).onFailure {
                                    Toast.makeText(
                                        context,
                                        "Unable to export PDF report: ${it.localizedMessage}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("PDF")
                        }
                    }
                }
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (selectedTab == ReportTab.MONTHLY) {
                                DateUtils.formatMonthYear(uiState.selectedMonth, uiState.selectedYear)
                            } else {
                                "Year ${uiState.selectedYear}"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Tap Change to pick another period",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                    OutlinedButton(onClick = { showMonthPicker = true }) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Change")
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ReportTab.entries.forEach { tab ->
                    FilterChip(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        label = { Text(tab.label) }
                    )
                }
            }
        }

        when (selectedTab) {
            ReportTab.MONTHLY -> {
                if (monthly == null || monthly.totalTransactions == 0) {
                    item {
                        EmptyStateCard(
                            title = "No transactions in ${DateUtils.formatMonthYear(uiState.selectedMonth, uiState.selectedYear)}",
                            message = "Add income or expenses in this month to generate a monthly financial report.",
                            icon = Icons.Rounded.Assessment
                        )
                    }
                } else {
                    item {
                        MonthlyReportContent(
                            report = monthly,
                            currencySymbol = uiState.currencySymbol
                        )
                    }
                }
            }

            ReportTab.YEARLY -> {
                if (yearly == null || yearly.totalTransactions == 0) {
                    item {
                        EmptyStateCard(
                            title = "No transactions in ${uiState.selectedYear}",
                            message = "Record income or expenses in ${uiState.selectedYear} to view the yearly report.",
                            icon = Icons.Rounded.Assessment
                        )
                    }
                } else {
                    item {
                        YearlyReportContent(
                            report = yearly,
                            currencySymbol = uiState.currencySymbol
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    if (showMonthPicker) {
        MonthYearSelectorDialog(
            initialMonth = uiState.selectedMonth,
            initialYear = uiState.selectedYear,
            onMonthYearSelected = onSelectMonthYear,
            onDismiss = { showMonthPicker = false }
        )
    }
}

@Composable
private fun MonthlyReportContent(
    report: MonthlyReportSummary,
    currencySymbol: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ReportSummaryCard(
            title = "Monthly Financial Summary",
            totalIncomePaise = report.totalIncomePaise,
            totalExpensePaise = report.totalExpensePaise,
            netSavingsPaise = report.netSavingsPaise,
            transactionSummary = "${report.totalTransactions} total (${report.incomeCount} income, ${report.expenseCount} expense)",
            currencySymbol = currencySymbol
        )

        if (report.hasPreviousMonthData) {
            val (prevM, prevY) = DateUtils.previousMonthYear(report.month, report.year)
            val expenseDiff = report.totalExpensePaise - report.previousMonthExpensePaise
            val incomeDiff = report.totalIncomePaise - report.previousMonthIncomePaise

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Comparison vs ${DateUtils.formatMonthYear(prevM, prevY)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ComparisonRow(
                        label = "Income Change",
                        diffPaise = incomeDiff,
                        currencySymbol = currencySymbol,
                        positiveIsGood = true
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    ComparisonRow(
                        label = "Spending Change",
                        diffPaise = expenseDiff,
                        currencySymbol = currencySymbol,
                        positiveIsGood = false
                    )
                }
            }
        }

        CategoryBreakdownCard(
            title = "Category-wise Spending Breakdown",
            breakdown = report.categoryBreakdown,
            currencySymbol = currencySymbol
        )
    }
}

@Composable
private fun YearlyReportContent(
    report: YearlyReportSummary,
    currencySymbol: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ReportSummaryCard(
            title = "Yearly Financial Summary (${report.year})",
            totalIncomePaise = report.totalIncomePaise,
            totalExpensePaise = report.totalExpensePaise,
            netSavingsPaise = report.netSavingsPaise,
            transactionSummary = "${report.totalTransactions} total (${report.incomeCount} income, ${report.expenseCount} expense)",
            currencySymbol = currencySymbol
        )

        if (report.activeMonthsBreakdown.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Month-by-Month Breakdown",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    report.activeMonthsBreakdown.forEachIndexed { idx, m ->
                        if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = DateUtils.formatMonthYear(m.month, m.year),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "+${MoneyUtils.formatPaise(m.incomePaise, currencySymbol)} / -${MoneyUtils.formatPaise(m.expensePaise, currencySymbol)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Net: ${MoneyUtils.formatPaise(m.savingsPaise, currencySymbol)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (m.savingsPaise >= 0L) incomeAccentColor() else expenseAccentColor()
                                )
                            }
                        }
                    }
                }
            }
        }

        CategoryBreakdownCard(
            title = "Yearly Category Breakdown",
            breakdown = report.categoryBreakdown,
            currencySymbol = currencySymbol
        )
    }
}

@Composable
private fun ReportSummaryCard(
    title: String,
    totalIncomePaise: Long,
    totalExpensePaise: Long,
    netSavingsPaise: Long,
    transactionSummary: String,
    currencySymbol: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            ReportKeyValueRow(
                label = "Total Income",
                value = MoneyUtils.formatPaise(totalIncomePaise, currencySymbol),
                valueColor = incomeAccentColor()
            )
            ReportKeyValueRow(
                label = "Total Expenses",
                value = MoneyUtils.formatPaise(totalExpensePaise, currencySymbol),
                valueColor = expenseAccentColor()
            )
            HorizontalDivider()
            ReportKeyValueRow(
                label = "Net Savings",
                value = MoneyUtils.formatPaise(netSavingsPaise, currencySymbol),
                valueColor = if (netSavingsPaise >= 0L) incomeAccentColor() else expenseAccentColor()
            )
            ReportKeyValueRow(
                label = "Transaction Count",
                value = transactionSummary,
                valueColor = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ReportKeyValueRow(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}

@Composable
private fun ComparisonRow(
    label: String,
    diffPaise: Long,
    currencySymbol: String,
    positiveIsGood: Boolean
) {
    val color = when {
        diffPaise == 0L -> MaterialTheme.colorScheme.onSurfaceVariant
        (diffPaise > 0L && positiveIsGood) || (diffPaise < 0L && !positiveIsGood) -> incomeAccentColor()
        else -> expenseAccentColor()
    }
    val formatted = MoneyUtils.formatPaise(diffPaise, currencySymbol, showPositiveSign = true)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = formatted,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun CategoryBreakdownCard(
    title: String,
    breakdown: List<CategorySpend>,
    currencySymbol: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            if (breakdown.isEmpty()) {
                Text(
                    text = "No expense categories recorded in this period.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                breakdown.forEach { item ->
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = item.category,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${MoneyUtils.formatPaise(item.amountPaise, currencySymbol)} (${item.percentage}%)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { (item.percentage / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = Color(item.colorHex),
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        }
    }
}

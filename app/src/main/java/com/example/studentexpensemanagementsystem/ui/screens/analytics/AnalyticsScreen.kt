package com.example.studentexpensemanagementsystem.ui.screens.analytics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studentexpensemanagementsystem.ui.components.CategoryPieChart
import com.example.studentexpensemanagementsystem.ui.components.EmptyStateCard
import com.example.studentexpensemanagementsystem.ui.components.IncomeVsExpenseBarChart
import com.example.studentexpensemanagementsystem.ui.components.MonthlyTrendLineChart
import com.example.studentexpensemanagementsystem.ui.components.ScreenTopHeader
import com.example.studentexpensemanagementsystem.ui.components.expenseAccentColor
import com.example.studentexpensemanagementsystem.ui.components.incomeAccentColor
import com.example.studentexpensemanagementsystem.util.MoneyUtils
import com.example.studentexpensemanagementsystem.viewmodel.AnalyticsUiState

/**
 * Analytics screen presenting Income vs Expenses bar chart, category pie chart,
 * multi-month trend chart, and spending insights from real Room transactions.
 */
@Composable
fun AnalyticsScreen(
    uiState: AnalyticsUiState,
    onBackClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ScreenTopHeader(
                title = "Analytics",
                subtitle = "Understand your spending patterns.",
                onBackClick = onBackClick
            )
        }

        if (!uiState.hasData) {
            item {
                EmptyStateCard(
                    title = "No analytics data yet",
                    message = "Add income and expense transactions to view visual charts, category breakdowns, and spending insights.",
                    icon = Icons.Rounded.BarChart
                )
            }
        } else {
            item {
                AnalyticsSectionCard(title = "Income vs Expenses") {
                    IncomeVsExpenseBarChart(
                        incomePaise = uiState.totalIncomePaise,
                        expensePaise = uiState.totalExpensePaise,
                        currencySymbol = uiState.currencySymbol
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Net Savings",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = MoneyUtils.formatPaise(uiState.netSavingsPaise, uiState.currencySymbol),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (uiState.netSavingsPaise >= 0L) incomeAccentColor() else expenseAccentColor()
                        )
                    }
                }
            }

            item {
                AnalyticsSectionCard(title = "Monthly Analytics (${uiState.currentMonthLabel})") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MiniMetricTile(
                            label = "Monthly Income",
                            value = MoneyUtils.formatPaise(uiState.monthlyIncomePaise, uiState.currencySymbol),
                            color = incomeAccentColor(),
                            modifier = Modifier.weight(1f)
                        )
                        MiniMetricTile(
                            label = "Monthly Expenses",
                            value = MoneyUtils.formatPaise(uiState.monthlyExpensePaise, uiState.currencySymbol),
                            color = expenseAccentColor(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    MiniMetricTile(
                        label = "Monthly Savings",
                        value = MoneyUtils.formatPaise(uiState.monthlySavingsPaise, uiState.currencySymbol),
                        color = if (uiState.monthlySavingsPaise >= 0L) incomeAccentColor() else expenseAccentColor(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                AnalyticsSectionCard(title = "Category-wise Expenses") {
                    if (uiState.categoryBreakdown.isEmpty()) {
                        Text(
                            text = "No expense transactions recorded yet to display a category breakdown.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        CategoryPieChart(
                            breakdown = uiState.categoryBreakdown,
                            currencySymbol = uiState.currencySymbol
                        )
                    }
                }
            }

            item {
                AnalyticsSectionCard(title = "Monthly Spending Trends") {
                    if (uiState.monthlyTrends.size >= 2) {
                        MonthlyTrendLineChart(
                            points = uiState.monthlyTrends,
                            currencySymbol = uiState.currencySymbol
                        )
                    } else {
                        Text(
                            text = "Monthly trend line chart will appear once transactions span at least 2 different months.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                AnalyticsSectionCard(title = "Spending Insights") {
                    InsightRow(
                        label = "Highest Spending Category",
                        value = uiState.highestSpendingCategory?.let {
                            "${it.category} (${MoneyUtils.formatPaise(it.amountPaise, uiState.currencySymbol)})"
                        } ?: "No expenses yet"
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    InsightRow(
                        label = "Lowest Spending Category",
                        value = uiState.lowestSpendingCategory?.let {
                            "${it.category} (${MoneyUtils.formatPaise(it.amountPaise, uiState.currencySymbol)})"
                        } ?: if (uiState.categoryBreakdown.size == 1) {
                            "Only 1 spending category so far"
                        } else {
                            "No expenses yet"
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    InsightRow(
                        label = "Total Transactions",
                        value = "${uiState.totalTransactionCount} (${uiState.totalExpenseCount} expenses)"
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    InsightRow(
                        label = "Average Expense",
                        value = MoneyUtils.formatPaise(uiState.averageExpensePaise, uiState.currencySymbol)
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun AnalyticsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun MiniMetricTile(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
private fun InsightRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

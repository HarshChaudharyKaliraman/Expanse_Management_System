package com.example.studentexpensemanagementsystem.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.studentexpensemanagementsystem.domain.BudgetProgress
import com.example.studentexpensemanagementsystem.ui.components.EmptyStateCard
import com.example.studentexpensemanagementsystem.ui.components.TransactionRecordCard
import com.example.studentexpensemanagementsystem.ui.components.expenseAccentColor
import com.example.studentexpensemanagementsystem.ui.components.incomeAccentColor
import com.example.studentexpensemanagementsystem.ui.theme.ExpenseSoftLight
import com.example.studentexpensemanagementsystem.ui.theme.IncomeSoftLight
import com.example.studentexpensemanagementsystem.ui.theme.NavyPrimary
import com.example.studentexpensemanagementsystem.util.MoneyUtils
import com.example.studentexpensemanagementsystem.viewmodel.DashboardUiState

/**
 * Main Dashboard screen displaying live database totals, quick actions, monthly summary,
 * active budget progress, and latest 5 transactions.
 */
@Composable
fun DashboardHomeScreen(
    uiState: DashboardUiState,
    onAddIncomeClick: () -> Unit,
    onAddExpenseClick: () -> Unit,
    onViewHistoryClick: () -> Unit,
    onManageBudgetsClick: () -> Unit,
    onLoadDemoDataClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            DashboardWelcomeHeader()
        }

        item {
            DashboardBalanceCard(
                totalBalancePaise = uiState.totalBalancePaise,
                totalIncomePaise = uiState.totalIncomePaise,
                totalExpensePaise = uiState.totalExpensePaise,
                currencySymbol = uiState.currencySymbol
            )
        }

        item {
            QuickActionsRow(
                onAddIncomeClick = onAddIncomeClick,
                onAddExpenseClick = onAddExpenseClick,
                onViewHistoryClick = onViewHistoryClick
            )
        }

        item {
            MonthlySummaryCard(
                monthLabel = uiState.currentMonthLabel,
                monthlyIncomePaise = uiState.monthlyIncomePaise,
                monthlyExpensePaise = uiState.monthlyExpensePaise,
                monthlySavingsPaise = uiState.monthlySavingsPaise,
                currencySymbol = uiState.currencySymbol
            )
        }

        item {
            BudgetOverviewSection(
                budgets = uiState.activeBudgets,
                currencySymbol = uiState.currencySymbol,
                onManageBudgetsClick = onManageBudgetsClick
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Transactions",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (uiState.recentTransactions.isNotEmpty()) {
                    TextButton(onClick = onViewHistoryClick) {
                        Text("View All")
                    }
                }
            }
        }

        if (uiState.recentTransactions.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No transactions recorded yet",
                    message = "Start by adding your allowance, scholarship, or daily expenses. You can also load sample student data to explore.",
                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                    actionLabel = "Add Expense",
                    onActionClick = onAddExpenseClick,
                    secondaryActionLabel = if (!uiState.hasSampleData) "Load Demo Data" else null,
                    onSecondaryActionClick = if (!uiState.hasSampleData) onLoadDemoDataClick else null
                )
            }
        } else {
            items(
                items = uiState.recentTransactions,
                key = { "${it.type.name}_${it.id}" }
            ) { record ->
                TransactionRecordCard(
                    record = record,
                    currencySymbol = uiState.currencySymbol,
                    onClick = onViewHistoryClick
                )
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun DashboardWelcomeHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Hello, Student!",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Manage your money wisely.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = "Student Profile",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun DashboardBalanceCard(
    totalBalancePaise: Long,
    totalIncomePaise: Long,
    totalExpensePaise: Long,
    currencySymbol: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = NavyPrimary,
                shape = RoundedCornerShape(22.dp)
            )
            .padding(22.dp)
    ) {
        Text(
            text = "Total Balance",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFCBD5E1)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = MoneyUtils.formatPaise(totalBalancePaise, currencySymbol),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowDownward,
                        contentDescription = null,
                        tint = IncomeSoftLight,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Total Income",
                        color = IncomeSoftLight,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = MoneyUtils.formatPaise(totalIncomePaise, currencySymbol),
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowUpward,
                        contentDescription = null,
                        tint = ExpenseSoftLight,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Total Expenses",
                        color = ExpenseSoftLight,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = MoneyUtils.formatPaise(totalExpensePaise, currencySymbol),
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionsRow(
    onAddIncomeClick: () -> Unit,
    onAddExpenseClick: () -> Unit,
    onViewHistoryClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        QuickActionTile(
            label = "Add Income",
            icon = Icons.Rounded.Add,
            tint = incomeAccentColor(),
            onClick = onAddIncomeClick,
            modifier = Modifier.weight(1f)
        )
        QuickActionTile(
            label = "Add Expense",
            icon = Icons.Rounded.Add,
            tint = expenseAccentColor(),
            onClick = onAddExpenseClick,
            modifier = Modifier.weight(1f)
        )
        QuickActionTile(
            label = "History",
            icon = Icons.Rounded.History,
            tint = MaterialTheme.colorScheme.primary,
            onClick = onViewHistoryClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MonthlySummaryCard(
    monthLabel: String,
    monthlyIncomePaise: Long,
    monthlyExpensePaise: Long,
    monthlySavingsPaise: Long,
    currencySymbol: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Monthly Summary",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = monthLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryStatBox(
                    label = "Income",
                    amount = MoneyUtils.formatPaise(monthlyIncomePaise, currencySymbol),
                    color = incomeAccentColor(),
                    modifier = Modifier.weight(1f)
                )
                SummaryStatBox(
                    label = "Expenses",
                    amount = MoneyUtils.formatPaise(monthlyExpensePaise, currencySymbol),
                    color = expenseAccentColor(),
                    modifier = Modifier.weight(1f)
                )
                SummaryStatBox(
                    label = "Savings",
                    amount = MoneyUtils.formatPaise(monthlySavingsPaise, currencySymbol),
                    color = if (monthlySavingsPaise >= 0L) incomeAccentColor() else expenseAccentColor(),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SummaryStatBox(
    label: String,
    amount: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = amount,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BudgetOverviewSection(
    budgets: List<BudgetProgress>,
    currencySymbol: String,
    onManageBudgetsClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Budget Overview",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onManageBudgetsClick) {
                    Text(if (budgets.isEmpty()) "Set Budget" else "Manage")
                }
            }

            if (budgets.isEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalanceWallet,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "No active budgets for this month. Create a monthly or category budget to track spending limits.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    budgets.take(3).forEach { progress ->
                        DashboardBudgetItem(
                            progress = progress,
                            currencySymbol = currencySymbol
                        )
                    }
                    if (budgets.size > 3) {
                        FilledTonalButton(
                            onClick = onManageBudgetsClick,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("View all ${budgets.size} budgets")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardBudgetItem(
    progress: BudgetProgress,
    currencySymbol: String
) {
    val barColor = if (progress.isExceeded) expenseAccentColor() else MaterialTheme.colorScheme.primary
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = progress.budget.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "${progress.percentageSpent}%",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (progress.isExceeded) expenseAccentColor() else MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress.progressFraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Spent ${MoneyUtils.formatPaise(progress.spentPaise, currencySymbol)} / ${MoneyUtils.formatPaise(progress.budget.limitPaise, currencySymbol)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (progress.isExceeded) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = expenseAccentColor(),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "Over ${MoneyUtils.formatPaise(progress.exceededByPaise, currencySymbol)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = expenseAccentColor()
                    )
                }
            } else {
                Text(
                    text = "Left ${MoneyUtils.formatPaise(progress.remainingPaise, currencySymbol)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = incomeAccentColor()
                )
            }
        }
    }
}

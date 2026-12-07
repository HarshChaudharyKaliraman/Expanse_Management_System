package com.example.studentexpensemanagementsystem.ui.screens.budgets

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.studentexpensemanagementsystem.data.entity.BudgetEntity
import com.example.studentexpensemanagementsystem.data.entity.CategoryEntity
import com.example.studentexpensemanagementsystem.domain.BudgetProgress
import com.example.studentexpensemanagementsystem.ui.components.ConfirmActionDialog
import com.example.studentexpensemanagementsystem.ui.components.EmptyStateCard
import com.example.studentexpensemanagementsystem.ui.components.MonthYearSelectorDialog
import com.example.studentexpensemanagementsystem.ui.components.ScreenTopHeader
import com.example.studentexpensemanagementsystem.ui.components.SelectableDropdownField
import com.example.studentexpensemanagementsystem.ui.components.expenseAccentColor
import com.example.studentexpensemanagementsystem.ui.components.expenseContainerColor
import com.example.studentexpensemanagementsystem.ui.components.incomeAccentColor
import com.example.studentexpensemanagementsystem.util.DateUtils
import com.example.studentexpensemanagementsystem.util.MoneyUtils
import com.example.studentexpensemanagementsystem.viewmodel.BudgetUiState

/**
 * Budget Management screen supporting monthly overall and category-wise budgets with live spending tracking.
 */
@Composable
fun BudgetsScreen(
    uiState: BudgetUiState,
    onBackClick: () -> Unit,
    onSelectMonthYear: (Int, Int) -> Unit,
    onSaveBudget: (
        existingBudget: BudgetEntity?,
        name: String,
        limitText: String,
        category: String?,
        month: Int,
        year: Int
    ) -> String?,
    onDeleteBudget: (BudgetEntity) -> Unit
) {
    var showMonthPicker by remember { mutableStateOf(false) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var editingBudget by remember { mutableStateOf<BudgetEntity?>(null) }
    var deletingBudget by remember { mutableStateOf<BudgetEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenTopHeader(
                title = "Budgets",
                subtitle = "Plan and monitor your monthly spending.",
                onBackClick = onBackClick,
                trailingContent = {
                    Button(
                        onClick = {
                            editingBudget = null
                            showBudgetDialog = true
                        }
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Create")
                    }
                }
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = DateUtils.formatMonthYear(uiState.selectedMonth, uiState.selectedYear),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Month Expenses: ${MoneyUtils.formatPaise(uiState.totalMonthlySpentPaise, uiState.currencySymbol)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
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

        if (uiState.budgets.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No budgets set for ${DateUtils.formatMonthYear(uiState.selectedMonth, uiState.selectedYear)}",
                    message = "Create an overall monthly budget or category-specific spending limits to stay on track.",
                    icon = Icons.Rounded.AccountBalanceWallet,
                    actionLabel = "Create Budget",
                    onActionClick = {
                        editingBudget = null
                        showBudgetDialog = true
                    }
                )
            }
        } else {
            items(
                items = uiState.budgets,
                key = { it.budget.id }
            ) { progress ->
                BudgetProgressCard(
                    progress = progress,
                    currencySymbol = uiState.currencySymbol,
                    onEditClick = {
                        editingBudget = progress.budget
                        showBudgetDialog = true
                    },
                    onDeleteClick = { deletingBudget = progress.budget }
                )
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

    if (showBudgetDialog) {
        BudgetFormDialog(
            existingBudget = editingBudget,
            expenseCategories = uiState.expenseCategories,
            defaultMonth = uiState.selectedMonth,
            defaultYear = uiState.selectedYear,
            currencySymbol = uiState.currencySymbol,
            onSave = { name, limitText, category, month, year ->
                onSaveBudget(editingBudget, name, limitText, category, month, year)
            },
            onDismiss = {
                showBudgetDialog = false
                editingBudget = null
            }
        )
    }

    deletingBudget?.let { budget ->
        ConfirmActionDialog(
            title = "Delete Budget",
            message = "Delete \"${budget.name}\" (${MoneyUtils.formatPaise(budget.limitPaise, uiState.currencySymbol)})?",
            onConfirm = {
                onDeleteBudget(budget)
                deletingBudget = null
            },
            onDismiss = { deletingBudget = null }
        )
    }
}

@Composable
private fun BudgetProgressCard(
    progress: BudgetProgress,
    currencySymbol: String,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val budget = progress.budget
    val statusColor = if (progress.isExceeded) expenseAccentColor() else MaterialTheme.colorScheme.primary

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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = budget.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = budget.category ?: "Overall Monthly Budget",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Row {
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit Budget")
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete Budget",
                            tint = expenseAccentColor()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Limit: ${MoneyUtils.formatPaise(budget.limitPaise, currencySymbol)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${progress.percentageSpent}% spent",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { progress.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = statusColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Spent: ${MoneyUtils.formatPaise(progress.spentPaise, currencySymbol)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (progress.isExceeded) {
                        "Remaining: ${MoneyUtils.formatPaise(0L, currencySymbol)}"
                    } else {
                        "Remaining: ${MoneyUtils.formatPaise(progress.remainingPaise, currencySymbol)}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (progress.isExceeded) expenseAccentColor() else incomeAccentColor()
                )
            }

            if (progress.isExceeded) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = expenseContainerColor()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = "Budget Exceeded",
                            tint = expenseAccentColor(),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Budget exceeded by ${MoneyUtils.formatPaise(progress.exceededByPaise, currencySymbol)}!",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = expenseAccentColor()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BudgetFormDialog(
    existingBudget: BudgetEntity?,
    expenseCategories: List<CategoryEntity>,
    defaultMonth: Int,
    defaultYear: Int,
    currencySymbol: String,
    onSave: (name: String, limitText: String, category: String?, month: Int, year: Int) -> String?,
    onDismiss: () -> Unit
) {
    val categoryNames = remember(expenseCategories) {
        expenseCategories.map { it.name }.ifEmpty {
            listOf("Food", "Transport", "Education", "Shopping", "Bills", "Entertainment", "Health", "Accommodation", "Other")
        }
    }

    var isOverall by remember { mutableStateOf(existingBudget?.category == null) }
    var name by remember { mutableStateOf(existingBudget?.name ?: "") }
    var limitText by remember {
        mutableStateOf(existingBudget?.let { MoneyUtils.paiseToInputString(it.limitPaise) } ?: "")
    }
    var selectedCategory by remember {
        mutableStateOf(existingBudget?.category ?: categoryNames.first())
    }
    val month = existingBudget?.month ?: defaultMonth
    val year = existingBudget?.year ?: defaultYear
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existingBudget == null) "Create Budget" else "Edit Budget",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "For ${DateUtils.formatMonthYear(month, year)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isOverall,
                        onClick = {
                            isOverall = true
                            if (name.isBlank()) name = "Monthly Overall Budget"
                            errorMessage = null
                        },
                        label = { Text("Overall Monthly") }
                    )
                    FilterChip(
                        selected = !isOverall,
                        onClick = {
                            isOverall = false
                            errorMessage = null
                        },
                        label = { Text("By Category") }
                    )
                }

                if (!isOverall) {
                    SelectableDropdownField(
                        label = "Expense Category *",
                        selectedOption = selectedCategory,
                        options = categoryNames,
                        onOptionSelected = {
                            selectedCategory = it
                            if (existingBudget == null && (name.isBlank() || name.endsWith("Budget"))) {
                                name = "$it Budget"
                            }
                            errorMessage = null
                        }
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                    },
                    label = { Text("Budget Name *") },
                    placeholder = { Text("e.g., Monthly Food Budget") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = limitText,
                    onValueChange = {
                        limitText = it
                        errorMessage = null
                    },
                    label = { Text("Budget Limit ($currencySymbol) *") },
                    placeholder = { Text("e.g., 10000") },
                    prefix = { Text("$currencySymbol ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cat = if (isOverall) null else selectedCategory
                    val err = onSave(name, limitText, cat, month, year)
                    if (err != null) {
                        errorMessage = err
                    } else {
                        onDismiss()
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

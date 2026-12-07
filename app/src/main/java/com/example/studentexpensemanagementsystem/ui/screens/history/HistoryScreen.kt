package com.example.studentexpensemanagementsystem.ui.screens.history

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studentexpensemanagementsystem.data.entity.CategoryEntity
import com.example.studentexpensemanagementsystem.data.entity.CategoryType
import com.example.studentexpensemanagementsystem.data.entity.ExpenseEntity
import com.example.studentexpensemanagementsystem.data.entity.IncomeEntity
import com.example.studentexpensemanagementsystem.domain.TransactionRecord
import com.example.studentexpensemanagementsystem.ui.components.ConfirmActionDialog
import com.example.studentexpensemanagementsystem.ui.components.DatePickerModalDialog
import com.example.studentexpensemanagementsystem.ui.components.EmptyStateCard
import com.example.studentexpensemanagementsystem.ui.components.ExpenseFormDialog
import com.example.studentexpensemanagementsystem.ui.components.IncomeFormDialog
import com.example.studentexpensemanagementsystem.ui.components.ScreenTopHeader
import com.example.studentexpensemanagementsystem.ui.components.SelectableDropdownField
import com.example.studentexpensemanagementsystem.ui.components.TransactionRecordCard
import com.example.studentexpensemanagementsystem.ui.components.expenseAccentColor
import com.example.studentexpensemanagementsystem.ui.components.incomeAccentColor
import com.example.studentexpensemanagementsystem.util.DateUtils
import com.example.studentexpensemanagementsystem.util.MoneyUtils
import com.example.studentexpensemanagementsystem.viewmodel.HistoryUiState
import com.example.studentexpensemanagementsystem.viewmodel.TransactionSortOption
import com.example.studentexpensemanagementsystem.viewmodel.TransactionTypeFilter

/**
 * Combined Transaction History screen with search, type/category/date-range filters, and sorting.
 */
@Composable
fun HistoryScreen(
    uiState: HistoryUiState,
    incomeCategories: List<CategoryEntity>,
    expenseCategories: List<CategoryEntity>,
    onSearchQueryChange: (String) -> Unit,
    onTypeFilterChange: (TransactionTypeFilter) -> Unit,
    onCategoryFilterChange: (String?) -> Unit,
    onDateRangeChange: (Long?, Long?) -> Unit,
    onSortOptionChange: (TransactionSortOption) -> Unit,
    onClearAllFilters: () -> Unit,
    onUpdateIncome: (IncomeEntity, String, String, String, Long, String) -> String?,
    onUpdateExpense: (ExpenseEntity, String, String, String, Long, String, String) -> String?,
    onDeleteTransaction: (TransactionRecord) -> Unit
) {
    var showFiltersPanel by remember { mutableStateOf(false) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
    var editingIncome by remember { mutableStateOf<IncomeEntity?>(null) }
    var editingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    var deletingRecord by remember { mutableStateOf<TransactionRecord?>(null) }

    val filter = uiState.filterState
    val hasActiveFilter = filter.searchQuery.isNotBlank() ||
        filter.typeFilter != TransactionTypeFilter.ALL ||
        filter.selectedCategory != null ||
        filter.startDateMillis != null ||
        filter.endDateMillis != null ||
        filter.sortOption != TransactionSortOption.NEWEST

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenTopHeader(
                title = "Transaction History",
                subtitle = "Search, filter, and sort all records.",
                trailingContent = {
                    OutlinedButton(onClick = { showFiltersPanel = !showFiltersPanel }) {
                        Icon(Icons.Rounded.FilterList, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (showFiltersPanel) "Hide" else "Filters")
                    }
                }
            )
        }

        item {
            OutlinedTextField(
                value = filter.searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search by transaction title or category...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (filter.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TransactionTypeFilter.entries.forEach { typeOption ->
                    FilterChip(
                        selected = filter.typeFilter == typeOption,
                        onClick = { onTypeFilterChange(typeOption) },
                        label = { Text(typeOption.label) }
                    )
                }
            }
        }

        if (showFiltersPanel) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val categoryOptions = listOf("All Categories") + uiState.availableCategories
                        SelectableDropdownField(
                            label = "Filter by Category",
                            selectedOption = filter.selectedCategory ?: "All Categories",
                            options = categoryOptions,
                            onOptionSelected = { selected ->
                                onCategoryFilterChange(if (selected == "All Categories") null else selected)
                            }
                        )

                        SelectableDropdownField(
                            label = "Sort By",
                            selectedOption = filter.sortOption.label,
                            options = TransactionSortOption.entries.map { it.label },
                            onOptionSelected = { label ->
                                val match = TransactionSortOption.entries.firstOrNull { it.label == label }
                                    ?: TransactionSortOption.NEWEST
                                onSortOptionChange(match)
                            }
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showStartPicker = true },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    filter.startDateMillis?.let { DateUtils.formatShortDate(it) } ?: "From Date"
                                )
                            }
                            OutlinedButton(
                                onClick = { showEndPicker = true },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    filter.endDateMillis?.let { DateUtils.formatShortDate(it) } ?: "To Date"
                                )
                            }
                        }

                        if (hasActiveFilter) {
                            TextButton(
                                onClick = onClearAllFilters,
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("Reset All Filters")
                            }
                        }
                    }
                }
            }
        }

        if (uiState.transactions.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${uiState.transactions.size} transaction(s)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (uiState.filteredIncomePaise > 0L) {
                            Text(
                                text = "+${MoneyUtils.formatPaise(uiState.filteredIncomePaise, uiState.currencySymbol)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = incomeAccentColor()
                            )
                        }
                        if (uiState.filteredExpensePaise > 0L) {
                            Text(
                                text = "-${MoneyUtils.formatPaise(uiState.filteredExpensePaise, uiState.currencySymbol)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = expenseAccentColor()
                            )
                        }
                    }
                }
            }
        }

        if (uiState.transactions.isEmpty()) {
            item {
                EmptyStateCard(
                    title = if (uiState.totalCountBeforeFilter == 0) {
                        "No transactions yet"
                    } else {
                        "No matching transactions"
                    },
                    message = if (uiState.totalCountBeforeFilter == 0) {
                        "Transactions added under Income and Expenses will appear here."
                    } else {
                        "Try adjusting your search query, category filter, or date range."
                    },
                    icon = Icons.Rounded.SearchOff,
                    actionLabel = if (hasActiveFilter) "Clear Filters" else null,
                    onActionClick = if (hasActiveFilter) onClearAllFilters else null
                )
            }
        } else {
            items(
                items = uiState.transactions,
                key = { "${it.type.name}_${it.id}" }
            ) { record ->
                TransactionRecordCard(
                    record = record,
                    currencySymbol = uiState.currencySymbol,
                    onClick = {
                        when (record.type) {
                            CategoryType.INCOME -> editingIncome = record.toIncomeEntity()
                            CategoryType.EXPENSE -> editingExpense = record.toExpenseEntity()
                        }
                    },
                    onEditClick = {
                        when (record.type) {
                            CategoryType.INCOME -> editingIncome = record.toIncomeEntity()
                            CategoryType.EXPENSE -> editingExpense = record.toExpenseEntity()
                        }
                    },
                    onDeleteClick = { deletingRecord = record }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    if (showStartPicker) {
        DatePickerModalDialog(
            initialLocalMillis = filter.startDateMillis ?: DateUtils.todayMillis(),
            onDateSelected = { picked ->
                onDateRangeChange(picked, filter.endDateMillis)
                showStartPicker = false
            },
            onDismiss = { showStartPicker = false }
        )
    }

    if (showEndPicker) {
        DatePickerModalDialog(
            initialLocalMillis = filter.endDateMillis ?: DateUtils.todayMillis(),
            onDateSelected = { picked ->
                onDateRangeChange(filter.startDateMillis, picked)
                showEndPicker = false
            },
            onDismiss = { showEndPicker = false }
        )
    }

    editingIncome?.let { income ->
        IncomeFormDialog(
            existingIncome = income,
            categories = incomeCategories,
            currencySymbol = uiState.currencySymbol,
            onSave = { title, amountText, category, dateMillis, note ->
                onUpdateIncome(income, title, amountText, category, dateMillis, note)
            },
            onDismiss = { editingIncome = null }
        )
    }

    editingExpense?.let { expense ->
        ExpenseFormDialog(
            existingExpense = expense,
            categories = expenseCategories,
            currencySymbol = uiState.currencySymbol,
            onSave = { title, amountText, category, dateMillis, paymentMethod, note ->
                onUpdateExpense(expense, title, amountText, category, dateMillis, paymentMethod, note)
            },
            onDismiss = { editingExpense = null }
        )
    }

    deletingRecord?.let { record ->
        ConfirmActionDialog(
            title = "Delete Transaction",
            message = "Delete \"${record.title}\" (${MoneyUtils.formatPaise(record.amountPaise, uiState.currencySymbol)})?",
            onConfirm = {
                onDeleteTransaction(record)
                deletingRecord = null
            },
            onDismiss = { deletingRecord = null }
        )
    }
}

private fun TransactionRecord.toIncomeEntity(): IncomeEntity = IncomeEntity(
    id = id,
    title = title,
    amountPaise = amountPaise,
    category = category,
    dateMillis = dateMillis,
    note = note,
    isSample = isSample,
    createdAt = createdAt
)

private fun TransactionRecord.toExpenseEntity(): ExpenseEntity = ExpenseEntity(
    id = id,
    title = title,
    amountPaise = amountPaise,
    category = category,
    dateMillis = dateMillis,
    paymentMethod = paymentMethod ?: "Other",
    note = note,
    isSample = isSample,
    createdAt = createdAt
)

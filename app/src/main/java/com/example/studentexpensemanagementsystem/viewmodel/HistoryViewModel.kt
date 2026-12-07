package com.example.studentexpensemanagementsystem.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentexpensemanagementsystem.data.entity.CategoryType
import com.example.studentexpensemanagementsystem.data.entity.ExpenseEntity
import com.example.studentexpensemanagementsystem.data.entity.IncomeEntity
import com.example.studentexpensemanagementsystem.data.repository.FinanceRepository
import com.example.studentexpensemanagementsystem.data.repository.SettingsRepository
import com.example.studentexpensemanagementsystem.domain.TransactionRecord
import com.example.studentexpensemanagementsystem.util.DateUtils
import com.example.studentexpensemanagementsystem.util.FinanceCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TransactionTypeFilter(val label: String) {
    ALL("All"),
    INCOME("Income"),
    EXPENSE("Expenses")
}

enum class TransactionSortOption(val label: String) {
    NEWEST("Newest First"),
    OLDEST("Oldest First"),
    HIGHEST_AMOUNT("Highest Amount"),
    LOWEST_AMOUNT("Lowest Amount")
}

data class HistoryFilterState(
    val searchQuery: String = "",
    val typeFilter: TransactionTypeFilter = TransactionTypeFilter.ALL,
    val selectedCategory: String? = null,
    val startDateMillis: Long? = null,
    val endDateMillis: Long? = null,
    val sortOption: TransactionSortOption = TransactionSortOption.NEWEST
)

data class HistoryUiState(
    val transactions: List<TransactionRecord> = emptyList(),
    val totalCountBeforeFilter: Int = 0,
    val availableCategories: List<String> = emptyList(),
    val filterState: HistoryFilterState = HistoryFilterState(),
    val currencySymbol: String = "₹",
    val filteredIncomePaise: Long = 0L,
    val filteredExpensePaise: Long = 0L
)

/**
 * ViewModel powering combined transaction history with search, type/category/date-range filters,
 * and multiple sort options.
 */
class HistoryViewModel(
    private val financeRepository: FinanceRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val filterFlow = MutableStateFlow(HistoryFilterState())

    val uiState: StateFlow<HistoryUiState> = combine(
        financeRepository.observeAllIncomes(),
        financeRepository.observeAllExpenses(),
        financeRepository.observeAllCategories(),
        settingsRepository.settings,
        filterFlow
    ) { incomes, expenses, categories, settings, filter ->
        val allCombined = FinanceCalculator.combineTransactions(incomes, expenses)

        val categoryOptions = when (filter.typeFilter) {
            TransactionTypeFilter.ALL -> categories.map { it.name }.distinct().sorted()
            TransactionTypeFilter.INCOME ->
                categories.filter { it.type == CategoryType.INCOME }.map { it.name }.sorted()
            TransactionTypeFilter.EXPENSE ->
                categories.filter { it.type == CategoryType.EXPENSE }.map { it.name }.sorted()
        }

        val startBound = filter.startDateMillis?.let { DateUtils.startOfDayMillis(it) }
        val endBound = filter.endDateMillis?.let { DateUtils.endOfDayMillis(it) }
        val query = filter.searchQuery.trim()

        val filtered = allCombined.filter { tx ->
            val matchesType = when (filter.typeFilter) {
                TransactionTypeFilter.ALL -> true
                TransactionTypeFilter.INCOME -> tx.type == CategoryType.INCOME
                TransactionTypeFilter.EXPENSE -> tx.type == CategoryType.EXPENSE
            }
            val matchesCategory = filter.selectedCategory == null || tx.category == filter.selectedCategory
            val matchesQuery = query.isEmpty() ||
                tx.title.contains(query, ignoreCase = true) ||
                tx.category.contains(query, ignoreCase = true)
            val matchesStart = startBound == null || tx.dateMillis >= startBound
            val matchesEnd = endBound == null || tx.dateMillis <= endBound
            matchesType && matchesCategory && matchesQuery && matchesStart && matchesEnd
        }

        val sorted = when (filter.sortOption) {
            TransactionSortOption.NEWEST -> filtered.sortedWith(
                compareByDescending<TransactionRecord> { it.dateMillis }.thenByDescending { it.createdAt }
            )
            TransactionSortOption.OLDEST -> filtered.sortedWith(
                compareBy<TransactionRecord> { it.dateMillis }.thenBy { it.createdAt }
            )
            TransactionSortOption.HIGHEST_AMOUNT -> filtered.sortedByDescending { it.amountPaise }
            TransactionSortOption.LOWEST_AMOUNT -> filtered.sortedBy { it.amountPaise }
        }

        val filteredInc = sorted.filter { it.type == CategoryType.INCOME }.sumOf { it.amountPaise }
        val filteredExp = sorted.filter { it.type == CategoryType.EXPENSE }.sumOf { it.amountPaise }

        HistoryUiState(
            transactions = sorted,
            totalCountBeforeFilter = allCombined.size,
            availableCategories = categoryOptions,
            filterState = filter,
            currencySymbol = settings.currencySymbol,
            filteredIncomePaise = filteredInc,
            filteredExpensePaise = filteredExp
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HistoryUiState()
    )

    fun updateSearchQuery(query: String) {
        filterFlow.value = filterFlow.value.copy(searchQuery = query)
    }

    fun updateTypeFilter(typeFilter: TransactionTypeFilter) {
        val currentCat = filterFlow.value.selectedCategory
        filterFlow.value = filterFlow.value.copy(
            typeFilter = typeFilter,
            selectedCategory = if (typeFilter == TransactionTypeFilter.ALL) currentCat else null
        )
    }

    fun updateCategoryFilter(category: String?) {
        filterFlow.value = filterFlow.value.copy(selectedCategory = category)
    }

    fun updateDateRange(startMillis: Long?, endMillis: Long?) {
        filterFlow.value = filterFlow.value.copy(
            startDateMillis = startMillis,
            endDateMillis = endMillis
        )
    }

    fun updateSortOption(option: TransactionSortOption) {
        filterFlow.value = filterFlow.value.copy(sortOption = option)
    }

    fun clearAllFilters() {
        filterFlow.value = HistoryFilterState()
    }

    fun deleteTransaction(record: TransactionRecord) {
        viewModelScope.launch {
            when (record.type) {
                CategoryType.INCOME -> financeRepository.deleteIncome(
                    IncomeEntity(
                        id = record.id,
                        title = record.title,
                        amountPaise = record.amountPaise,
                        category = record.category,
                        dateMillis = record.dateMillis,
                        note = record.note,
                        isSample = record.isSample,
                        createdAt = record.createdAt
                    )
                )
                CategoryType.EXPENSE -> financeRepository.deleteExpense(
                    ExpenseEntity(
                        id = record.id,
                        title = record.title,
                        amountPaise = record.amountPaise,
                        category = record.category,
                        dateMillis = record.dateMillis,
                        paymentMethod = record.paymentMethod ?: "Other",
                        note = record.note,
                        isSample = record.isSample,
                        createdAt = record.createdAt
                    )
                )
            }
        }
    }
}

package com.example.studentexpensemanagementsystem.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentexpensemanagementsystem.data.repository.FinanceRepository
import com.example.studentexpensemanagementsystem.data.repository.SettingsRepository
import com.example.studentexpensemanagementsystem.domain.CategorySpend
import com.example.studentexpensemanagementsystem.domain.MonthlyTrendPoint
import com.example.studentexpensemanagementsystem.util.DateUtils
import com.example.studentexpensemanagementsystem.util.FinanceCalculator
import com.example.studentexpensemanagementsystem.util.MoneyUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class AnalyticsUiState(
    val totalIncomePaise: Long = 0L,
    val totalExpensePaise: Long = 0L,
    val netSavingsPaise: Long = 0L,
    val currentMonthLabel: String = "",
    val monthlyIncomePaise: Long = 0L,
    val monthlyExpensePaise: Long = 0L,
    val monthlySavingsPaise: Long = 0L,
    val categoryBreakdown: List<CategorySpend> = emptyList(),
    val monthlyTrends: List<MonthlyTrendPoint> = emptyList(),
    val highestSpendingCategory: CategorySpend? = null,
    val lowestSpendingCategory: CategorySpend? = null,
    val totalTransactionCount: Int = 0,
    val totalExpenseCount: Int = 0,
    val averageExpensePaise: Long = 0L,
    val hasData: Boolean = false,
    val currencySymbol: String = "₹"
)

/**
 * ViewModel providing real-time analytics metrics, category breakdown, trends, and insights.
 */
class AnalyticsViewModel(
    financeRepository: FinanceRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    val uiState: StateFlow<AnalyticsUiState> = combine(
        financeRepository.observeAllIncomes(),
        financeRepository.observeAllExpenses(),
        financeRepository.observeAllCategories(),
        settingsRepository.settings
    ) { incomes, expenses, categories, settings ->
        val totalIncome = incomes.sumOf { it.amountPaise }
        val totalExpense = expenses.sumOf { it.amountPaise }

        val (currentMonth, currentYear) = DateUtils.currentMonthYear()
        val (monthStart, monthEnd) = DateUtils.monthRangeMillis(currentMonth, currentYear)
        val monthlyIncome = incomes.filter { it.dateMillis in monthStart..monthEnd }.sumOf { it.amountPaise }
        val monthlyExpense = expenses.filter { it.dateMillis in monthStart..monthEnd }.sumOf { it.amountPaise }

        val breakdown = FinanceCalculator.calculateCategoryBreakdown(expenses, categories)
        val trends = FinanceCalculator.calculateMonthlyTrends(incomes, expenses, maxMonths = 6)

        val highest = breakdown.firstOrNull()
        val lowest = if (breakdown.size >= 2) breakdown.lastOrNull() else null

        AnalyticsUiState(
            totalIncomePaise = totalIncome,
            totalExpensePaise = totalExpense,
            netSavingsPaise = totalIncome - totalExpense,
            currentMonthLabel = DateUtils.formatMonthYear(currentMonth, currentYear),
            monthlyIncomePaise = monthlyIncome,
            monthlyExpensePaise = monthlyExpense,
            monthlySavingsPaise = monthlyIncome - monthlyExpense,
            categoryBreakdown = breakdown,
            monthlyTrends = trends,
            highestSpendingCategory = highest,
            lowestSpendingCategory = lowest,
            totalTransactionCount = incomes.size + expenses.size,
            totalExpenseCount = expenses.size,
            averageExpensePaise = MoneyUtils.calculateAveragePaise(totalExpense, expenses.size),
            hasData = incomes.isNotEmpty() || expenses.isNotEmpty(),
            currencySymbol = settings.currencySymbol
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AnalyticsUiState()
    )
}

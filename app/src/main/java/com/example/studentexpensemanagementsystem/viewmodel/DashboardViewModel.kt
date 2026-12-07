package com.example.studentexpensemanagementsystem.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentexpensemanagementsystem.data.repository.FinanceRepository
import com.example.studentexpensemanagementsystem.data.repository.SettingsRepository
import com.example.studentexpensemanagementsystem.domain.BudgetProgress
import com.example.studentexpensemanagementsystem.domain.TransactionRecord
import com.example.studentexpensemanagementsystem.util.DateUtils
import com.example.studentexpensemanagementsystem.util.FinanceCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * UI state for the main Dashboard screen.
 */
data class DashboardUiState(
    val totalBalancePaise: Long = 0L,
    val totalIncomePaise: Long = 0L,
    val totalExpensePaise: Long = 0L,
    val monthlyIncomePaise: Long = 0L,
    val monthlyExpensePaise: Long = 0L,
    val monthlySavingsPaise: Long = 0L,
    val currentMonthLabel: String = "",
    val recentTransactions: List<TransactionRecord> = emptyList(),
    val activeBudgets: List<BudgetProgress> = emptyList(),
    val hasAnyTransactions: Boolean = false,
    val hasSampleData: Boolean = false,
    val currencySymbol: String = "₹",
    val isLoading: Boolean = true
)

/**
 * ViewModel aggregating database flows into Dashboard totals, monthly summary, recent transactions,
 * and active budget progress.
 */
class DashboardViewModel(
    private val financeRepository: FinanceRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        financeRepository.observeAllIncomes(),
        financeRepository.observeAllExpenses(),
        financeRepository.observeAllBudgets(),
        settingsRepository.settings
    ) { incomes, expenses, budgets, settings ->
        val (currentMonth, currentYear) = DateUtils.currentMonthYear()
        val (monthStart, monthEnd) = DateUtils.monthRangeMillis(currentMonth, currentYear)

        val totalIncome = incomes.sumOf { it.amountPaise }
        val totalExpense = expenses.sumOf { it.amountPaise }
        val monthlyIncome = incomes
            .filter { it.dateMillis in monthStart..monthEnd }
            .sumOf { it.amountPaise }
        val monthlyExpense = expenses
            .filter { it.dateMillis in monthStart..monthEnd }
            .sumOf { it.amountPaise }

        val recent = FinanceCalculator.combineTransactions(incomes, expenses).take(5)
        val currentMonthBudgets = budgets.filter { it.month == currentMonth && it.year == currentYear }
        val budgetProgress = FinanceCalculator.calculateBudgetProgress(currentMonthBudgets, expenses)

        DashboardUiState(
            totalBalancePaise = totalIncome - totalExpense,
            totalIncomePaise = totalIncome,
            totalExpensePaise = totalExpense,
            monthlyIncomePaise = monthlyIncome,
            monthlyExpensePaise = monthlyExpense,
            monthlySavingsPaise = monthlyIncome - monthlyExpense,
            currentMonthLabel = DateUtils.formatMonthYear(currentMonth, currentYear),
            recentTransactions = recent,
            activeBudgets = budgetProgress,
            hasAnyTransactions = incomes.isNotEmpty() || expenses.isNotEmpty(),
            hasSampleData = incomes.any { it.isSample } || expenses.any { it.isSample } || budgets.any { it.isSample },
            currencySymbol = settings.currencySymbol,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    fun loadDemoData() {
        viewModelScope.launch {
            financeRepository.loadSampleData()
        }
    }
}

package com.example.studentexpensemanagementsystem.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentexpensemanagementsystem.data.entity.BudgetEntity
import com.example.studentexpensemanagementsystem.data.entity.CategoryEntity
import com.example.studentexpensemanagementsystem.data.entity.CategoryType
import com.example.studentexpensemanagementsystem.data.repository.FinanceRepository
import com.example.studentexpensemanagementsystem.data.repository.SettingsRepository
import com.example.studentexpensemanagementsystem.domain.BudgetProgress
import com.example.studentexpensemanagementsystem.util.DateUtils
import com.example.studentexpensemanagementsystem.util.FinanceCalculator
import com.example.studentexpensemanagementsystem.util.MoneyUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BudgetUiState(
    val selectedMonth: Int = DateUtils.currentMonthYear().first,
    val selectedYear: Int = DateUtils.currentMonthYear().second,
    val budgets: List<BudgetProgress> = emptyList(),
    val expenseCategories: List<CategoryEntity> = emptyList(),
    val totalMonthlySpentPaise: Long = 0L,
    val currencySymbol: String = "₹",
    val feedbackMessage: String? = null
)

/**
 * ViewModel managing monthly overall and category-wise budgets and accurate expense progress.
 */
class BudgetViewModel(
    private val financeRepository: FinanceRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val initialMonthYear = DateUtils.currentMonthYear()
    private val monthYearFlow = MutableStateFlow(initialMonthYear)
    private val feedbackFlow = MutableStateFlow<String?>(null)

    private val dataFlow = combine(
        financeRepository.observeAllBudgets(),
        financeRepository.observeAllExpenses(),
        financeRepository.observeCategoriesByType(CategoryType.EXPENSE)
    ) { budgets, expenses, categories ->
        Triple(budgets, expenses, categories)
    }

    val uiState: StateFlow<BudgetUiState> = combine(
        dataFlow,
        settingsRepository.settings,
        monthYearFlow,
        feedbackFlow
    ) { (allBudgets, allExpenses, categories), settings, (month, year), feedback ->
        val monthBudgets = allBudgets.filter { it.month == month && it.year == year }
        val progressList = FinanceCalculator.calculateBudgetProgress(monthBudgets, allExpenses)
        val (start, end) = DateUtils.monthRangeMillis(month, year)
        val totalMonthExpenses = allExpenses
            .filter { it.dateMillis in start..end }
            .sumOf { it.amountPaise }

        BudgetUiState(
            selectedMonth = month,
            selectedYear = year,
            budgets = progressList,
            expenseCategories = categories,
            totalMonthlySpentPaise = totalMonthExpenses,
            currencySymbol = settings.currencySymbol,
            feedbackMessage = feedback
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BudgetUiState()
    )

    fun selectMonthYear(month: Int, year: Int) {
        monthYearFlow.value = month to year
    }

    fun validateAndSaveBudget(
        existingBudget: BudgetEntity?,
        name: String,
        limitText: String,
        category: String?,
        month: Int,
        year: Int
    ): String? {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            return "Budget name cannot be empty."
        }
        val limitPaise = MoneyUtils.parseRupeesToPaise(limitText)
            ?: return "Enter a valid budget limit greater than zero."

        val existingList = uiState.value.budgets.map { it.budget }
        val duplicate = existingList.firstOrNull {
            it.month == month &&
                it.year == year &&
                it.category == category &&
                it.id != existingBudget?.id
        }
        if (duplicate != null) {
            val scopeLabel = category ?: "Overall Monthly"
            return "A $scopeLabel budget already exists for ${DateUtils.formatMonthYear(month, year)}."
        }

        viewModelScope.launch {
            if (existingBudget == null) {
                financeRepository.insertBudget(
                    BudgetEntity(
                        name = trimmedName,
                        limitPaise = limitPaise,
                        category = category,
                        month = month,
                        year = year,
                        isSample = false
                    )
                )
                feedbackFlow.value = "Budget created"
            } else {
                financeRepository.updateBudget(
                    existingBudget.copy(
                        name = trimmedName,
                        limitPaise = limitPaise,
                        category = category,
                        month = month,
                        year = year,
                        isSample = false
                    )
                )
                feedbackFlow.value = "Budget updated"
            }
        }
        return null
    }

    fun deleteBudget(budget: BudgetEntity) {
        viewModelScope.launch {
            financeRepository.deleteBudget(budget)
            feedbackFlow.value = "Budget deleted"
        }
    }

    fun clearFeedback() {
        feedbackFlow.value = null
    }
}

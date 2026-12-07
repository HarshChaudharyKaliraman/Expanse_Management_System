package com.example.studentexpensemanagementsystem.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentexpensemanagementsystem.data.entity.CategoryEntity
import com.example.studentexpensemanagementsystem.data.entity.CategoryType
import com.example.studentexpensemanagementsystem.data.entity.ExpenseEntity
import com.example.studentexpensemanagementsystem.data.repository.FinanceRepository
import com.example.studentexpensemanagementsystem.data.repository.SettingsRepository
import com.example.studentexpensemanagementsystem.util.MoneyUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * UI state for the Expense Management screen.
 */
data class ExpenseUiState(
    val expenses: List<ExpenseEntity> = emptyList(),
    val totalExpensePaise: Long = 0L,
    val categories: List<CategoryEntity> = emptyList(),
    val currencySymbol: String = "₹",
    val feedbackMessage: String? = null
)

/**
 * ViewModel managing CRUD operations and validation for expense records.
 */
class ExpenseViewModel(
    private val financeRepository: FinanceRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val feedbackFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ExpenseUiState> = combine(
        financeRepository.observeAllExpenses(),
        financeRepository.observeCategoriesByType(CategoryType.EXPENSE),
        settingsRepository.settings,
        feedbackFlow
    ) { expenses, categories, settings, feedback ->
        ExpenseUiState(
            expenses = expenses,
            totalExpensePaise = expenses.sumOf { it.amountPaise },
            categories = categories,
            currencySymbol = settings.currencySymbol,
            feedbackMessage = feedback
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExpenseUiState()
    )

    /**
     * Validates and inserts or updates an expense record.
     * Returns null on success or an error message if validation fails.
     */
    fun validateAndSaveExpense(
        existingExpense: ExpenseEntity?,
        title: String,
        amountText: String,
        category: String,
        dateMillis: Long,
        paymentMethod: String,
        note: String
    ): String? {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) {
            return "Expense title cannot be empty."
        }
        val paise = MoneyUtils.parseRupeesToPaise(amountText)
            ?: return "Enter a valid amount greater than zero (up to 2 decimal places)."
        if (category.isBlank()) {
            return "Please select an expense category."
        }
        if (paymentMethod.isBlank()) {
            return "Please select a payment method."
        }

        viewModelScope.launch {
            if (existingExpense == null) {
                financeRepository.insertExpense(
                    ExpenseEntity(
                        title = trimmedTitle,
                        amountPaise = paise,
                        category = category,
                        dateMillis = dateMillis,
                        paymentMethod = paymentMethod,
                        note = note.trim(),
                        isSample = false
                    )
                )
                feedbackFlow.value = "Expense added"
            } else {
                financeRepository.updateExpense(
                    existingExpense.copy(
                        title = trimmedTitle,
                        amountPaise = paise,
                        category = category,
                        dateMillis = dateMillis,
                        paymentMethod = paymentMethod,
                        note = note.trim(),
                        isSample = false
                    )
                )
                feedbackFlow.value = "Expense updated"
            }
        }
        return null
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            financeRepository.deleteExpense(expense)
            feedbackFlow.value = "Expense deleted"
        }
    }

    fun clearFeedback() {
        feedbackFlow.value = null
    }
}

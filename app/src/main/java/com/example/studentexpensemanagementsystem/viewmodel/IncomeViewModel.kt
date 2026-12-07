package com.example.studentexpensemanagementsystem.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentexpensemanagementsystem.data.entity.CategoryEntity
import com.example.studentexpensemanagementsystem.data.entity.CategoryType
import com.example.studentexpensemanagementsystem.data.entity.IncomeEntity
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
 * UI state for the Income Management screen.
 */
data class IncomeUiState(
    val incomes: List<IncomeEntity> = emptyList(),
    val totalIncomePaise: Long = 0L,
    val categories: List<CategoryEntity> = emptyList(),
    val currencySymbol: String = "₹",
    val feedbackMessage: String? = null
)

/**
 * ViewModel managing CRUD operations and validation for income records.
 */
class IncomeViewModel(
    private val financeRepository: FinanceRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val feedbackFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<IncomeUiState> = combine(
        financeRepository.observeAllIncomes(),
        financeRepository.observeCategoriesByType(CategoryType.INCOME),
        settingsRepository.settings,
        feedbackFlow
    ) { incomes, categories, settings, feedback ->
        IncomeUiState(
            incomes = incomes,
            totalIncomePaise = incomes.sumOf { it.amountPaise },
            categories = categories,
            currencySymbol = settings.currencySymbol,
            feedbackMessage = feedback
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = IncomeUiState()
    )

    /**
     * Validates and inserts or updates an income record.
     * Returns null on success or an error message if validation fails.
     */
    fun validateAndSaveIncome(
        existingIncome: IncomeEntity?,
        title: String,
        amountText: String,
        category: String,
        dateMillis: Long,
        note: String
    ): String? {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) {
            return "Income title cannot be empty."
        }
        val paise = MoneyUtils.parseRupeesToPaise(amountText)
            ?: return "Enter a valid amount greater than zero (up to 2 decimal places)."
        if (category.isBlank()) {
            return "Please select an income category."
        }

        viewModelScope.launch {
            if (existingIncome == null) {
                financeRepository.insertIncome(
                    IncomeEntity(
                        title = trimmedTitle,
                        amountPaise = paise,
                        category = category,
                        dateMillis = dateMillis,
                        note = note.trim(),
                        isSample = false
                    )
                )
                feedbackFlow.value = "Income added"
            } else {
                financeRepository.updateIncome(
                    existingIncome.copy(
                        title = trimmedTitle,
                        amountPaise = paise,
                        category = category,
                        dateMillis = dateMillis,
                        note = note.trim(),
                        isSample = false
                    )
                )
                feedbackFlow.value = "Income updated"
            }
        }
        return null
    }

    fun deleteIncome(income: IncomeEntity) {
        viewModelScope.launch {
            financeRepository.deleteIncome(income)
            feedbackFlow.value = "Income deleted"
        }
    }

    fun clearFeedback() {
        feedbackFlow.value = null
    }
}

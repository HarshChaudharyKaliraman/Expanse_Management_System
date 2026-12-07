package com.example.studentexpensemanagementsystem.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentexpensemanagementsystem.data.repository.AppSettings
import com.example.studentexpensemanagementsystem.data.repository.AppThemeMode
import com.example.studentexpensemanagementsystem.data.repository.FinanceRepository
import com.example.studentexpensemanagementsystem.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val hasSampleData: Boolean = false,
    val totalRecordsCount: Int = 0,
    val feedbackMessage: String? = null
)

/**
 * ViewModel managing theme settings, demo data initialization/cleanup, and full data reset.
 */
class SettingsViewModel(
    private val financeRepository: FinanceRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val feedbackFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.settings,
        financeRepository.observeAllIncomes(),
        financeRepository.observeAllExpenses(),
        financeRepository.observeAllBudgets(),
        feedbackFlow
    ) { settings, incomes, expenses, budgets, feedback ->
        val hasSample = incomes.any { it.isSample } ||
            expenses.any { it.isSample } ||
            budgets.any { it.isSample }

        SettingsUiState(
            settings = settings,
            hasSampleData = hasSample,
            totalRecordsCount = incomes.size + expenses.size + budgets.size,
            feedbackMessage = feedback
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    fun setThemeMode(mode: AppThemeMode) {
        settingsRepository.setThemeMode(mode)
    }

    fun loadSampleData() {
        viewModelScope.launch {
            val inserted = financeRepository.loadSampleData()
            feedbackFlow.value = if (inserted) {
                "Sample student records loaded"
            } else {
                "Sample records are already loaded"
            }
        }
    }

    fun clearSampleData() {
        viewModelScope.launch {
            financeRepository.clearSampleData()
            feedbackFlow.value = "Sample/demo records cleared"
        }
    }

    fun clearAllRecords() {
        viewModelScope.launch {
            financeRepository.clearAllRecords()
            feedbackFlow.value = "All application records cleared"
        }
    }

    fun clearFeedback() {
        feedbackFlow.value = null
    }
}

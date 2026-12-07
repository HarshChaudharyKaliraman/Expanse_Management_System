package com.example.studentexpensemanagementsystem.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentexpensemanagementsystem.data.repository.FinanceRepository
import com.example.studentexpensemanagementsystem.data.repository.SettingsRepository
import com.example.studentexpensemanagementsystem.domain.MonthlyReportSummary
import com.example.studentexpensemanagementsystem.domain.YearlyReportSummary
import com.example.studentexpensemanagementsystem.util.DateUtils
import com.example.studentexpensemanagementsystem.util.FinanceCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ReportsUiState(
    val selectedMonth: Int = DateUtils.currentMonthYear().first,
    val selectedYear: Int = DateUtils.currentMonthYear().second,
    val monthlyReport: MonthlyReportSummary? = null,
    val yearlyReport: YearlyReportSummary? = null,
    val currencySymbol: String = "₹"
)

/**
 * ViewModel generating Monthly and Yearly financial reports from saved database transactions.
 */
class ReportsViewModel(
    financeRepository: FinanceRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val monthYearFlow = MutableStateFlow(DateUtils.currentMonthYear())

    val uiState: StateFlow<ReportsUiState> = combine(
        financeRepository.observeAllIncomes(),
        financeRepository.observeAllExpenses(),
        financeRepository.observeAllCategories(),
        settingsRepository.settings,
        monthYearFlow
    ) { incomes, expenses, categories, settings, (month, year) ->
        val monthly = FinanceCalculator.buildMonthlyReport(month, year, incomes, expenses, categories)
        val yearly = FinanceCalculator.buildYearlyReport(year, incomes, expenses, categories)

        ReportsUiState(
            selectedMonth = month,
            selectedYear = year,
            monthlyReport = monthly,
            yearlyReport = yearly,
            currencySymbol = settings.currencySymbol
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ReportsUiState()
    )

    fun selectMonthYear(month: Int, year: Int) {
        monthYearFlow.value = month to year
    }
}

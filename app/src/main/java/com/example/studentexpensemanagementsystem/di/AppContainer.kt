package com.example.studentexpensemanagementsystem.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.studentexpensemanagementsystem.data.database.AppDatabase
import com.example.studentexpensemanagementsystem.data.repository.FinanceRepository
import com.example.studentexpensemanagementsystem.data.repository.SettingsRepository
import com.example.studentexpensemanagementsystem.viewmodel.AnalyticsViewModel
import com.example.studentexpensemanagementsystem.viewmodel.BudgetViewModel
import com.example.studentexpensemanagementsystem.viewmodel.CategoryViewModel
import com.example.studentexpensemanagementsystem.viewmodel.DashboardViewModel
import com.example.studentexpensemanagementsystem.viewmodel.ExpenseViewModel
import com.example.studentexpensemanagementsystem.viewmodel.HistoryViewModel
import com.example.studentexpensemanagementsystem.viewmodel.IncomeViewModel
import com.example.studentexpensemanagementsystem.viewmodel.ReportsViewModel
import com.example.studentexpensemanagementsystem.viewmodel.SettingsViewModel

/**
 * Simple manual dependency container scoped to the application context.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val database: AppDatabase by lazy { AppDatabase.getInstance(appContext) }
    val financeRepository: FinanceRepository by lazy { FinanceRepository(database) }
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(appContext) }

    val viewModelFactory: ViewModelProvider.Factory by lazy {
        FinanceViewModelFactory(financeRepository, settingsRepository)
    }
}

/**
 * Factory creating screen ViewModels with repository dependencies.
 */
class FinanceViewModelFactory(
    private val financeRepository: FinanceRepository,
    private val settingsRepository: SettingsRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(DashboardViewModel::class.java) ->
                DashboardViewModel(financeRepository, settingsRepository) as T
            modelClass.isAssignableFrom(IncomeViewModel::class.java) ->
                IncomeViewModel(financeRepository, settingsRepository) as T
            modelClass.isAssignableFrom(ExpenseViewModel::class.java) ->
                ExpenseViewModel(financeRepository, settingsRepository) as T
            modelClass.isAssignableFrom(HistoryViewModel::class.java) ->
                HistoryViewModel(financeRepository, settingsRepository) as T
            modelClass.isAssignableFrom(CategoryViewModel::class.java) ->
                CategoryViewModel(financeRepository) as T
            modelClass.isAssignableFrom(BudgetViewModel::class.java) ->
                BudgetViewModel(financeRepository, settingsRepository) as T
            modelClass.isAssignableFrom(AnalyticsViewModel::class.java) ->
                AnalyticsViewModel(financeRepository, settingsRepository) as T
            modelClass.isAssignableFrom(ReportsViewModel::class.java) ->
                ReportsViewModel(financeRepository, settingsRepository) as T
            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(financeRepository, settingsRepository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

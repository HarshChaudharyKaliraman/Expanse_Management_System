package com.example.studentexpensemanagementsystem.data.repository

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Supported application theme preferences.
 */
enum class AppThemeMode(val label: String) {
    SYSTEM("System Default"),
    LIGHT("Light Theme"),
    DARK("Dark Theme")
}

/**
 * Persisted application preferences.
 */
data class AppSettings(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val currencySymbol: String = "₹"
)

/**
 * Repository managing lightweight local application preferences via SharedPreferences.
 */
class SettingsRepository(context: Context) {

    private val prefs: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun readSettings(): AppSettings {
        val modeName = prefs.getString(KEY_THEME_MODE, AppThemeMode.SYSTEM.name)
        val mode = AppThemeMode.entries.firstOrNull { it.name == modeName } ?: AppThemeMode.SYSTEM
        val currency = prefs.getString(KEY_CURRENCY_SYMBOL, "₹") ?: "₹"
        return AppSettings(themeMode = mode, currencySymbol = currency)
    }

    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
        _settings.value = _settings.value.copy(themeMode = mode)
    }

    private companion object {
        const val PREFS_NAME = "student_expense_settings"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_CURRENCY_SYMBOL = "currency_symbol"
    }
}

package com.example.studentexpensemanagementsystem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studentexpensemanagementsystem.data.repository.AppThemeMode
import com.example.studentexpensemanagementsystem.di.AppContainer
import com.example.studentexpensemanagementsystem.ui.theme.StudentExpenseManagementSystemTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appContainer = remember { AppContainer(applicationContext) }
            val settings by appContainer.settingsRepository.settings.collectAsStateWithLifecycle()

            val useDarkTheme = when (settings.themeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }

            StudentExpenseManagementSystemTheme(darkTheme = useDarkTheme) {
                DashboardScreen(appContainer = appContainer)
            }
        }
    }
}

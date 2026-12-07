package com.example.studentexpensemanagementsystem.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = NavyLight,
    onPrimary = Color(0xFF0B1C34),
    primaryContainer = NavySecondary,
    onPrimaryContainer = Color(0xFFDDE8FA),
    secondary = IncomeGreenDark,
    onSecondary = Color(0xFF062E18),
    secondaryContainer = IncomeContainerDark,
    onSecondaryContainer = Color(0xFFA7F3D0),
    tertiary = ExpenseRedDark,
    onTertiary = Color(0xFF3F0B0D),
    background = SlateBackgroundDark,
    onBackground = Color(0xFFE9EEF5),
    surface = SlateSurfaceDark,
    onSurface = Color(0xFFE9EEF5),
    surfaceVariant = SlateSurfaceVariantDark,
    onSurfaceVariant = Color(0xFFB4C0D3),
    error = ExpenseRedDark,
    errorContainer = ExpenseContainerDark,
    onErrorContainer = Color(0xFFFECACA),
    outline = Color(0xFF3A4961)
)

private val LightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE7F7),
    onPrimaryContainer = NavyPrimary,
    secondary = IncomeGreenLight,
    onSecondary = Color.White,
    secondaryContainer = IncomeContainerLight,
    onSecondaryContainer = Color(0xFF0C4A2A),
    tertiary = ExpenseRedLight,
    onTertiary = Color.White,
    background = SlateBackgroundLight,
    onBackground = Color(0xFF111827),
    surface = SlateSurfaceLight,
    onSurface = Color(0xFF111827),
    surfaceVariant = SlateSurfaceVariantLight,
    onSurfaceVariant = Color(0xFF4B5B73),
    error = ExpenseRedLight,
    errorContainer = ExpenseContainerLight,
    onErrorContainer = Color(0xFF7F1D1D),
    outline = Color(0xFFCBD5E1)
)

@Composable
fun StudentExpenseManagementSystemTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

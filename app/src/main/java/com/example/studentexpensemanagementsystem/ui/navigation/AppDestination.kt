package com.example.studentexpensemanagementsystem.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Navigation routes for all eight core sections plus Category Management.
 */
object AppRoutes {
    const val HOME = "home"
    const val INCOME = "income"
    const val EXPENSES = "expenses"
    const val HISTORY = "history"
    const val MORE = "more"

    const val BUDGETS = "budgets"
    const val ANALYTICS = "analytics"
    const val REPORTS = "reports"
    const val SETTINGS = "settings"
    const val CATEGORIES = "categories"

    val moreSubRoutes = setOf(BUDGETS, ANALYTICS, REPORTS, SETTINGS, CATEGORIES)
}

/**
 * Exactly five bottom navigation destinations matching the required application navigation structure.
 */
enum class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    HOME(AppRoutes.HOME, "Home", Icons.Rounded.Home),
    INCOME(AppRoutes.INCOME, "Income", Icons.Rounded.ArrowDownward),
    EXPENSES(AppRoutes.EXPENSES, "Expenses", Icons.Rounded.ArrowUpward),
    HISTORY(AppRoutes.HISTORY, "History", Icons.Rounded.History),
    MORE(AppRoutes.MORE, "More", Icons.Rounded.MoreHoriz)
}

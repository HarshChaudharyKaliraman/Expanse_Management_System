package com.example.studentexpensemanagementsystem

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.studentexpensemanagementsystem.di.AppContainer
import com.example.studentexpensemanagementsystem.ui.components.ExpenseFormDialog
import com.example.studentexpensemanagementsystem.ui.components.IncomeFormDialog
import com.example.studentexpensemanagementsystem.ui.navigation.AppRoutes
import com.example.studentexpensemanagementsystem.ui.navigation.BottomNavItem
import com.example.studentexpensemanagementsystem.ui.screens.analytics.AnalyticsScreen
import com.example.studentexpensemanagementsystem.ui.screens.budgets.BudgetsScreen
import com.example.studentexpensemanagementsystem.ui.screens.categories.CategoriesScreen
import com.example.studentexpensemanagementsystem.ui.screens.dashboard.DashboardHomeScreen
import com.example.studentexpensemanagementsystem.ui.screens.expenses.ExpensesScreen
import com.example.studentexpensemanagementsystem.ui.screens.history.HistoryScreen
import com.example.studentexpensemanagementsystem.ui.screens.income.IncomeScreen
import com.example.studentexpensemanagementsystem.ui.screens.more.MoreMenuScreen
import com.example.studentexpensemanagementsystem.ui.screens.reports.ReportsScreen
import com.example.studentexpensemanagementsystem.ui.screens.settings.SettingsScreen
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
 * Root application shell preserving the DashboardScreen entry point with five-tab bottom navigation,
 * More menu sub-destinations, ViewModel state management, and global feedback snackbar.
 */
@Composable
fun DashboardScreen(appContainer: AppContainer? = null) {
    val context = LocalContext.current
    val container = remember(appContainer) { appContainer ?: AppContainer(context.applicationContext) }
    val factory = container.viewModelFactory

    val dashboardViewModel: DashboardViewModel = viewModel(factory = factory)
    val incomeViewModel: IncomeViewModel = viewModel(factory = factory)
    val expenseViewModel: ExpenseViewModel = viewModel(factory = factory)
    val historyViewModel: HistoryViewModel = viewModel(factory = factory)
    val categoryViewModel: CategoryViewModel = viewModel(factory = factory)
    val budgetViewModel: BudgetViewModel = viewModel(factory = factory)
    val analyticsViewModel: AnalyticsViewModel = viewModel(factory = factory)
    val reportsViewModel: ReportsViewModel = viewModel(factory = factory)
    val settingsViewModel: SettingsViewModel = viewModel(factory = factory)

    val dashboardState by dashboardViewModel.uiState.collectAsStateWithLifecycle()
    val incomeState by incomeViewModel.uiState.collectAsStateWithLifecycle()
    val expenseState by expenseViewModel.uiState.collectAsStateWithLifecycle()
    val historyState by historyViewModel.uiState.collectAsStateWithLifecycle()
    val categoryState by categoryViewModel.uiState.collectAsStateWithLifecycle()
    val budgetState by budgetViewModel.uiState.collectAsStateWithLifecycle()
    val analyticsState by analyticsViewModel.uiState.collectAsStateWithLifecycle()
    val reportsState by reportsViewModel.uiState.collectAsStateWithLifecycle()
    val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoutes.HOME
    val snackbarHostState = remember { SnackbarHostState() }

    var showQuickIncomeDialog by remember { mutableStateOf(false) }
    var showQuickExpenseDialog by remember { mutableStateOf(false) }

    LaunchedEffect(incomeState.feedbackMessage) {
        incomeState.feedbackMessage?.let {
            snackbarHostState.showSnackbar(it)
            incomeViewModel.clearFeedback()
        }
    }
    LaunchedEffect(expenseState.feedbackMessage) {
        expenseState.feedbackMessage?.let {
            snackbarHostState.showSnackbar(it)
            expenseViewModel.clearFeedback()
        }
    }
    LaunchedEffect(categoryState.feedbackMessage) {
        categoryState.feedbackMessage?.let {
            snackbarHostState.showSnackbar(it)
            categoryViewModel.clearFeedback()
        }
    }
    LaunchedEffect(budgetState.feedbackMessage) {
        budgetState.feedbackMessage?.let {
            snackbarHostState.showSnackbar(it)
            budgetViewModel.clearFeedback()
        }
    }
    LaunchedEffect(settingsState.feedbackMessage) {
        settingsState.feedbackMessage?.let {
            snackbarHostState.showSnackbar(it)
            settingsViewModel.clearFeedback()
        }
    }

    fun navigateToTopTab(route: String) {
        if (route == AppRoutes.MORE && currentRoute in AppRoutes.moreSubRoutes) {
            navController.popBackStack(AppRoutes.MORE, inclusive = false)
            return
        }
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar {
                BottomNavItem.entries.forEach { item ->
                    val isSelected = when (item) {
                        BottomNavItem.MORE ->
                            currentRoute == AppRoutes.MORE || currentRoute in AppRoutes.moreSubRoutes
                        else -> currentRoute == item.route
                    }

                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { navigateToTopTab(item.route) },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoutes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppRoutes.HOME) {
                DashboardHomeScreen(
                    uiState = dashboardState,
                    onAddIncomeClick = { showQuickIncomeDialog = true },
                    onAddExpenseClick = { showQuickExpenseDialog = true },
                    onViewHistoryClick = { navigateToTopTab(AppRoutes.HISTORY) },
                    onManageBudgetsClick = { navController.navigate(AppRoutes.BUDGETS) },
                    onLoadDemoDataClick = { dashboardViewModel.loadDemoData() }
                )
            }

            composable(AppRoutes.INCOME) {
                IncomeScreen(
                    uiState = incomeState,
                    onSaveIncome = { existing, title, amountText, category, dateMillis, note ->
                        incomeViewModel.validateAndSaveIncome(
                            existingIncome = existing,
                            title = title,
                            amountText = amountText,
                            category = category,
                            dateMillis = dateMillis,
                            note = note
                        )
                    },
                    onDeleteIncome = { incomeViewModel.deleteIncome(it) },
                    onManageCategoriesClick = { navController.navigate(AppRoutes.CATEGORIES) }
                )
            }

            composable(AppRoutes.EXPENSES) {
                ExpensesScreen(
                    uiState = expenseState,
                    onSaveExpense = { existing, title, amountText, category, dateMillis, paymentMethod, note ->
                        expenseViewModel.validateAndSaveExpense(
                            existingExpense = existing,
                            title = title,
                            amountText = amountText,
                            category = category,
                            dateMillis = dateMillis,
                            paymentMethod = paymentMethod,
                            note = note
                        )
                    },
                    onDeleteExpense = { expenseViewModel.deleteExpense(it) },
                    onManageCategoriesClick = { navController.navigate(AppRoutes.CATEGORIES) }
                )
            }

            composable(AppRoutes.HISTORY) {
                HistoryScreen(
                    uiState = historyState,
                    incomeCategories = incomeState.categories,
                    expenseCategories = expenseState.categories,
                    onSearchQueryChange = historyViewModel::updateSearchQuery,
                    onTypeFilterChange = historyViewModel::updateTypeFilter,
                    onCategoryFilterChange = historyViewModel::updateCategoryFilter,
                    onDateRangeChange = historyViewModel::updateDateRange,
                    onSortOptionChange = historyViewModel::updateSortOption,
                    onClearAllFilters = historyViewModel::clearAllFilters,
                    onUpdateIncome = { existing, title, amountText, category, dateMillis, note ->
                        incomeViewModel.validateAndSaveIncome(
                            existingIncome = existing,
                            title = title,
                            amountText = amountText,
                            category = category,
                            dateMillis = dateMillis,
                            note = note
                        )
                    },
                    onUpdateExpense = { existing, title, amountText, category, dateMillis, paymentMethod, note ->
                        expenseViewModel.validateAndSaveExpense(
                            existingExpense = existing,
                            title = title,
                            amountText = amountText,
                            category = category,
                            dateMillis = dateMillis,
                            paymentMethod = paymentMethod,
                            note = note
                        )
                    },
                    onDeleteTransaction = historyViewModel::deleteTransaction
                )
            }

            composable(AppRoutes.MORE) {
                MoreMenuScreen(
                    onOpenBudgets = { navController.navigate(AppRoutes.BUDGETS) },
                    onOpenAnalytics = { navController.navigate(AppRoutes.ANALYTICS) },
                    onOpenReports = { navController.navigate(AppRoutes.REPORTS) },
                    onOpenSettings = { navController.navigate(AppRoutes.SETTINGS) },
                    onOpenCategories = { navController.navigate(AppRoutes.CATEGORIES) }
                )
            }

            composable(AppRoutes.BUDGETS) {
                BudgetsScreen(
                    uiState = budgetState,
                    onBackClick = { navController.popBackStack() },
                    onSelectMonthYear = budgetViewModel::selectMonthYear,
                    onSaveBudget = budgetViewModel::validateAndSaveBudget,
                    onDeleteBudget = budgetViewModel::deleteBudget
                )
            }

            composable(AppRoutes.ANALYTICS) {
                AnalyticsScreen(
                    uiState = analyticsState,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(AppRoutes.REPORTS) {
                ReportsScreen(
                    uiState = reportsState,
                    onBackClick = { navController.popBackStack() },
                    onSelectMonthYear = reportsViewModel::selectMonthYear
                )
            }

            composable(AppRoutes.CATEGORIES) {
                CategoriesScreen(
                    uiState = categoryState,
                    onBackClick = { navController.popBackStack() },
                    onAddCategory = categoryViewModel::addCategory,
                    onRenameCategory = categoryViewModel::renameCategory,
                    onDeleteCategory = categoryViewModel::deleteCategory,
                    onConfirmReassignDelete = categoryViewModel::confirmReassignAndDelete,
                    onDismissReassignDialog = categoryViewModel::dismissReassignDialog
                )
            }

            composable(AppRoutes.SETTINGS) {
                SettingsScreen(
                    uiState = settingsState,
                    onBackClick = { navController.popBackStack() },
                    onThemeChange = settingsViewModel::setThemeMode,
                    onLoadSampleData = settingsViewModel::loadSampleData,
                    onClearSampleData = settingsViewModel::clearSampleData,
                    onClearAllRecords = settingsViewModel::clearAllRecords
                )
            }
        }
    }

    if (showQuickIncomeDialog) {
        IncomeFormDialog(
            existingIncome = null,
            categories = incomeState.categories,
            currencySymbol = incomeState.currencySymbol,
            onSave = { title, amountText, category, dateMillis, note ->
                incomeViewModel.validateAndSaveIncome(
                    existingIncome = null,
                    title = title,
                    amountText = amountText,
                    category = category,
                    dateMillis = dateMillis,
                    note = note
                )
            },
            onDismiss = { showQuickIncomeDialog = false }
        )
    }

    if (showQuickExpenseDialog) {
        ExpenseFormDialog(
            existingExpense = null,
            categories = expenseState.categories,
            currencySymbol = expenseState.currencySymbol,
            onSave = { title, amountText, category, dateMillis, paymentMethod, note ->
                expenseViewModel.validateAndSaveExpense(
                    existingExpense = null,
                    title = title,
                    amountText = amountText,
                    category = category,
                    dateMillis = dateMillis,
                    paymentMethod = paymentMethod,
                    note = note
                )
            },
            onDismiss = { showQuickExpenseDialog = false }
        )
    }
}

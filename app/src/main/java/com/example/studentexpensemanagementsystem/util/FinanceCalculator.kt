package com.example.studentexpensemanagementsystem.util

import com.example.studentexpensemanagementsystem.data.entity.BudgetEntity
import com.example.studentexpensemanagementsystem.data.entity.CategoryEntity
import com.example.studentexpensemanagementsystem.data.entity.CategoryType
import com.example.studentexpensemanagementsystem.data.entity.ExpenseEntity
import com.example.studentexpensemanagementsystem.data.entity.IncomeEntity
import com.example.studentexpensemanagementsystem.domain.BudgetProgress
import com.example.studentexpensemanagementsystem.domain.CategorySpend
import com.example.studentexpensemanagementsystem.domain.MonthlyReportSummary
import com.example.studentexpensemanagementsystem.domain.MonthlyTrendPoint
import com.example.studentexpensemanagementsystem.domain.TransactionRecord
import com.example.studentexpensemanagementsystem.domain.YearlyReportSummary

/**
 * Pure, deterministic calculation functions using integer paise arithmetic.
 */
object FinanceCalculator {

    fun combineTransactions(
        incomes: List<IncomeEntity>,
        expenses: List<ExpenseEntity>
    ): List<TransactionRecord> {
        val incomeRecords = incomes.map {
            TransactionRecord(
                id = it.id,
                title = it.title,
                amountPaise = it.amountPaise,
                category = it.category,
                dateMillis = it.dateMillis,
                type = CategoryType.INCOME,
                paymentMethod = null,
                note = it.note,
                isSample = it.isSample,
                createdAt = it.createdAt
            )
        }
        val expenseRecords = expenses.map {
            TransactionRecord(
                id = it.id,
                title = it.title,
                amountPaise = it.amountPaise,
                category = it.category,
                dateMillis = it.dateMillis,
                type = CategoryType.EXPENSE,
                paymentMethod = it.paymentMethod,
                note = it.note,
                isSample = it.isSample,
                createdAt = it.createdAt
            )
        }
        return (incomeRecords + expenseRecords).sortedWith(
            compareByDescending<TransactionRecord> { it.dateMillis }
                .thenByDescending { it.createdAt }
        )
    }

    /**
     * Computes progress for each budget using ONLY expense records in that budget's month/year
     * and optional category. Income is never counted as spending.
     */
    fun calculateBudgetProgress(
        budgets: List<BudgetEntity>,
        expenses: List<ExpenseEntity>
    ): List<BudgetProgress> {
        return budgets.map { budget ->
            val (startMillis, endMillis) = DateUtils.monthRangeMillis(budget.month, budget.year)
            val spentPaise = expenses
                .asSequence()
                .filter { it.dateMillis in startMillis..endMillis }
                .filter { budget.category == null || it.category == budget.category }
                .sumOf { it.amountPaise }

            val remainingPaise = budget.limitPaise - spentPaise
            val isExceeded = spentPaise > budget.limitPaise
            val exceededByPaise = if (isExceeded) spentPaise - budget.limitPaise else 0L
            val percentageSpent = MoneyUtils.calculatePercentageInt(spentPaise, budget.limitPaise)
            val progressFraction = MoneyUtils.calculateProgressFraction(spentPaise, budget.limitPaise)

            BudgetProgress(
                budget = budget,
                spentPaise = spentPaise,
                remainingPaise = remainingPaise,
                percentageSpent = percentageSpent,
                progressFraction = progressFraction,
                isExceeded = isExceeded,
                exceededByPaise = exceededByPaise
            )
        }
    }

    fun calculateCategoryBreakdown(
        expenses: List<ExpenseEntity>,
        categories: List<CategoryEntity>
    ): List<CategorySpend> {
        if (expenses.isEmpty()) return emptyList()
        val totalExpensePaise = expenses.sumOf { it.amountPaise }
        val colorMap = categories
            .filter { it.type == CategoryType.EXPENSE }
            .associate { it.name to it.colorHex }

        return expenses
            .groupBy { it.category }
            .map { (category, list) ->
                val sum = list.sumOf { it.amountPaise }
                CategorySpend(
                    category = category,
                    amountPaise = sum,
                    percentage = MoneyUtils.calculatePercentageInt(sum, totalExpensePaise),
                    colorHex = colorMap[category] ?: fallbackColorFor(category)
                )
            }
            .sortedByDescending { it.amountPaise }
    }

    fun calculateMonthlyTrends(
        incomes: List<IncomeEntity>,
        expenses: List<ExpenseEntity>,
        maxMonths: Int = 6
    ): List<MonthlyTrendPoint> {
        val monthKeys = (incomes.map { DateUtils.monthYearOf(it.dateMillis) } +
            expenses.map { DateUtils.monthYearOf(it.dateMillis) })
            .distinct()
            .sortedWith(compareBy<Pair<Int, Int>> { it.second }.thenBy { it.first })
            .takeLast(maxMonths)

        return monthKeys.map { (month, year) ->
            val (start, end) = DateUtils.monthRangeMillis(month, year)
            val incomeSum = incomes.filter { it.dateMillis in start..end }.sumOf { it.amountPaise }
            val expenseSum = expenses.filter { it.dateMillis in start..end }.sumOf { it.amountPaise }
            MonthlyTrendPoint(
                month = month,
                year = year,
                label = "${DateUtils.shortMonthName(month)} ${year % 100}",
                incomePaise = incomeSum,
                expensePaise = expenseSum,
                savingsPaise = incomeSum - expenseSum
            )
        }
    }

    fun buildMonthlyReport(
        month: Int,
        year: Int,
        incomes: List<IncomeEntity>,
        expenses: List<ExpenseEntity>,
        categories: List<CategoryEntity>
    ): MonthlyReportSummary {
        val (start, end) = DateUtils.monthRangeMillis(month, year)
        val monthIncomes = incomes.filter { it.dateMillis in start..end }
        val monthExpenses = expenses.filter { it.dateMillis in start..end }

        val incomeSum = monthIncomes.sumOf { it.amountPaise }
        val expenseSum = monthExpenses.sumOf { it.amountPaise }

        val (prevMonth, prevYear) = DateUtils.previousMonthYear(month, year)
        val (prevStart, prevEnd) = DateUtils.monthRangeMillis(prevMonth, prevYear)
        val prevIncomes = incomes.filter { it.dateMillis in prevStart..prevEnd }
        val prevExpenses = expenses.filter { it.dateMillis in prevStart..prevEnd }
        val prevIncomeSum = prevIncomes.sumOf { it.amountPaise }
        val prevExpenseSum = prevExpenses.sumOf { it.amountPaise }

        return MonthlyReportSummary(
            month = month,
            year = year,
            totalIncomePaise = incomeSum,
            totalExpensePaise = expenseSum,
            netSavingsPaise = incomeSum - expenseSum,
            incomeCount = monthIncomes.size,
            expenseCount = monthExpenses.size,
            totalTransactions = monthIncomes.size + monthExpenses.size,
            categoryBreakdown = calculateCategoryBreakdown(monthExpenses, categories),
            previousMonthIncomePaise = prevIncomeSum,
            previousMonthExpensePaise = prevExpenseSum,
            previousMonthSavingsPaise = prevIncomeSum - prevExpenseSum,
            hasPreviousMonthData = prevIncomes.isNotEmpty() || prevExpenses.isNotEmpty()
        )
    }

    fun buildYearlyReport(
        year: Int,
        incomes: List<IncomeEntity>,
        expenses: List<ExpenseEntity>,
        categories: List<CategoryEntity>
    ): YearlyReportSummary {
        val (start, end) = DateUtils.yearRangeMillis(year)
        val yearIncomes = incomes.filter { it.dateMillis in start..end }
        val yearExpenses = expenses.filter { it.dateMillis in start..end }

        val incomeSum = yearIncomes.sumOf { it.amountPaise }
        val expenseSum = yearExpenses.sumOf { it.amountPaise }

        val monthlyBreakdown = (1..12).mapNotNull { month ->
            val (mStart, mEnd) = DateUtils.monthRangeMillis(month, year)
            val mInc = yearIncomes.filter { it.dateMillis in mStart..mEnd }
            val mExp = yearExpenses.filter { it.dateMillis in mStart..mEnd }
            if (mInc.isEmpty() && mExp.isEmpty()) {
                null
            } else {
                val mIncSum = mInc.sumOf { it.amountPaise }
                val mExpSum = mExp.sumOf { it.amountPaise }
                MonthlyTrendPoint(
                    month = month,
                    year = year,
                    label = DateUtils.shortMonthName(month),
                    incomePaise = mIncSum,
                    expensePaise = mExpSum,
                    savingsPaise = mIncSum - mExpSum
                )
            }
        }

        return YearlyReportSummary(
            year = year,
            totalIncomePaise = incomeSum,
            totalExpensePaise = expenseSum,
            netSavingsPaise = incomeSum - expenseSum,
            incomeCount = yearIncomes.size,
            expenseCount = yearExpenses.size,
            totalTransactions = yearIncomes.size + yearExpenses.size,
            categoryBreakdown = calculateCategoryBreakdown(yearExpenses, categories),
            activeMonthsBreakdown = monthlyBreakdown
        )
    }

    private fun fallbackColorFor(name: String): Long {
        val palette = listOf(
            0xFFE67E22L, 0xFF2980B9L, 0xFF8E44ADL, 0xFFE91E63L,
            0xFF16A085L, 0xFFF39C12L, 0xFFE74C3CL, 0xFF3F51B5L
        )
        val index = kotlin.math.abs(name.hashCode()) % palette.size
        return palette[index]
    }
}

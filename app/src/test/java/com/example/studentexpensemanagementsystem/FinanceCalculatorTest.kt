package com.example.studentexpensemanagementsystem

import com.example.studentexpensemanagementsystem.data.database.DefaultCategories
import com.example.studentexpensemanagementsystem.data.entity.BudgetEntity
import com.example.studentexpensemanagementsystem.data.entity.ExpenseEntity
import com.example.studentexpensemanagementsystem.data.entity.IncomeEntity
import com.example.studentexpensemanagementsystem.util.DateUtils
import com.example.studentexpensemanagementsystem.util.FinanceCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FinanceCalculatorTest {

    @Test
    fun budgetCalculation_ignoresIncomeAndOtherMonthsAndDetectsExceeded() {
        val (monthStart, _) = DateUtils.monthRangeMillis(12, 2026)
        val decDate = DateUtils.normalizeLocalMillisToDay(monthStart + 86_400_000L)
        val (novStart, _) = DateUtils.monthRangeMillis(11, 2026)
        val novDate = DateUtils.normalizeLocalMillisToDay(novStart + 86_400_000L)

        val expenses = listOf(
            ExpenseEntity(id = 1, title = "Mess", amountPaise = 2_500_00L, category = "Food", dateMillis = decDate, paymentMethod = "UPI"),
            ExpenseEntity(id = 2, title = "Snacks", amountPaise = 1_500_00L, category = "Food", dateMillis = decDate, paymentMethod = "Cash"),
            ExpenseEntity(id = 3, title = "Bus", amountPaise = 1_000_00L, category = "Transport", dateMillis = decDate, paymentMethod = "UPI"),
            ExpenseEntity(id = 4, title = "Nov Food", amountPaise = 9_000_00L, category = "Food", dateMillis = novDate, paymentMethod = "UPI")
        )

        val overallBudget = BudgetEntity(id = 1, name = "Dec Overall", limitPaise = 10_000_00L, category = null, month = 12, year = 2026)
        val foodBudget = BudgetEntity(id = 2, name = "Dec Food", limitPaise = 3_000_00L, category = "Food", month = 12, year = 2026)

        val results = FinanceCalculator.calculateBudgetProgress(listOf(overallBudget, foodBudget), expenses)
        assertEquals(2, results.size)

        val overall = results[0]
        assertEquals(5_000_00L, overall.spentPaise)
        assertEquals(5_000_00L, overall.remainingPaise)
        assertEquals(50, overall.percentageSpent)
        assertFalse(overall.isExceeded)
        assertEquals(0L, overall.exceededByPaise)

        val food = results[1]
        assertEquals(4_000_00L, food.spentPaise)
        assertEquals(-1_000_00L, food.remainingPaise)
        assertEquals(133, food.percentageSpent)
        assertTrue(food.isExceeded)
        assertEquals(1_000_00L, food.exceededByPaise)
    }

    @Test
    fun monthlyAndYearlyReports_aggregateTotalsAndComparisonAccurately() {
        val (novStart, _) = DateUtils.monthRangeMillis(11, 2026)
        val novDate = DateUtils.normalizeLocalMillisToDay(novStart + 86_400_000L)
        val (decStart, _) = DateUtils.monthRangeMillis(12, 2026)
        val decDate = DateUtils.normalizeLocalMillisToDay(decStart + 86_400_000L)

        val incomes = listOf(
            IncomeEntity(id = 1, title = "Nov Allowance", amountPaise = 10_000_00L, category = "Monthly Allowance", dateMillis = novDate),
            IncomeEntity(id = 2, title = "Dec Allowance", amountPaise = 18_000_00L, category = "Monthly Allowance", dateMillis = decDate)
        )
        val expenses = listOf(
            ExpenseEntity(id = 1, title = "Nov Books", amountPaise = 2_000_00L, category = "Education", dateMillis = novDate, paymentMethod = "UPI"),
            ExpenseEntity(id = 2, title = "Dec Food", amountPaise = 2_500_00L, category = "Food", dateMillis = decDate, paymentMethod = "UPI"),
            ExpenseEntity(id = 3, title = "Dec Bus", amountPaise = 1_000_00L, category = "Transport", dateMillis = decDate, paymentMethod = "Cash"),
            ExpenseEntity(id = 4, title = "Dec Books", amountPaise = 2_000_00L, category = "Education", dateMillis = decDate, paymentMethod = "UPI")
        )

        val decReport = FinanceCalculator.buildMonthlyReport(12, 2026, incomes, expenses, DefaultCategories.all)
        assertEquals(18_000_00L, decReport.totalIncomePaise)
        assertEquals(5_500_00L, decReport.totalExpensePaise)
        assertEquals(12_500_00L, decReport.netSavingsPaise)
        assertEquals(4, decReport.totalTransactions)
        assertTrue(decReport.hasPreviousMonthData)
        assertEquals(10_000_00L, decReport.previousMonthIncomePaise)
        assertEquals(2_000_00L, decReport.previousMonthExpensePaise)

        val yearlyReport = FinanceCalculator.buildYearlyReport(2026, incomes, expenses, DefaultCategories.all)
        assertEquals(28_000_00L, yearlyReport.totalIncomePaise)
        assertEquals(7_500_00L, yearlyReport.totalExpensePaise)
        assertEquals(20_500_00L, yearlyReport.netSavingsPaise)
        assertEquals(6, yearlyReport.totalTransactions)
        assertEquals(2, yearlyReport.activeMonthsBreakdown.size)
    }
}

package com.example.studentexpensemanagementsystem.domain

import com.example.studentexpensemanagementsystem.data.entity.BudgetEntity
import com.example.studentexpensemanagementsystem.data.entity.CategoryType

/**
 * Unified presentation model representing either an income or expense transaction.
 */
data class TransactionRecord(
    val id: Long,
    val title: String,
    val amountPaise: Long,
    val category: String,
    val dateMillis: Long,
    val type: CategoryType,
    val paymentMethod: String? = null,
    val note: String = "",
    val isSample: Boolean = false,
    val createdAt: Long = 0L
)

/**
 * Calculated progress and status for a single budget.
 */
data class BudgetProgress(
    val budget: BudgetEntity,
    val spentPaise: Long,
    val remainingPaise: Long,
    val percentageSpent: Int,
    val progressFraction: Float,
    val isExceeded: Boolean,
    val exceededByPaise: Long
)

/**
 * Aggregated spending for a single category.
 */
data class CategorySpend(
    val category: String,
    val amountPaise: Long,
    val percentage: Int,
    val colorHex: Long
)

/**
 * Monthly summary point used in analytics trend charts and yearly reports.
 */
data class MonthlyTrendPoint(
    val month: Int,
    val year: Int,
    val label: String,
    val incomePaise: Long,
    val expensePaise: Long,
    val savingsPaise: Long
)

/**
 * Aggregated monthly financial report.
 */
data class MonthlyReportSummary(
    val month: Int,
    val year: Int,
    val totalIncomePaise: Long,
    val totalExpensePaise: Long,
    val netSavingsPaise: Long,
    val incomeCount: Int,
    val expenseCount: Int,
    val totalTransactions: Int,
    val categoryBreakdown: List<CategorySpend>,
    val previousMonthIncomePaise: Long,
    val previousMonthExpensePaise: Long,
    val previousMonthSavingsPaise: Long,
    val hasPreviousMonthData: Boolean
)

/**
 * Aggregated yearly financial report.
 */
data class YearlyReportSummary(
    val year: Int,
    val totalIncomePaise: Long,
    val totalExpensePaise: Long,
    val netSavingsPaise: Long,
    val incomeCount: Int,
    val expenseCount: Int,
    val totalTransactions: Int,
    val categoryBreakdown: List<CategorySpend>,
    val activeMonthsBreakdown: List<MonthlyTrendPoint>
)

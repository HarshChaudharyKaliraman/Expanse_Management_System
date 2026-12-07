package com.example.studentexpensemanagementsystem.data.repository

import androidx.room.withTransaction
import com.example.studentexpensemanagementsystem.data.database.AppDatabase
import com.example.studentexpensemanagementsystem.data.database.DefaultCategories
import com.example.studentexpensemanagementsystem.data.entity.BudgetEntity
import com.example.studentexpensemanagementsystem.data.entity.CategoryEntity
import com.example.studentexpensemanagementsystem.data.entity.CategoryType
import com.example.studentexpensemanagementsystem.data.entity.ExpenseEntity
import com.example.studentexpensemanagementsystem.data.entity.IncomeEntity
import com.example.studentexpensemanagementsystem.data.entity.PaymentMethod
import com.example.studentexpensemanagementsystem.util.DateUtils
import kotlinx.coroutines.flow.Flow

/**
 * Outcome returned by category mutations so the UI can show meaningful validation or warnings.
 */
sealed interface CategoryActionResult {
    data object Success : CategoryActionResult
    data class Error(val message: String) : CategoryActionResult
    data class InUse(val usageCount: Int) : CategoryActionResult
}

/**
 * Single repository coordinating all Room database operations for incomes, expenses, categories, and budgets.
 */
class FinanceRepository(private val database: AppDatabase) {

    private val incomeDao = database.incomeDao()
    private val expenseDao = database.expenseDao()
    private val categoryDao = database.categoryDao()
    private val budgetDao = database.budgetDao()

    fun observeAllIncomes(): Flow<List<IncomeEntity>> = incomeDao.observeAll()
    fun observeTotalIncome(): Flow<Long> = incomeDao.observeTotal()

    fun observeAllExpenses(): Flow<List<ExpenseEntity>> = expenseDao.observeAll()
    fun observeTotalExpense(): Flow<Long> = expenseDao.observeTotal()

    fun observeAllCategories(): Flow<List<CategoryEntity>> = categoryDao.observeAll()
    fun observeCategoriesByType(type: CategoryType): Flow<List<CategoryEntity>> =
        categoryDao.observeByType(type)

    fun observeAllBudgets(): Flow<List<BudgetEntity>> = budgetDao.observeAll()
    fun observeBudgetsForMonth(month: Int, year: Int): Flow<List<BudgetEntity>> =
        budgetDao.observeByMonthYear(month, year)

    suspend fun insertIncome(income: IncomeEntity): Long = incomeDao.insert(income)

    suspend fun updateIncome(income: IncomeEntity) = incomeDao.update(income)

    suspend fun deleteIncome(income: IncomeEntity) = incomeDao.delete(income)

    suspend fun insertExpense(expense: ExpenseEntity): Long = expenseDao.insert(expense)

    suspend fun updateExpense(expense: ExpenseEntity) = expenseDao.update(expense)

    suspend fun deleteExpense(expense: ExpenseEntity) = expenseDao.delete(expense)

    suspend fun insertBudget(budget: BudgetEntity): Long = budgetDao.insert(budget)

    suspend fun updateBudget(budget: BudgetEntity) = budgetDao.update(budget)

    suspend fun deleteBudget(budget: BudgetEntity) = budgetDao.delete(budget)

    suspend fun addCategory(
        rawName: String,
        type: CategoryType,
        colorHex: Long
    ): CategoryActionResult {
        val name = rawName.trim()
        if (name.isEmpty()) {
            return CategoryActionResult.Error("Category name cannot be empty.")
        }
        val existing = categoryDao.getByNameAndType(name, type)
        if (existing != null) {
            return CategoryActionResult.Error("A ${type.label.lowercase()} category named \"$name\" already exists.")
        }
        val insertedId = categoryDao.insert(
            CategoryEntity(
                name = name,
                type = type,
                isDefault = false,
                colorHex = colorHex
            )
        )
        return if (insertedId > 0L) {
            CategoryActionResult.Success
        } else {
            CategoryActionResult.Error("Unable to save category. It may already exist.")
        }
    }

    suspend fun renameCategory(
        category: CategoryEntity,
        rawNewName: String
    ): CategoryActionResult {
        if (category.isDefault) {
            return CategoryActionResult.Error("Default categories cannot be renamed.")
        }
        val newName = rawNewName.trim()
        if (newName.isEmpty()) {
            return CategoryActionResult.Error("Category name cannot be empty.")
        }
        if (newName.equals(category.name, ignoreCase = false)) {
            return CategoryActionResult.Success
        }
        val duplicate = categoryDao.getByNameAndType(newName, category.type)
        if (duplicate != null && duplicate.id != category.id) {
            return CategoryActionResult.Error("Another category named \"$newName\" already exists.")
        }

        database.withTransaction {
            categoryDao.update(category.copy(name = newName))
            when (category.type) {
                CategoryType.INCOME -> incomeDao.updateCategoryName(category.name, newName)
                CategoryType.EXPENSE -> {
                    expenseDao.updateCategoryName(category.name, newName)
                    budgetDao.updateCategoryName(category.name, newName)
                }
            }
        }
        return CategoryActionResult.Success
    }

    suspend fun deleteCategory(category: CategoryEntity): CategoryActionResult {
        if (category.isDefault) {
            return CategoryActionResult.Error("Default categories cannot be deleted.")
        }
        val usageCount = when (category.type) {
            CategoryType.INCOME -> incomeDao.countByCategory(category.name)
            CategoryType.EXPENSE ->
                expenseDao.countByCategory(category.name) + budgetDao.countByCategory(category.name)
        }
        if (usageCount > 0) {
            return CategoryActionResult.InUse(usageCount)
        }
        categoryDao.delete(category)
        return CategoryActionResult.Success
    }

    suspend fun reassignAndDeleteCategory(
        category: CategoryEntity,
        fallbackCategoryName: String = "Other"
    ): CategoryActionResult {
        if (category.isDefault) {
            return CategoryActionResult.Error("Default categories cannot be deleted.")
        }
        database.withTransaction {
            when (category.type) {
                CategoryType.INCOME -> incomeDao.updateCategoryName(category.name, fallbackCategoryName)
                CategoryType.EXPENSE -> {
                    expenseDao.updateCategoryName(category.name, fallbackCategoryName)
                    budgetDao.updateCategoryName(category.name, fallbackCategoryName)
                }
            }
            categoryDao.delete(category)
        }
        return CategoryActionResult.Success
    }

    /**
     * Inserts non-duplicating sample student finance records flagged with isSample = true.
     * Returns true if inserted, false if sample records are already present.
     */
    suspend fun loadSampleData(): Boolean {
        val existingSamples = incomeDao.countSampleRecords() +
            expenseDao.countSampleRecords() +
            budgetDao.countSampleRecords()
        if (existingSamples > 0) return false

        val (currentMonth, currentYear) = DateUtils.currentMonthYear()
        val today = DateUtils.todayMillis()
        val yesterday = DateUtils.daysAgoMillis(1)
        val twoDaysAgo = DateUtils.daysAgoMillis(2)
        val threeDaysAgo = DateUtils.daysAgoMillis(3)

        database.withTransaction {
            if (categoryDao.countAll() == 0) {
                categoryDao.insertAll(DefaultCategories.all)
            }

            incomeDao.insertAll(
                listOf(
                    IncomeEntity(
                        title = "Monthly Allowance",
                        amountPaise = 12_000_00L, // ₹12,000.00
                        category = "Monthly Allowance",
                        dateMillis = threeDaysAgo,
                        note = "Monthly support from family",
                        isSample = true
                    ),
                    IncomeEntity(
                        title = "Merit Scholarship",
                        amountPaise = 6_000_00L, // ₹6,000.00
                        category = "Scholarship",
                        dateMillis = today,
                        note = "Semester academic grant",
                        isSample = true
                    )
                )
            )

            expenseDao.insertAll(
                listOf(
                    ExpenseEntity(
                        title = "Campus Mess & Meals",
                        amountPaise = 2_500_00L, // ₹2,500.00
                        category = "Food",
                        dateMillis = today,
                        paymentMethod = PaymentMethod.UPI.label,
                        note = "Weekly dining & snacks",
                        isSample = true
                    ),
                    ExpenseEntity(
                        title = "Metro & Bus Pass",
                        amountPaise = 1_000_00L, // ₹1,000.00
                        category = "Transport",
                        dateMillis = yesterday,
                        paymentMethod = PaymentMethod.DEBIT_CARD.label,
                        note = "Monthly student transit pass",
                        isSample = true
                    ),
                    ExpenseEntity(
                        title = "Textbooks & Lab Manual",
                        amountPaise = 2_000_00L, // ₹2,000.00
                        category = "Education",
                        dateMillis = twoDaysAgo,
                        paymentMethod = PaymentMethod.UPI.label,
                        note = "Semester coursework materials",
                        isSample = true
                    )
                )
            )

            budgetDao.insertAll(
                listOf(
                    BudgetEntity(
                        name = "Monthly Student Budget",
                        limitPaise = 10_000_00L, // ₹10,000.00
                        category = null,
                        month = currentMonth,
                        year = currentYear,
                        isSample = true
                    ),
                    BudgetEntity(
                        name = "Food & Dining Budget",
                        limitPaise = 3_500_00L, // ₹3,500.00
                        category = "Food",
                        month = currentMonth,
                        year = currentYear,
                        isSample = true
                    )
                )
            )
        }
        return true
    }

    suspend fun clearSampleData() {
        database.withTransaction {
            incomeDao.deleteSampleRecords()
            expenseDao.deleteSampleRecords()
            budgetDao.deleteSampleRecords()
        }
    }

    suspend fun clearAllRecords() {
        database.withTransaction {
            incomeDao.deleteAll()
            expenseDao.deleteAll()
            budgetDao.deleteAll()
            categoryDao.deleteCustomCategories()
            if (categoryDao.countAll() == 0) {
                categoryDao.insertAll(DefaultCategories.all)
            }
        }
    }
}

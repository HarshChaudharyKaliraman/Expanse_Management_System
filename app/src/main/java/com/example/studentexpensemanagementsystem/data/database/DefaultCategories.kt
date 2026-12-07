package com.example.studentexpensemanagementsystem.data.database

import com.example.studentexpensemanagementsystem.data.entity.CategoryEntity
import com.example.studentexpensemanagementsystem.data.entity.CategoryType

/**
 * Provides default income and expense categories seeded on first launch.
 */
object DefaultCategories {

    val expenseCategories: List<CategoryEntity> = listOf(
        CategoryEntity(name = "Food", type = CategoryType.EXPENSE, isDefault = true, colorHex = 0xFFE67E22),
        CategoryEntity(name = "Transport", type = CategoryType.EXPENSE, isDefault = true, colorHex = 0xFF2980B9),
        CategoryEntity(name = "Education", type = CategoryType.EXPENSE, isDefault = true, colorHex = 0xFF8E44AD),
        CategoryEntity(name = "Shopping", type = CategoryType.EXPENSE, isDefault = true, colorHex = 0xFFE91E63),
        CategoryEntity(name = "Bills", type = CategoryType.EXPENSE, isDefault = true, colorHex = 0xFF16A085),
        CategoryEntity(name = "Entertainment", type = CategoryType.EXPENSE, isDefault = true, colorHex = 0xFFF39C12),
        CategoryEntity(name = "Health", type = CategoryType.EXPENSE, isDefault = true, colorHex = 0xFFE74C3C),
        CategoryEntity(name = "Accommodation", type = CategoryType.EXPENSE, isDefault = true, colorHex = 0xFF3F51B5),
        CategoryEntity(name = "Other", type = CategoryType.EXPENSE, isDefault = true, colorHex = 0xFF607D8B)
    )

    val incomeCategories: List<CategoryEntity> = listOf(
        CategoryEntity(name = "Monthly Allowance", type = CategoryType.INCOME, isDefault = true, colorHex = 0xFF16834A),
        CategoryEntity(name = "Scholarship", type = CategoryType.INCOME, isDefault = true, colorHex = 0xFF0D9488),
        CategoryEntity(name = "Part-time Job", type = CategoryType.INCOME, isDefault = true, colorHex = 0xFF2563EB),
        CategoryEntity(name = "Salary", type = CategoryType.INCOME, isDefault = true, colorHex = 0xFF0284C7),
        CategoryEntity(name = "Freelancing", type = CategoryType.INCOME, isDefault = true, colorHex = 0xFF7C3AED),
        CategoryEntity(name = "Internship", type = CategoryType.INCOME, isDefault = true, colorHex = 0xFF4F46E5),
        CategoryEntity(name = "Gift", type = CategoryType.INCOME, isDefault = true, colorHex = 0xFFD97706),
        CategoryEntity(name = "Other", type = CategoryType.INCOME, isDefault = true, colorHex = 0xFF64748B)
    )

    val all: List<CategoryEntity> = expenseCategories + incomeCategories
}

package com.example.studentexpensemanagementsystem.data.entity

/**
 * Distinguishes whether a category belongs to income or expense records.
 */
enum class CategoryType(val label: String) {
    INCOME("Income"),
    EXPENSE("Expense")
}

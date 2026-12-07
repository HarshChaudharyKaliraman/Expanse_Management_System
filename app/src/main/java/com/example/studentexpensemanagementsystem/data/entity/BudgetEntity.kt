package com.example.studentexpensemanagementsystem.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Represents a monthly overall or category-specific spending budget.
 * When [category] is null, the budget applies to overall monthly expenses.
 */
@Entity(
    tableName = "budgets",
    indices = [Index(value = ["month", "year"])]
)
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val limitPaise: Long,
    val category: String? = null,
    val month: Int,
    val year: Int,
    val isSample: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

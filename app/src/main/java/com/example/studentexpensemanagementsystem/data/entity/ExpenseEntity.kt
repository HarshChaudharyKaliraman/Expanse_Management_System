package com.example.studentexpensemanagementsystem.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Represents a persisted expense transaction. Monetary amounts are stored in integer paise.
 */
@Entity(
    tableName = "expenses",
    indices = [Index(value = ["dateMillis"]), Index(value = ["category"])]
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val amountPaise: Long,
    val category: String,
    val dateMillis: Long,
    val paymentMethod: String,
    val note: String = "",
    val isSample: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

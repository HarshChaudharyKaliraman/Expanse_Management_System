package com.example.studentexpensemanagementsystem.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Represents an income or expense category stored in Room.
 */
@Entity(
    tableName = "categories",
    indices = [Index(value = ["name", "type"], unique = true)]
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val type: CategoryType,
    val isDefault: Boolean = false,
    val colorHex: Long = 0xFF3F51B5,
    val createdAt: Long = System.currentTimeMillis()
)

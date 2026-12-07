package com.example.studentexpensemanagementsystem.data.database

import androidx.room.TypeConverter
import com.example.studentexpensemanagementsystem.data.entity.CategoryType

/**
 * Room type converters for custom enum types.
 */
class Converters {
    @TypeConverter
    fun fromCategoryType(value: CategoryType): String = value.name

    @TypeConverter
    fun toCategoryType(value: String): CategoryType =
        CategoryType.entries.firstOrNull { it.name == value } ?: CategoryType.EXPENSE
}

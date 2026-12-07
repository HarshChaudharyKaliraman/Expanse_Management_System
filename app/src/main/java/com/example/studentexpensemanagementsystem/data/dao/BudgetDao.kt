package com.example.studentexpensemanagementsystem.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.studentexpensemanagementsystem.data.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for monthly and category-wise budgets.
 */
@Dao
interface BudgetDao {

    @Query("SELECT * FROM budgets ORDER BY year DESC, month DESC, createdAt DESC")
    fun observeAll(): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets WHERE month = :month AND year = :year ORDER BY category IS NOT NULL, name ASC")
    fun observeByMonthYear(month: Int, year: Int): Flow<List<BudgetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(budget: BudgetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(budgets: List<BudgetEntity>)

    @Update
    suspend fun update(budget: BudgetEntity)

    @Delete
    suspend fun delete(budget: BudgetEntity)

    @Query("SELECT COUNT(*) FROM budgets WHERE category = :categoryName")
    suspend fun countByCategory(categoryName: String): Int

    @Query("UPDATE budgets SET category = :newName WHERE category = :oldName")
    suspend fun updateCategoryName(oldName: String, newName: String)

    @Query("SELECT COUNT(*) FROM budgets WHERE isSample = 1")
    suspend fun countSampleRecords(): Int

    @Query("DELETE FROM budgets WHERE isSample = 1")
    suspend fun deleteSampleRecords()

    @Query("DELETE FROM budgets")
    suspend fun deleteAll()
}

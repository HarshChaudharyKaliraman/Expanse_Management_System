package com.example.studentexpensemanagementsystem.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.studentexpensemanagementsystem.data.entity.ExpenseEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for expense transactions.
 */
@Dao
interface ExpenseDao {

    @Query("SELECT * FROM expenses ORDER BY dateMillis DESC, createdAt DESC")
    fun observeAll(): Flow<List<ExpenseEntity>>

    @Query("SELECT COALESCE(SUM(amountPaise), 0) FROM expenses")
    fun observeTotal(): Flow<Long>

    @Query(
        "SELECT COALESCE(SUM(amountPaise), 0) FROM expenses " +
            "WHERE dateMillis >= :startMillis AND dateMillis <= :endMillis"
    )
    fun observeTotalForRange(startMillis: Long, endMillis: Long): Flow<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: ExpenseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(expenses: List<ExpenseEntity>)

    @Update
    suspend fun update(expense: ExpenseEntity)

    @Delete
    suspend fun delete(expense: ExpenseEntity)

    @Query("SELECT COUNT(*) FROM expenses WHERE category = :categoryName")
    suspend fun countByCategory(categoryName: String): Int

    @Query("UPDATE expenses SET category = :newName WHERE category = :oldName")
    suspend fun updateCategoryName(oldName: String, newName: String)

    @Query("SELECT COUNT(*) FROM expenses WHERE isSample = 1")
    suspend fun countSampleRecords(): Int

    @Query("DELETE FROM expenses WHERE isSample = 1")
    suspend fun deleteSampleRecords()

    @Query("DELETE FROM expenses")
    suspend fun deleteAll()
}

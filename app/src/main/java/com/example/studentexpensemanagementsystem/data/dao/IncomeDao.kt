package com.example.studentexpensemanagementsystem.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.studentexpensemanagementsystem.data.entity.IncomeEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for income transactions.
 */
@Dao
interface IncomeDao {

    @Query("SELECT * FROM incomes ORDER BY dateMillis DESC, createdAt DESC")
    fun observeAll(): Flow<List<IncomeEntity>>

    @Query("SELECT COALESCE(SUM(amountPaise), 0) FROM incomes")
    fun observeTotal(): Flow<Long>

    @Query(
        "SELECT COALESCE(SUM(amountPaise), 0) FROM incomes " +
            "WHERE dateMillis >= :startMillis AND dateMillis <= :endMillis"
    )
    fun observeTotalForRange(startMillis: Long, endMillis: Long): Flow<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(income: IncomeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(incomes: List<IncomeEntity>)

    @Update
    suspend fun update(income: IncomeEntity)

    @Delete
    suspend fun delete(income: IncomeEntity)

    @Query("SELECT COUNT(*) FROM incomes WHERE category = :categoryName")
    suspend fun countByCategory(categoryName: String): Int

    @Query("UPDATE incomes SET category = :newName WHERE category = :oldName")
    suspend fun updateCategoryName(oldName: String, newName: String)

    @Query("SELECT COUNT(*) FROM incomes WHERE isSample = 1")
    suspend fun countSampleRecords(): Int

    @Query("DELETE FROM incomes WHERE isSample = 1")
    suspend fun deleteSampleRecords()

    @Query("DELETE FROM incomes")
    suspend fun deleteAll()
}

package com.example.studentexpensemanagementsystem.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.studentexpensemanagementsystem.data.dao.BudgetDao
import com.example.studentexpensemanagementsystem.data.dao.CategoryDao
import com.example.studentexpensemanagementsystem.data.dao.ExpenseDao
import com.example.studentexpensemanagementsystem.data.dao.IncomeDao
import com.example.studentexpensemanagementsystem.data.entity.BudgetEntity
import com.example.studentexpensemanagementsystem.data.entity.CategoryEntity
import com.example.studentexpensemanagementsystem.data.entity.ExpenseEntity
import com.example.studentexpensemanagementsystem.data.entity.IncomeEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Main Room database for offline student personal finance persistence.
 */
@Database(
    entities = [
        IncomeEntity::class,
        ExpenseEntity::class,
        CategoryEntity::class,
        BudgetEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun incomeDao(): IncomeDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun categoryDao(): CategoryDao
    abstract fun budgetDao(): BudgetDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val databaseScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(appContext: Context): AppDatabase {
            return Room.databaseBuilder(
                appContext,
                AppDatabase::class.java,
                "student_expense_management.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        databaseScope.launch {
                            INSTANCE?.categoryDao()?.insertAll(DefaultCategories.all)
                        }
                    }

                    override fun onOpen(db: SupportSQLiteDatabase) {
                        super.onOpen(db)
                        databaseScope.launch {
                            val dao = INSTANCE?.categoryDao() ?: return@launch
                            if (dao.countAll() == 0) {
                                dao.insertAll(DefaultCategories.all)
                            }
                        }
                    }
                })
                .build()
        }
    }
}

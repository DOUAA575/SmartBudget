package com.example.smartbudget.data.local.dao

import androidx.room.*
import com.example.smartbudget.data.local.entity.ExpenseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    @Query("SELECT * FROM expenses")
    fun getAllExpenses(): Flow<List<ExpenseEntity>>

    // ✅ Version suspend (non-Flow) — utilisée par le seeder et les logs debug
    @Query("SELECT COUNT(*) FROM expenses")
    suspend fun getExpensesCount(): Int

    @Query("SELECT * FROM expenses WHERE id = :id")
    suspend fun getById(id: Long): ExpenseEntity?

    @Insert
    suspend fun insert(expense: ExpenseEntity)

    @Update
    suspend fun update(expense: ExpenseEntity)

    @Delete
    suspend fun delete(expense: ExpenseEntity)

    @Query("""
        SELECT * FROM expenses
        WHERE strftime('%m', datetime(date/1000, 'unixepoch')) = :month
        AND strftime('%Y', datetime(date/1000, 'unixepoch')) = :year
    """)
    fun getExpensesByMonth(month: String, year: String): Flow<List<ExpenseEntity>>

    @Query("""
        SELECT SUM(amount) FROM expenses
        WHERE strftime('%m', datetime(date/1000, 'unixepoch')) = :month
        AND strftime('%Y', datetime(date/1000, 'unixepoch')) = :year
    """)
    fun getTotalForMonth(month: String, year: String): Flow<Double?>

    @Query("""
        SELECT category_id AS categoryId, SUM(amount) as total
        FROM expenses
        WHERE strftime('%m', datetime(date/1000, 'unixepoch')) = :month 
        AND strftime('%Y', datetime(date/1000, 'unixepoch')) = :year
        GROUP BY category_id
    """)
    fun getCategoryTotals(month: String, year: String): Flow<List<CategoryTotal>>
}
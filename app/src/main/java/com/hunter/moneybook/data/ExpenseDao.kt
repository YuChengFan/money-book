package com.hunter.moneybook.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    // 首頁用：資料庫層級限制 10 筆，避免全表載入
    @Query("SELECT * FROM expenses ORDER BY date DESC LIMIT 10")
    fun getRecentExpenses(): Flow<List<Expense>>

    // 使用 >= start AND < end（exclusive end）避免月底 23:59:59 遺漏 999ms
    @Query("SELECT * FROM expenses WHERE date >= :startMs AND date < :endMs ORDER BY date DESC")
    fun getExpensesByDateRange(startMs: Long, endMs: Long): Flow<List<Expense>>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM expenses WHERE date >= :startMs AND date < :endMs")
    fun getTotalByDateRange(startMs: Long, endMs: Long): Flow<Double>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: Expense)

    @Delete
    suspend fun delete(expense: Expense)
}

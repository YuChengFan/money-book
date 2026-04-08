package com.hunter.moneybook.repository

import com.hunter.moneybook.data.Expense
import com.hunter.moneybook.data.ExpenseDao
import kotlinx.coroutines.flow.Flow

class ExpenseRepository(private val expenseDao: ExpenseDao) {

    fun getRecentExpenses(): Flow<List<Expense>> = expenseDao.getRecentExpenses()

    fun getExpensesByDateRange(startMs: Long, endMs: Long): Flow<List<Expense>> =
        expenseDao.getExpensesByDateRange(startMs, endMs)

    fun getTotalByDateRange(startMs: Long, endMs: Long): Flow<Double> =
        expenseDao.getTotalByDateRange(startMs, endMs)

    suspend fun insert(expense: Expense) = expenseDao.insert(expense)

    suspend fun delete(expense: Expense) = expenseDao.delete(expense)
}

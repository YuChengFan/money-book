package com.hunter.moneybook.fake

import com.hunter.moneybook.data.Expense
import com.hunter.moneybook.data.ExpenseDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeExpenseDao : ExpenseDao {

    private var nextId = 1L
    private val _expenses = MutableStateFlow<List<Expense>>(emptyList())

    override fun getRecentExpenses(): Flow<List<Expense>> =
        _expenses.map { it.sortedByDescending { e -> e.date }.take(10) }

    // 與正式 DAO 一致：>= startMs AND < endMs（exclusive end）
    override fun getExpensesByDateRange(startMs: Long, endMs: Long): Flow<List<Expense>> =
        _expenses.map { list ->
            list.filter { it.date >= startMs && it.date < endMs }
                .sortedByDescending { it.date }
        }

    override fun getTotalByDateRange(startMs: Long, endMs: Long): Flow<Double> =
        _expenses.map { list ->
            list.filter { it.date >= startMs && it.date < endMs }.sumOf { it.amount }
        }

    override suspend fun insert(expense: Expense) {
        val withId = if (expense.id == 0L) expense.copy(id = nextId++) else expense
        _expenses.value = _expenses.value.filterNot { it.id == withId.id } + withId
    }

    override suspend fun delete(expense: Expense) {
        _expenses.value = _expenses.value.filterNot { it.id == expense.id }
    }
}

package com.hunter.moneybook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hunter.moneybook.data.Expense
import com.hunter.moneybook.data.ExpenseCategory
import com.hunter.moneybook.repository.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

class ExpenseViewModel(private val repository: ExpenseRepository) : ViewModel() {

    // Home screen: always current month, computed once at init
    private val homeMonthStart: Long
    private val homeMonthEnd: Long   // exclusive: 下個月第一天 00:00:00

    init {
        val zoneId = ZoneId.systemDefault()
        val firstOfMonth = LocalDate.now().withDayOfMonth(1)
        homeMonthStart = firstOfMonth.atStartOfDay(zoneId).toInstant().toEpochMilli()
        homeMonthEnd = firstOfMonth.plusMonths(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
    }

    val thisMonthTotal: StateFlow<Double> = repository
        .getTotalByDateRange(homeMonthStart, homeMonthEnd)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // 由 DB 層級限制 10 筆，不在記憶體中過濾
    val recentExpenses = repository.getRecentExpenses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // History screen: navigable by month
    private val _historyMonth = MutableStateFlow(LocalDate.now().withDayOfMonth(1))
    val historyMonth: StateFlow<LocalDate> = _historyMonth.asStateFlow()

    val historyExpenses: StateFlow<List<Expense>> = _historyMonth
        .flatMapLatest { month ->
            val zoneId = ZoneId.systemDefault()
            val start = month.atStartOfDay(zoneId).toInstant().toEpochMilli()
            val end = month.plusMonths(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
            repository.getExpensesByDateRange(start, end)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val historyTotal: StateFlow<Double> = _historyMonth
        .flatMapLatest { month ->
            val zoneId = ZoneId.systemDefault()
            val start = month.atStartOfDay(zoneId).toInstant().toEpochMilli()
            val end = month.plusMonths(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
            repository.getTotalByDateRange(start, end)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    /**
     * 驗證並儲存支出。
     * @return true 表示儲存成功，false 表示金額無效
     */
    fun saveExpense(amountStr: String, category: ExpenseCategory, note: String): Boolean {
        val amount = amountStr.toDoubleOrNull()
        if (amount == null || amount <= 0) return false
        viewModelScope.launch {
            repository.insert(
                Expense(
                    amount = amount,
                    category = category.name,
                    note = note.trim(),
                    // date 在此處賦值，確保時間為「存入 DB」的當下
                    date = System.currentTimeMillis()
                )
            )
        }
        return true
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch { repository.delete(expense) }
    }

    fun goToPreviousMonth() {
        _historyMonth.value = _historyMonth.value.minusMonths(1)
    }

    fun goToNextMonth() {
        _historyMonth.value = _historyMonth.value.plusMonths(1)
    }

    fun resetHistoryMonth() {
        _historyMonth.value = LocalDate.now().withDayOfMonth(1)
    }
}

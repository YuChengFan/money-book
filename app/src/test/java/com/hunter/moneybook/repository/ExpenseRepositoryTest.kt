package com.hunter.moneybook.repository

import com.hunter.moneybook.data.Expense
import com.hunter.moneybook.fake.FakeExpenseDao
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseRepositoryTest {

    private lateinit var fakeDao: FakeExpenseDao
    private lateinit var repository: ExpenseRepository

    @Before
    fun setup() {
        fakeDao = FakeExpenseDao()
        repository = ExpenseRepository(fakeDao)
    }

    @Test
    fun `insert - 新增後可在 getRecentExpenses 取得`() = runTest {
        val expense = Expense(amount = 100.0, category = "FOOD", date = System.currentTimeMillis())
        repository.insert(expense)

        val all = repository.getRecentExpenses().first()
        assertEquals(1, all.size)
        assertEquals(100.0, all.first().amount, 0.0)
    }

    @Test
    fun `insert 多筆 - getRecentExpenses 最多回傳 10 筆`() = runTest {
        val now = System.currentTimeMillis()
        repeat(15) { i ->
            repository.insert(Expense(amount = (i + 1).toDouble(), category = "FOOD", date = now + i))
        }

        val all = repository.getRecentExpenses().first()
        assertEquals(10, all.size)
    }

    @Test
    fun `delete - 刪除後從清單移除`() = runTest {
        val expense = Expense(id = 1L, amount = 100.0, category = "FOOD", date = System.currentTimeMillis())
        repository.insert(expense)
        repository.delete(expense)

        val all = repository.getRecentExpenses().first()
        assertTrue(all.isEmpty())
    }

    @Test
    fun `delete - 只刪除指定的一筆，其他保留`() = runTest {
        val expense1 = Expense(id = 1L, amount = 100.0, category = "FOOD", date = System.currentTimeMillis())
        val expense2 = Expense(id = 2L, amount = 200.0, category = "TRANSPORT", date = System.currentTimeMillis())
        repository.insert(expense1)
        repository.insert(expense2)

        repository.delete(expense1)

        val all = repository.getRecentExpenses().first()
        assertEquals(1, all.size)
        assertEquals(200.0, all.first().amount, 0.0)
    }

    @Test
    fun `getExpensesByDateRange - 只回傳範圍內的支出`() = runTest {
        val now = System.currentTimeMillis()
        val oneDayMs = 24 * 60 * 60 * 1000L

        repository.insert(Expense(amount = 100.0, category = "FOOD", date = now))
        repository.insert(Expense(amount = 999.0, category = "FOOD", date = now - 40 * oneDayMs))

        val result = repository.getExpensesByDateRange(now - oneDayMs, now + oneDayMs).first()
        assertEquals(1, result.size)
        assertEquals(100.0, result.first().amount, 0.0)
    }

    @Test
    fun `getExpensesByDateRange - 範圍內無資料時回傳空清單`() = runTest {
        val now = System.currentTimeMillis()
        val oneDayMs = 24 * 60 * 60 * 1000L

        repository.insert(Expense(amount = 100.0, category = "FOOD", date = now - 40 * oneDayMs))

        val result = repository.getExpensesByDateRange(now - oneDayMs, now + oneDayMs).first()
        assertTrue(result.isEmpty())
    }

    @Test
    fun `getTotalByDateRange - 正確加總範圍內金額`() = runTest {
        val now = System.currentTimeMillis()
        val oneDayMs = 24 * 60 * 60 * 1000L

        repository.insert(Expense(amount = 100.0, category = "FOOD", date = now))
        repository.insert(Expense(amount = 250.0, category = "SHOPPING", date = now))
        repository.insert(Expense(amount = 999.0, category = "FOOD", date = now - 40 * oneDayMs)) // 範圍外

        val total = repository.getTotalByDateRange(now - oneDayMs, now + oneDayMs).first()
        assertEquals(350.0, total, 0.0)
    }

    @Test
    fun `getTotalByDateRange - 無資料時回傳 0`() = runTest {
        val now = System.currentTimeMillis()
        val total = repository.getTotalByDateRange(now - 1000, now + 1000).first()
        assertEquals(0.0, total, 0.0)
    }
}

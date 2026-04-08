package com.hunter.moneybook.viewmodel

import com.hunter.moneybook.MainDispatcherRule
import com.hunter.moneybook.data.Expense
import com.hunter.moneybook.data.ExpenseCategory
import com.hunter.moneybook.fake.FakeExpenseDao
import com.hunter.moneybook.repository.ExpenseRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeDao: FakeExpenseDao
    private lateinit var viewModel: ExpenseViewModel

    @Before
    fun setup() {
        fakeDao = FakeExpenseDao()
        viewModel = ExpenseViewModel(ExpenseRepository(fakeDao))
    }

    private fun thisMonthStartMs(): Long =
        LocalDate.now().withDayOfMonth(1)
            .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    private fun lastMonthStartMs(): Long =
        LocalDate.now().minusMonths(1).withDayOfMonth(1)
            .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    // --- saveExpense ---

    @Test
    fun `saveExpense - 有效金額回傳 true 並新增支出`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.recentExpenses.collect {}
        }

        val result = viewModel.saveExpense("120.5", ExpenseCategory.FOOD, "午餐")
        advanceUntilIdle()

        assertTrue(result)
        assertEquals(1, viewModel.recentExpenses.value.size)
        assertEquals(120.5, viewModel.recentExpenses.value.first().amount, 0.0)
    }

    @Test
    fun `saveExpense - 空字串回傳 false 且不新增支出`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.recentExpenses.collect {}
        }

        val result = viewModel.saveExpense("", ExpenseCategory.FOOD, "")
        advanceUntilIdle()

        assertFalse(result)
        assertTrue(viewModel.recentExpenses.value.isEmpty())
    }

    @Test
    fun `saveExpense - 零金額回傳 false`() {
        assertFalse(viewModel.saveExpense("0", ExpenseCategory.FOOD, ""))
    }

    @Test
    fun `saveExpense - 負數金額回傳 false`() {
        assertFalse(viewModel.saveExpense("-50", ExpenseCategory.FOOD, ""))
    }

    @Test
    fun `saveExpense - 非數字字串回傳 false`() {
        assertFalse(viewModel.saveExpense("abc", ExpenseCategory.FOOD, ""))
    }

    // --- deleteExpense ---

    @Test
    fun `deleteExpense - 刪除後從 recentExpenses 移除`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.recentExpenses.collect {}
        }

        val expense = Expense(id = 1L, amount = 200.0, category = "TRANSPORT", date = thisMonthStartMs())
        fakeDao.insert(expense)
        advanceUntilIdle()

        viewModel.deleteExpense(viewModel.recentExpenses.value.first())
        advanceUntilIdle()

        assertTrue(viewModel.recentExpenses.value.isEmpty())
    }

    // --- thisMonthTotal ---

    @Test
    fun `thisMonthTotal - 正確加總當月支出`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.thisMonthTotal.collect {}
        }

        val now = thisMonthStartMs()
        fakeDao.insert(Expense(amount = 100.0, category = "FOOD", date = now))
        fakeDao.insert(Expense(amount = 250.0, category = "SHOPPING", date = now))
        advanceUntilIdle()

        assertEquals(350.0, viewModel.thisMonthTotal.value, 0.0)
    }

    @Test
    fun `thisMonthTotal - 不計入上個月的支出`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.thisMonthTotal.collect {}
        }

        fakeDao.insert(Expense(amount = 100.0, category = "FOOD", date = thisMonthStartMs()))
        fakeDao.insert(Expense(amount = 999.0, category = "FOOD", date = lastMonthStartMs()))
        advanceUntilIdle()

        assertEquals(100.0, viewModel.thisMonthTotal.value, 0.0)
    }

    // --- recentExpenses ---

    @Test
    fun `recentExpenses - 最多只顯示 10 筆`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.recentExpenses.collect {}
        }

        val base = thisMonthStartMs()
        repeat(15) { i ->
            fakeDao.insert(Expense(amount = (i + 1).toDouble(), category = "OTHERS", date = base + i))
        }
        advanceUntilIdle()

        assertTrue(viewModel.recentExpenses.value.size <= 10)
    }

    // --- historyMonth navigation ---

    @Test
    fun `goToPreviousMonth - historyMonth 往前一個月`() {
        val before = viewModel.historyMonth.value
        viewModel.goToPreviousMonth()
        assertEquals(before.minusMonths(1), viewModel.historyMonth.value)
    }

    @Test
    fun `goToNextMonth - historyMonth 往後一個月`() {
        viewModel.goToPreviousMonth()
        val before = viewModel.historyMonth.value
        viewModel.goToNextMonth()
        assertEquals(before.plusMonths(1), viewModel.historyMonth.value)
    }

    @Test
    fun `resetHistoryMonth - 重設回當月`() {
        viewModel.goToPreviousMonth()
        viewModel.goToPreviousMonth()
        viewModel.resetHistoryMonth()
        assertEquals(LocalDate.now().withDayOfMonth(1), viewModel.historyMonth.value)
    }

    // --- historyExpenses / historyTotal ---

    @Test
    fun `historyExpenses - 只顯示選定月份的支出`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.historyExpenses.collect {}
        }

        fakeDao.insert(Expense(amount = 100.0, category = "FOOD", date = thisMonthStartMs()))
        fakeDao.insert(Expense(amount = 200.0, category = "SHOPPING", date = lastMonthStartMs()))
        advanceUntilIdle()

        assertEquals(1, viewModel.historyExpenses.value.size)
        assertEquals(100.0, viewModel.historyExpenses.value.first().amount, 0.0)

        viewModel.goToPreviousMonth()
        advanceUntilIdle()

        assertEquals(1, viewModel.historyExpenses.value.size)
        assertEquals(200.0, viewModel.historyExpenses.value.first().amount, 0.0)
    }

    @Test
    fun `historyTotal - 正確加總選定月份的支出`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.historyTotal.collect {}
        }

        val now = thisMonthStartMs()
        fakeDao.insert(Expense(amount = 300.0, category = "FOOD", date = now))
        fakeDao.insert(Expense(amount = 150.0, category = "TRANSPORT", date = now))
        advanceUntilIdle()

        assertEquals(450.0, viewModel.historyTotal.value, 0.0)
    }
}

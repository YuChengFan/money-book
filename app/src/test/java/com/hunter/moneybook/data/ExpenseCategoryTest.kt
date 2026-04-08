package com.hunter.moneybook.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ExpenseCategoryTest {

    @Test
    fun `共有 6 個類別`() {
        assertEquals(6, ExpenseCategory.entries.size)
    }

    @Test
    fun `每個類別都有 emoji`() {
        ExpenseCategory.entries.forEach { category ->
            assert(category.emoji.isNotEmpty()) { "${category.name} 的 emoji 不能為空" }
        }
    }

    @Test
    fun `每個類別都有 nameResId`() {
        ExpenseCategory.entries.forEach { category ->
            assert(category.nameResId != 0) { "${category.name} 的 nameResId 不能為 0" }
        }
    }

    @Test
    fun `用名稱查找類別 - FOOD 可以找到`() {
        val found = ExpenseCategory.entries.find { it.name == "FOOD" }
        assertNotNull(found)
        assertEquals(ExpenseCategory.FOOD, found)
    }

    @Test
    fun `用名稱查找類別 - 不存在的名稱回傳 null`() {
        val notFound = ExpenseCategory.entries.find { it.name == "UNKNOWN" }
        assertNull(notFound)
    }

    @Test
    fun `所有預期類別都存在`() {
        val expectedNames = setOf("FOOD", "TRANSPORT", "ENTERTAINMENT", "SHOPPING", "MEDICAL", "OTHERS")
        val actualNames = ExpenseCategory.entries.map { it.name }.toSet()
        assertEquals(expectedNames, actualNames)
    }
}

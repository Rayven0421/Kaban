package com.aetherbyte.kaban.domain.money

import com.aetherbyte.kaban.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyFormatterTest {

    @Test
    fun format_php_returnsCorrectString() {
        val formatted = MoneyFormatter.format(123456L, SupportedCurrencies.PHP)
        assertEquals("₱1,234.56", formatted)
    }

    @Test
    fun formatSigned_income_returnsPlus() {
        val formatted = MoneyFormatter.formatSigned(100000L, TransactionType.INCOME, SupportedCurrencies.PHP)
        assertEquals("+₱1,000.00", formatted)
    }

    @Test
    fun formatSigned_expense_returnsMinus() {
        val formatted = MoneyFormatter.formatSigned(25050L, TransactionType.EXPENSE, SupportedCurrencies.PHP)
        assertEquals("−₱250.50", formatted)
    }

    @Test
    fun formatCompact_thousands_returnsK() {
        val formatted = MoneyFormatter.formatCompact(1500000L, SupportedCurrencies.PHP)
        assertEquals("₱15K", formatted)
    }

    @Test
    fun toInputText_returnsDecimal() {
        val text = MoneyFormatter.toInputText(123456L, SupportedCurrencies.PHP)
        assertEquals("1234.56", text)
    }
}

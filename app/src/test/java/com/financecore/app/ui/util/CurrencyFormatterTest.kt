package com.financecore.app.ui.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

class CurrencyFormatterTest {

    @Test
    fun format_formatsPositiveAmountsWithThousandSeparatorsAndTwoDecimals() {
        assertEquals("₱0.00", CurrencyFormatter.format(0.0))
        assertEquals("₱5.50", CurrencyFormatter.format(5.5))
        assertEquals("₱1,234.50", CurrencyFormatter.format(1234.5))
        assertEquals("₱1,234,567.89", CurrencyFormatter.format(1234567.89))
        assertEquals("₱99.99", CurrencyFormatter.format(99.994))
        assertEquals("₱100.00", CurrencyFormatter.format(99.995))
    }

    @Test
    fun format_formatsNegativeAmountsAndNormalizesNegativeZero() {
        assertEquals("-₱1,234.50", CurrencyFormatter.format(-1234.5))
        assertEquals("₱0.00", CurrencyFormatter.format(-0.004))
        assertEquals("₱0.00", CurrencyFormatter.format(-0.0))
    }

    @Test
    fun format_supportsBigDecimal() {
        assertEquals("₱25,000.75", CurrencyFormatter.format(BigDecimal("25000.75")))
        assertEquals("-₱500.00", CurrencyFormatter.format(BigDecimal("-500")))
    }

    @Test
    fun formatSigned_addsExplicitIncomeOrExpenseSign() {
        assertEquals("+₱1,500.00", CurrencyFormatter.formatSigned(1500.0, isPositive = true))
        assertEquals("-₱250.25", CurrencyFormatter.formatSigned(250.25, isPositive = false))
        assertEquals("₱0.00", CurrencyFormatter.formatSigned(0.0, isPositive = true))
    }

    @Test
    fun formatEditable_returnsPlainDecimalStringWithoutCommasOrSymbol() {
        assertEquals("1234.50", CurrencyFormatter.formatEditable(1234.5))
        assertEquals("0.00", CurrencyFormatter.formatEditable(0.0))
    }

    @Test
    fun parseInput_parsesRawAndFormattedCurrencyInputs() {
        assertEquals(1234.5, CurrencyFormatter.parseInput("1234.5")!!, 0.0001)
        assertEquals(1234.5, CurrencyFormatter.parseInput("1,234.50")!!, 0.0001)
        assertEquals(1234.5, CurrencyFormatter.parseInput("₱1,234.50")!!, 0.0001)
        assertEquals(1234.5, CurrencyFormatter.parseInput("PHP 1,234.50")!!, 0.0001)
        assertNull(CurrencyFormatter.parseInput(""))
        assertNull(CurrencyFormatter.parseInput("abc"))
    }
}

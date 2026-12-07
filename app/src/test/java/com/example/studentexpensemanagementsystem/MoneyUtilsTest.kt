package com.example.studentexpensemanagementsystem

import com.example.studentexpensemanagementsystem.util.MoneyUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyUtilsTest {

    @Test
    fun parseRupeesToPaise_validInputs_returnsExactPaise() {
        assertEquals(10050L, MoneyUtils.parseRupeesToPaise("100.50"))
        assertEquals(10050L, MoneyUtils.parseRupeesToPaise("100.5"))
        assertEquals(500000L, MoneyUtils.parseRupeesToPaise("5,000"))
        assertEquals(1L, MoneyUtils.parseRupeesToPaise("0.01"))
        assertEquals(99999999900L, MoneyUtils.parseRupeesToPaise("999999999"))
    }

    @Test
    fun parseRupeesToPaise_invalidInputs_returnsNull() {
        assertNull(MoneyUtils.parseRupeesToPaise(""))
        assertNull(MoneyUtils.parseRupeesToPaise("0"))
        assertNull(MoneyUtils.parseRupeesToPaise("0.00"))
        assertNull(MoneyUtils.parseRupeesToPaise("-100"))
        assertNull(MoneyUtils.parseRupeesToPaise("10.123"))
        assertNull(MoneyUtils.parseRupeesToPaise("abc"))
    }

    @Test
    fun formatPaise_indianNumberingAndSign_formatsCorrectly() {
        assertEquals("₹12,500.00", MoneyUtils.formatPaise(12_500_00L))
        assertEquals("₹1,23,456.78", MoneyUtils.formatPaise(123_456_78L))
        assertEquals("-₹500.25", MoneyUtils.formatPaise(-500_25L))
        assertEquals("+₹5,000.00", MoneyUtils.formatPaise(5_000_00L, showPositiveSign = true))
        assertEquals("₹0.00", MoneyUtils.formatPaise(0L))
    }

    @Test
    fun calculatePercentageAndAverage_usesSafeIntegerMath() {
        assertEquals(55, MoneyUtils.calculatePercentageInt(5_500_00L, 10_000_00L))
        assertEquals(125, MoneyUtils.calculatePercentageInt(12_500_00L, 10_000_00L))
        assertEquals(0, MoneyUtils.calculatePercentageInt(500_00L, 0L))
        assertEquals(200_00L, MoneyUtils.calculateAveragePaise(600_00L, 3))
        assertEquals(0L, MoneyUtils.calculateAveragePaise(0L, 0))
    }
}

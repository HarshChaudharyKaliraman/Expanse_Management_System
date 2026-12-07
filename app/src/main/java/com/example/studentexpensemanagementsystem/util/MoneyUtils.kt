package com.example.studentexpensemanagementsystem.util

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs

/**
 * Utility helpers for integer-paise monetary calculations and Indian Rupee formatting.
 * All financial arithmetic uses Long paise or BigDecimal to avoid floating-point inaccuracy.
 */
object MoneyUtils {

    private const val MAX_PAISE_LIMIT = 1_000_000_000_00L // ₹100 crore max single entry

    /**
     * Parses a user-entered rupee string (e.g., "100.50" or "5,000") into positive integer paise.
     * Returns null if the input is invalid, non-positive, has >2 decimal places, or exceeds safe bounds.
     */
    fun parseRupeesToPaise(rawInput: String): Long? {
        val cleaned = rawInput.trim().replace(",", "")
        if (cleaned.isEmpty()) return null
        if (!Regex("^\\d+(\\.\\d{1,2})?$").matches(cleaned)) return null

        return try {
            val paiseDecimal = BigDecimal(cleaned).movePointRight(2)
            val paise = paiseDecimal.longValueExact()
            if (paise <= 0L || paise > MAX_PAISE_LIMIT) null else paise
        } catch (_: ArithmeticException) {
            null
        } catch (_: NumberFormatException) {
            null
        }
    }

    /**
     * Converts integer paise to an editable decimal string without grouping commas.
     */
    fun paiseToInputString(paise: Long): String {
        val bd = BigDecimal.valueOf(paise, 2)
        return if (paise % 100L == 0L) {
            bd.setScale(0, RoundingMode.UNNECESSARY).toPlainString()
        } else {
            bd.toPlainString()
        }
    }

    /**
     * Formats integer paise in Indian numbering format (e.g., ₹1,23,456.50).
     */
    fun formatPaise(
        paise: Long,
        currencySymbol: String = "₹",
        showPositiveSign: Boolean = false,
        showDecimalsWhenWhole: Boolean = true
    ): String {
        val isNegative = paise < 0L
        val absPaise = abs(paise)
        val wholeRupees = absPaise / 100L
        val remainderPaise = absPaise % 100L

        val formattedWhole = formatIndianInteger(wholeRupees)
        val decimalPart = if (!showDecimalsWhenWhole && remainderPaise == 0L) {
            ""
        } else {
            "." + remainderPaise.toString().padStart(2, '0')
        }

        val sign = when {
            isNegative -> "-"
            showPositiveSign && paise > 0L -> "+"
            else -> ""
        }

        return "$sign$currencySymbol$formattedWhole$decimalPart"
    }

    /**
     * Formats a non-negative integer using Indian digit grouping (e.g., 12,34,567).
     */
    private fun formatIndianInteger(value: Long): String {
        val digits = value.toString()
        if (digits.length <= 3) return digits

        val lastThree = digits.takeLast(3)
        val remaining = digits.dropLast(3)
        val groupedRemaining = remaining.reversed().chunked(2).joinToString(",").reversed()
        return "$groupedRemaining,$lastThree"
    }

    /**
     * Computes integer percentage spent safely using BigDecimal without float rounding errors.
     */
    fun calculatePercentageInt(partPaise: Long, totalPaise: Long): Int {
        if (totalPaise <= 0L || partPaise <= 0L) return 0
        return BigDecimal.valueOf(partPaise)
            .multiply(BigDecimal.valueOf(100L))
            .divide(BigDecimal.valueOf(totalPaise), 0, RoundingMode.HALF_UP)
            .toInt()
    }

    /**
     * Computes a clamped 0f..1f progress value for UI progress bars.
     */
    fun calculateProgressFraction(partPaise: Long, totalPaise: Long): Float {
        if (totalPaise <= 0L || partPaise <= 0L) return 0f
        if (partPaise >= totalPaise) return 1f
        return BigDecimal.valueOf(partPaise)
            .divide(BigDecimal.valueOf(totalPaise), 4, RoundingMode.HALF_UP)
            .toFloat()
            .coerceIn(0f, 1f)
    }

    /**
     * Computes integer average expense in paise safely.
     */
    fun calculateAveragePaise(totalPaise: Long, count: Int): Long {
        if (count <= 0 || totalPaise <= 0L) return 0L
        return totalPaise / count.toLong()
    }
}

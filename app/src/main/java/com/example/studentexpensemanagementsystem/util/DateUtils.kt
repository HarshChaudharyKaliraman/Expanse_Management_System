package com.example.studentexpensemanagementsystem.util

import java.text.DateFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Consistent date and month-year helpers compatible with Android API 24+.
 */
object DateUtils {

    private val fullDateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private val shortDateFormat = SimpleDateFormat("dd MMM", Locale.getDefault())

    /**
     * Normalizes an epoch millisecond timestamp to 12:00:00.000 local time on that calendar date
     * so UTC DatePicker selections and local timezone dates align cleanly.
     */
    fun normalizeUtcPickerMillisToLocalDay(utcMillis: Long): Long {
        val utcCal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMillis
        }
        val localCal = Calendar.getInstance().apply {
            clear()
            set(
                utcCal.get(Calendar.YEAR),
                utcCal.get(Calendar.MONTH),
                utcCal.get(Calendar.DAY_OF_MONTH),
                12,
                0,
                0
            )
            set(Calendar.MILLISECOND, 0)
        }
        return localCal.timeInMillis
    }

    /**
     * Normalizes a local epoch timestamp to 12:00:00.000 on that same local day.
     */
    fun normalizeLocalMillisToDay(localMillis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = localMillis
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    /**
     * Converts a local day timestamp to UTC midnight millis for Material3 DatePicker initial selection.
     */
    fun localMillisToUtcPickerMillis(localMillis: Long): Long {
        val localCal = Calendar.getInstance().apply { timeInMillis = localMillis }
        val utcCal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                localCal.get(Calendar.YEAR),
                localCal.get(Calendar.MONTH),
                localCal.get(Calendar.DAY_OF_MONTH),
                0,
                0,
                0
            )
            set(Calendar.MILLISECOND, 0)
        }
        return utcCal.timeInMillis
    }

    fun todayMillis(): Long = normalizeLocalMillisToDay(System.currentTimeMillis())

    fun daysAgoMillis(daysAgo: Int): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = todayMillis()
            add(Calendar.DAY_OF_YEAR, -daysAgo)
        }
        return cal.timeInMillis
    }

    fun startOfDayMillis(localMillis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = localMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun endOfDayMillis(localMillis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = localMillis
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        return cal.timeInMillis
    }

    /**
     * Returns (month 1..12, year) for the current local date.
     */
    fun currentMonthYear(): Pair<Int, Int> {
        val cal = Calendar.getInstance()
        return (cal.get(Calendar.MONTH) + 1) to cal.get(Calendar.YEAR)
    }

    /**
     * Returns (month 1..12, year) for an epoch timestamp.
     */
    fun monthYearOf(millis: Long): Pair<Int, Int> {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return (cal.get(Calendar.MONTH) + 1) to cal.get(Calendar.YEAR)
    }

    /**
     * Returns inclusive [startMillis, endMillis] for the given 1-based month and year.
     */
    fun monthRangeMillis(month: Int, year: Int): Pair<Long, Long> {
        val startCal = Calendar.getInstance().apply {
            clear()
            set(year, month - 1, 1, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val endCal = Calendar.getInstance().apply {
            clear()
            set(year, month - 1, 1, 23, 59, 59)
            set(Calendar.MILLISECOND, 999)
            set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
        }
        return startCal.timeInMillis to endCal.timeInMillis
    }

    /**
     * Returns inclusive [startMillis, endMillis] for the given year.
     */
    fun yearRangeMillis(year: Int): Pair<Long, Long> {
        val startCal = Calendar.getInstance().apply {
            clear()
            set(year, Calendar.JANUARY, 1, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val endCal = Calendar.getInstance().apply {
            clear()
            set(year, Calendar.DECEMBER, 31, 23, 59, 59)
            set(Calendar.MILLISECOND, 999)
        }
        return startCal.timeInMillis to endCal.timeInMillis
    }

    fun previousMonthYear(month: Int, year: Int): Pair<Int, Int> {
        return if (month == 1) 12 to (year - 1) else (month - 1) to year
    }

    fun formatDate(millis: Long): String = synchronized(fullDateFormat) {
        fullDateFormat.format(Date(millis))
    }

    fun formatRelativeDate(millis: Long): String {
        val todayStart = startOfDayMillis(System.currentTimeMillis())
        val yesterdayStart = startOfDayMillis(daysAgoMillis(1))
        val targetStart = startOfDayMillis(millis)
        return when (targetStart) {
            todayStart -> "Today"
            yesterdayStart -> "Yesterday"
            else -> formatDate(millis)
        }
    }

    fun formatShortDate(millis: Long): String = synchronized(shortDateFormat) {
        shortDateFormat.format(Date(millis))
    }

    fun formatMonthYear(month: Int, year: Int): String {
        val months = DateFormatSymbols(Locale.getDefault()).months
        val monthName = months.getOrElse(month - 1) { "Month $month" }
        return "$monthName $year"
    }

    fun shortMonthName(month: Int): String {
        val months = DateFormatSymbols(Locale.getDefault()).shortMonths
        return months.getOrElse(month - 1) { "M$month" }
    }
}

package com.example.domain

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.max

/**
 * API 24-safe local date utility using yyyy-MM-dd date keys.
 * All calculations use local timezone midnights to avoid UTC drift or DST off-by-one bugs.
 */
object DateUtil {

    private val dayNamesShort = arrayOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    private val monthNames = arrayOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    private val monthNamesShort = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    fun todayKey(): String = keyFromCalendar(Calendar.getInstance())

    fun keyFromCalendar(cal: Calendar): String {
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", y, m, d)
    }

    fun parseKey(key: String): Calendar {
        val parts = key.split("-")
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 12)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        if (parts.size == 3) {
            val y = parts[0].toIntOrNull() ?: cal.get(Calendar.YEAR)
            val m = (parts[1].toIntOrNull() ?: (cal.get(Calendar.MONTH) + 1)).coerceIn(1, 12) - 1
            val d = (parts[2].toIntOrNull() ?: cal.get(Calendar.DAY_OF_MONTH)).coerceIn(1, 31)
            cal.set(y, m, d)
        }
        return cal
    }

    fun addDays(dateKey: String, days: Int): String {
        val cal = parseKey(dateKey)
        cal.add(Calendar.DAY_OF_MONTH, days)
        return keyFromCalendar(cal)
    }

    /**
     * Returns whole calendar days from startKey to endKey (DST-safe via noon anchor + rounding).
     */
    fun daysBetween(startKey: String, endKey: String): Int {
        val start = parseKey(startKey).timeInMillis
        val end = parseKey(endKey).timeInMillis
        val diffMs = end - start
        return Math.round(diffMs.toDouble() / 86_400_000.0).toInt()
    }

    /**
     * Inclusive streak count from startKey to todayKey.
     * Starting today returns 1 if startKey == todayKey, 0 if startKey is in the future.
     */
    fun streakDaysSince(startKey: String, todayKey: String = todayKey()): Int {
        val diff = daysBetween(startKey, todayKey)
        return if (diff < 0) 0 else diff + 1
    }

    /**
     * Returns Monday date key for the week containing dateKey (ISO week: Monday..Sunday).
     */
    fun startOfWeekKey(dateKey: String): String {
        val cal = parseKey(dateKey)
        val dow = cal.get(Calendar.DAY_OF_WEEK) // Sun=1, Mon=2..Sat=7
        val offsetFromMonday = when (dow) {
            Calendar.SUNDAY -> 6
            else -> dow - Calendar.MONDAY
        }
        cal.add(Calendar.DAY_OF_MONTH, -offsetFromMonday)
        return keyFromCalendar(cal)
    }

    fun weekDateKeys(dateKey: String): List<String> {
        val start = startOfWeekKey(dateKey)
        return (0..6).map { addDays(start, it) }
    }

    /**
     * Returns ISO-style week identifier e.g. "2026-W52" keyed cleanly by Monday's date key.
     */
    fun weekKey(dateKey: String): String = "W-${startOfWeekKey(dateKey)}"

    fun weekLabel(mondayKey: String): String {
        val sundayKey = addDays(mondayKey, 6)
        return "${formatShortDate(mondayKey)} – ${formatShortDate(sundayKey)}"
    }

    fun dayOfWeekShort(dateKey: String): String {
        val cal = parseKey(dateKey)
        val idx = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            else -> 6
        }
        return dayNamesShort[idx]
    }

    fun isSunday(dateKey: String): Boolean {
        return parseKey(dateKey).get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY
    }

    fun monthKey(dateKey: String): String = dateKey.take(7) // yyyy-MM

    fun yearMonthLabel(year: Int, month1Based: Int): String {
        val m = (month1Based - 1).coerceIn(0, 11)
        return "${monthNames[m]} $year"
    }

    fun shiftMonth(year: Int, month1Based: Int, deltaMonths: Int): Pair<Int, Int> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, month1Based - 1)
        cal.add(Calendar.MONTH, deltaMonths)
        return cal.get(Calendar.YEAR) to (cal.get(Calendar.MONTH) + 1)
    }

    /**
     * Returns leading blank slots (Monday=0..Sunday=6) plus date keys for every day in month.
     */
    fun monthGrid(year: Int, month1Based: Int): List<String?> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 12)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.set(year, month1Based - 1, 1)
        val firstDow = cal.get(Calendar.DAY_OF_WEEK)
        val leadingBlanks = when (firstDow) {
            Calendar.SUNDAY -> 6
            else -> firstDow - Calendar.MONDAY
        }
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val list = mutableListOf<String?>()
        repeat(leadingBlanks) { list.add(null) }
        for (d in 1..daysInMonth) {
            list.add(String.format(Locale.US, "%04d-%02d-%02d", year, month1Based, d))
        }
        return list
    }

    fun monthDateKeys(year: Int, month1Based: Int): List<String> {
        val cal = Calendar.getInstance()
        cal.set(year, month1Based - 1, 1)
        val days = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        return (1..days).map { d ->
            String.format(Locale.US, "%04d-%02d-%02d", year, month1Based, d)
        }
    }

    fun dayNumber(dateKey: String): Int = dateKey.takeLast(2).toIntOrNull() ?: 1

    fun formatShortDate(dateKey: String): String {
        val cal = parseKey(dateKey)
        val m = monthNamesShort[cal.get(Calendar.MONTH)]
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return "$m $d"
    }

    fun formatReadableDate(dateKey: String): String {
        val cal = parseKey(dateKey)
        val fmt = SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault())
        return fmt.format(cal.time)
    }

    fun currentYearMonth(): Pair<Int, Int> {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) to (cal.get(Calendar.MONTH) + 1)
    }

    fun safeMax(a: Int, b: Int): Int = max(a, b)
}

package com.pixel.callreminderprototype.core.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

object DateTimeUtils {
    fun dateKey(timeMillis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = timeMillis }
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", y, m, d)
    }

    fun dateKey(year: Int, monthZeroBased: Int, dayOfMonth: Int): String {
        return String.format(Locale.US, "%04d-%02d-%02d", year, monthZeroBased + 1, dayOfMonth)
    }

    fun startOfDayMillis(timeMillis: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = timeMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun daysUntilTask(taskDateMillis: Long, nowMillis: Long = System.currentTimeMillis()): Int {
        val diff = startOfDayMillis(taskDateMillis) - startOfDayMillis(nowMillis)
        return max(0, (diff.toDouble() / 86_400_000.0).roundToInt())
    }

    fun formatShortWeekdayTime(timeMillis: Long, enabled: Boolean): String {
        val date = Date(timeMillis)
        val weekday = SimpleDateFormat("EEE", Locale.US).format(date)
        val time = SimpleDateFormat("h:mm a", Locale.US).format(date)
        return if (enabled) "$weekday\n$time" else "$weekday\n$time\nPaused"
    }

    fun formatFullDate(timeMillis: Long): String {
        return SimpleDateFormat("EEE, MMM d yyyy", Locale.US).format(Date(timeMillis))
    }

    fun formatEditorDate(year: Int, monthZeroBased: Int, dayOfMonth: Int): String {
        val cal = Calendar.getInstance().apply { set(year, monthZeroBased, dayOfMonth, 0, 0, 0) }
        return SimpleDateFormat("EEE, MMM d, yyyy", Locale.US).format(cal.time)
    }

    fun formatTime12(hour24: Int, minute: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour24.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
        }
        return SimpleDateFormat("h:mm a", Locale.US).format(cal.time)
    }

    fun formatTime12(timeMillis: Long): String {
        return SimpleDateFormat("h:mm a", Locale.US).format(Date(timeMillis))
    }

    fun formatShortCardDate(timeMillis: Long): String {
        return SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date(timeMillis))
    }

    fun formatDateTimeMedium(timeMillis: Long): String {
        return SimpleDateFormat("MMM d, yyyy, h:mm a", Locale.US).format(Date(timeMillis))
    }

    fun formatDropbuyListDate(timeMillis: Long): String {
        return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale("en", "IN")).format(Date(timeMillis))
    }

    fun format12HourFromIso(isoLocal: String): String {
        val timePart = isoLocal.substringAfter("T", "")
        val parts = timePart.split(":")
        val h24 = parts.getOrNull(0)?.toIntOrNull() ?: return timePart
        val m = parts.getOrNull(1)?.toIntOrNull() ?: return timePart
        return formatTime12(h24, m)
    }

    fun toLocalMinutesKey(isoLocal: String): Long {
        val datePart = isoLocal.substringBefore("T", "")
        val timePart = isoLocal.substringAfter("T", "")
        if (datePart.isEmpty() || timePart.isEmpty()) return 0L
        val dParts = datePart.split("-").mapNotNull { it.toIntOrNull() }
        val tParts = timePart.split(":").mapNotNull { it.toIntOrNull() }
        if (dParts.size < 3 || tParts.size < 2) return 0L
        val cal = Calendar.getInstance().apply {
            set(dParts[0], dParts[1] - 1, dParts[2], tParts[0], tParts[1], 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis / 60_000L
    }

    fun currencySymbol(code: String?): String {
        val normalized = code?.trim()?.uppercase(Locale.US).orEmpty()
        return when (normalized) {
            "INR", "₹", "" -> "₹"
            "USD", "$" -> "$"
            "EUR", "€" -> "€"
            "GBP", "£" -> "£"
            "JPY", "CNY", "¥" -> "¥"
            "AUD" -> "A$"
            "CAD" -> "C$"
            "SGD" -> "S$"
            "AED" -> "د.إ"
            "SAR" -> "﷼"
            else -> code ?: "₹"
        }
    }
}

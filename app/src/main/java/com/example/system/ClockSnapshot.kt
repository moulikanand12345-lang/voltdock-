package com.example.system

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class ClockSnapshot(
    val epochMillis: Long,
    val hour24: Int,
    val minute: Int,
    val second: Int
) {
    fun format(pattern: String, locale: Locale = Locale.getDefault()): String {
        return SimpleDateFormat(pattern, locale).format(Date(epochMillis))
    }

    companion object {
        fun now(): ClockSnapshot {
            val cal = Calendar.getInstance()
            return ClockSnapshot(
                epochMillis = cal.timeInMillis,
                hour24 = cal.get(Calendar.HOUR_OF_DAY),
                minute = cal.get(Calendar.MINUTE),
                second = cal.get(Calendar.SECOND)
            )
        }
    }
}

package com.example.system

import android.app.AlarmManager
import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object NextAlarmHelper {
    fun getNextAlarmLabel(context: Context, use24Hour: Boolean): String? {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return null
        val nextAlarm = runCatching { alarmManager.nextAlarmClock }.getOrNull() ?: return null
        val triggerTime = nextAlarm.triggerTime
        if (triggerTime <= 0L) return null

        val pattern = if (use24Hour) "EEE HH:mm" else "EEE h:mm a"
        return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(triggerTime))
    }
}

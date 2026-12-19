package com.notedpad.app.ui.components

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateFormatting {

    fun formatListTimestamp(timestampMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val calTarget = Calendar.getInstance().apply { timeInMillis = timestampMillis }
        val calNow = Calendar.getInstance().apply { timeInMillis = nowMillis }

        val sameDay = calTarget.get(Calendar.YEAR) == calNow.get(Calendar.YEAR) &&
            calTarget.get(Calendar.DAY_OF_YEAR) == calNow.get(Calendar.DAY_OF_YEAR)

        if (sameDay) {
            return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestampMillis))
        }

        val calYesterday = (calNow.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
        val isYesterday = calTarget.get(Calendar.YEAR) == calYesterday.get(Calendar.YEAR) &&
            calTarget.get(Calendar.DAY_OF_YEAR) == calYesterday.get(Calendar.DAY_OF_YEAR)

        if (isYesterday) return "Yesterday"

        val diffDays = ((nowMillis - timestampMillis) / (24L * 60L * 60L * 1000L))
        if (diffDays in 0..6) {
            return SimpleDateFormat("EEEE", Locale.getDefault()).format(Date(timestampMillis))
        }

        return SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(Date(timestampMillis))
    }

    fun formatEditorTimestamp(timestampMillis: Long): String {
        return SimpleDateFormat("d MMMM yyyy 'at' HH:mm", Locale.getDefault())
            .format(Date(timestampMillis))
    }
}

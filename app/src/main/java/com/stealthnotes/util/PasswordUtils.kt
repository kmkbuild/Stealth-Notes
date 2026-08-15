package com.stealthnotes.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object PasswordUtils {
    fun isValidPin(pin: String): Boolean {
        return pin.length in 4..6 && pin.all { it.isDigit() }
    }

    fun formatTimestamp(timestamp: Long): String {
        val date = Date(timestamp)
        val now = Calendar.getInstance()
        val noteTime = Calendar.getInstance().apply { time = date }

        val diffInMillis = now.timeInMillis - noteTime.timeInMillis
        val diffInHours = diffInMillis / (1000 * 60 * 60)

        return when {
            diffInHours < 24 && now.get(Calendar.DAY_OF_YEAR) == noteTime.get(Calendar.DAY_OF_YEAR) -> {
                if (diffInHours == 0L) {
                    val diffInMinutes = diffInMillis / (1000 * 60)
                    if (diffInMinutes == 0L) "Just now" else "$diffInMinutes mins ago"
                } else {
                    "$diffInHours hours ago"
                }
            }
            diffInHours < 48 && now.get(Calendar.DAY_OF_YEAR) - noteTime.get(Calendar.DAY_OF_YEAR) == 1 -> "Yesterday"
            else -> SimpleDateFormat("MMM dd", Locale.getDefault()).format(date)
        }
    }

    fun formatDateAbsolute(timestamp: Long): String {
        return SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(timestamp))
    }

    fun getAutoLockLabel(timeout: Long): String {
        return when (timeout) {
            0L          -> "Immediately"
            30_000L     -> "30 seconds"
            60_000L     -> "1 minute"
            300_000L    -> "5 minutes"
            600_000L    -> "10 minutes"
            1_800_000L  -> "30 minutes"
            else        -> "Immediately"
        }
    }
}

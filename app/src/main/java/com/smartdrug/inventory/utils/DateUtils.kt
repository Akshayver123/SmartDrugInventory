package com.smartdrug.inventory.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {

    private val displayFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private val firestoreFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun formatDisplay(date: Date?): String =
        date?.let { displayFormat.format(it) } ?: "—"

    fun formatFirestore(date: Date?): String =
        date?.let { firestoreFormat.format(it) } ?: ""

    fun parseFirestore(str: String): Date? = try {
        firestoreFormat.parse(str)
    } catch (e: Exception) { null }

    /** Human-readable time-until-expiry string */
    fun expiryLabel(date: Date?): String {
        date ?: return "No expiry date"
        val days = (date.time - System.currentTimeMillis()) / (1000 * 60 * 60 * 24)
        return when {
            days < 0    -> "Expired ${-days} day${if (-days != 1L) "s" else ""} ago"
            days == 0L  -> "Expires today!"
            days <= 7   -> "Expires in $days day${if (days != 1L) "s" else ""} ⚠"
            days <= 30  -> "Expires in $days days"
            else        -> "Expires ${displayFormat.format(date)}"
        }
    }
}

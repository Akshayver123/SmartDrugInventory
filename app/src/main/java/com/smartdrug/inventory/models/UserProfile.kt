package com.smartdrug.inventory.models

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class UserProfile(
    @DocumentId
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val clinicName: String = "",
    val city: String = "",
    val state: String = "",
    val licenseNumber: String = "",
    val profileInitials: String = "",
    val notifyExpiryDays: Int = 30,     // Alert X days before expiry
    val notifyLowStock: Boolean = true,
    val pushNotifications: Boolean = true,
    val notifyOutOfStock: Boolean = true,
    val notifyVendorOrders: Boolean = true,
    val notifyOrderDelays: Boolean = true,
    val dailyDigest: Boolean = false,
    val weeklyReport: Boolean = false,
    @ServerTimestamp
    val createdAt: Date? = null
) {
    @com.google.firebase.firestore.Exclude
    fun getInitials(): String {
        if (profileInitials.isNotEmpty()) return profileInitials
        val parts = name.trim().split(" ")
        return when {
            parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
            parts.isNotEmpty() -> parts[0].take(2).uppercase()
            else -> "??"
        }
    }
}

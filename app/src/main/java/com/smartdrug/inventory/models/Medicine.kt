package com.smartdrug.inventory.models

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Medicine(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val genericName: String = "",
    val batchNumber: String = "",
    val category: String = "",
    val manufacturer: String = "",
    val supplier: String = "",
    val quantity: Int = 0,
    val minimumStock: Int = 10,
    val unitPrice: Double = 0.0,
    val mrp: Double = 0.0,
    val expiryDate: Date? = null,
    val manufactureDate: Date? = null,
    val location: String = "",
    val description: String = "",
    val userId: String = "",
    @ServerTimestamp
    val createdAt: Date? = null,
    @ServerTimestamp
    val updatedAt: Date? = null
) {
    fun isExpired(): Boolean {
        val today = Date()
        return expiryDate?.before(today) == true
    }

    fun daysUntilExpiry(): Long {
        val today = Date()
        val expiry = expiryDate ?: return Long.MAX_VALUE
        val diff = expiry.time - today.time
        return diff / (1000 * 60 * 60 * 24)
    }

    fun isExpiringSoon(days: Int = 30): Boolean {
        val daysLeft = daysUntilExpiry()
        return daysLeft in 0..days.toLong()
    }

    fun isLowStock(): Boolean = quantity <= minimumStock

    fun getStatusText(): String = when {
        isExpired() -> "Expired"
        isExpiringSoon(7) -> "Critical"
        isExpiringSoon(30) -> "Expiring Soon"
        isLowStock() -> "Low Stock"
        else -> "In Stock"
    }

    fun totalValue(): Double = quantity * unitPrice
}

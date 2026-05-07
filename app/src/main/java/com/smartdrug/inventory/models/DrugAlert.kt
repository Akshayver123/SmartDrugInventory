package com.smartdrug.inventory.models

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

enum class AlertType { EXPIRY_CRITICAL, EXPIRY_WARNING, LOW_STOCK, OUT_OF_STOCK }
enum class AlertStatus { ACTIVE, DISMISSED, RESOLVED }

data class DrugAlert(
    @DocumentId
    val id: String = "",
    val medicineId: String = "",
    val medicineName: String = "",
    val alertType: AlertType = AlertType.EXPIRY_WARNING,
    val status: AlertStatus = AlertStatus.ACTIVE,
    val message: String = "",
    val daysUntilExpiry: Long = 0,
    val currentStock: Int = 0,
    val minimumStock: Int = 0,
    val userId: String = "",
    @ServerTimestamp
    val createdAt: Date? = null
) {
    fun isCritical(): Boolean =
        alertType == AlertType.EXPIRY_CRITICAL || alertType == AlertType.OUT_OF_STOCK

    fun getColorRes(): String = when (alertType) {
        AlertType.EXPIRY_CRITICAL, AlertType.OUT_OF_STOCK -> "red"
        else -> "amber"
    }
}

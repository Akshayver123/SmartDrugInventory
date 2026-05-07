package com.smartdrug.inventory.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.smartdrug.inventory.models.AlertStatus
import com.smartdrug.inventory.models.AlertType
import com.smartdrug.inventory.models.DrugAlert
import com.smartdrug.inventory.models.Medicine
import com.smartdrug.inventory.models.UserProfile
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.Date

class FirebaseRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val currentUserId: String
        get() = auth.currentUser?.uid ?: throw IllegalStateException("User not logged in")

    // ─── Collection References ───────────────────────────────────────────────

    private fun medicinesCollection() =
        db.collection("users").document(currentUserId).collection("medicines")

    private fun alertsCollection() =
        db.collection("users").document(currentUserId).collection("alerts")

    private fun userDocument() =
        db.collection("users").document(currentUserId)

    // ─── Medicine CRUD ────────────────────────────────────────────────────────

    fun getMedicinesFlow(): Flow<List<Medicine>> = callbackFlow {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }

        val listener = db.collection("users").document(uid).collection("medicines")
            .orderBy("name", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("FirebaseRepository", "Firestore Error (Medicines): ${error.message}")
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.toObjects(Medicine::class.java) ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addMedicine(medicine: Medicine): String {
        val docRef = medicinesCollection().document()
        val withUser = medicine.copy(id = docRef.id, userId = currentUserId)
        docRef.set(withUser).await()
        checkAndGenerateAlerts(withUser)
        return docRef.id
    }

    suspend fun updateMedicine(medicine: Medicine) {
        medicinesCollection().document(medicine.id).set(medicine).await()
        checkAndGenerateAlerts(medicine)
    }

    suspend fun deleteMedicine(medicineId: String) {
        medicinesCollection().document(medicineId).delete().await()
        // Also remove associated alerts
        val alerts = alertsCollection()
            .whereEqualTo("medicineId", medicineId).get().await()
        alerts.documents.forEach { it.reference.delete() }
    }

    suspend fun getMedicineById(medicineId: String): Medicine? {
        return medicinesCollection().document(medicineId).get().await()
            .toObject(Medicine::class.java)
    }

    suspend fun searchMedicines(query: String): List<Medicine> {
        val all = medicinesCollection().orderBy("name").get().await()
            .toObjects(Medicine::class.java)
        return all.filter {
            it.name.contains(query, ignoreCase = true) ||
                    it.genericName.contains(query, ignoreCase = true) ||
                    it.batchNumber.contains(query, ignoreCase = true) ||
                    it.supplier.contains(query, ignoreCase = true)
        }
    }

    // ─── Dashboard Stats ──────────────────────────────────────────────────────

    suspend fun getDashboardStats(): DashboardStats {
        val medicines = medicinesCollection().get().await().toObjects(Medicine::class.java)
        val total = medicines.size
        val expiringSoon = medicines.count { it.isExpiringSoon(30) && !it.isExpired() }
        val lowStock = medicines.count { it.isLowStock() }
        val totalValue = medicines.sumOf { it.totalValue() }
        val activeAlerts = alertsCollection()
            .whereEqualTo("status", AlertStatus.ACTIVE.name).get().await().size()
        return DashboardStats(total, expiringSoon, lowStock, activeAlerts, totalValue)
    }

    // ─── Alerts ───────────────────────────────────────────────────────────────

    fun getActiveAlertsFlow(): Flow<List<DrugAlert>> = callbackFlow {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }

        val listener = db.collection("users").document(uid).collection("alerts")
            .whereEqualTo("status", AlertStatus.ACTIVE.name)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("FirebaseRepository", "Firestore Error (Alerts): ${error.message}")
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.toObjects(DrugAlert::class.java) ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun dismissAlert(alertId: String) {
        alertsCollection().document(alertId)
            .update("status", AlertStatus.DISMISSED.name).await()
    }

    private suspend fun checkAndGenerateAlerts(medicine: Medicine) {
        // Get user's notification preferences
        val userProfile = getUserProfile() ?: return
        
        val existing = alertsCollection()
            .whereEqualTo("medicineId", medicine.id)
            .whereEqualTo("status", AlertStatus.ACTIVE.name)
            .get().await().documents

        existing.forEach { it.reference.delete().await() }

        val alerts = mutableListOf<DrugAlert>()
        val days = medicine.daysUntilExpiry()

        // Check expiry alerts based on user preferences
        if (userProfile.notifyExpiryDays > 0) {
            when {
                medicine.isExpired() && userProfile.notifyExpiryDays >= 0 -> alerts.add(DrugAlert(
                    medicineId = medicine.id,
                    medicineName = medicine.name,
                    alertType = AlertType.EXPIRY_CRITICAL,
                    message = "${medicine.name} has EXPIRED. Batch: ${medicine.batchNumber}",
                    daysUntilExpiry = days,
                    userId = currentUserId
                ))
                days <= 7 && days <= userProfile.notifyExpiryDays -> alerts.add(DrugAlert(
                    medicineId = medicine.id,
                    medicineName = medicine.name,
                    alertType = AlertType.EXPIRY_CRITICAL,
                    message = "${medicine.name} expires in $days days! Batch: ${medicine.batchNumber}",
                    daysUntilExpiry = days,
                    userId = currentUserId
                ))
                days <= 30 && days <= userProfile.notifyExpiryDays -> alerts.add(DrugAlert(
                    medicineId = medicine.id,
                    medicineName = medicine.name,
                    alertType = AlertType.EXPIRY_WARNING,
                    message = "${medicine.name} expires in $days days. Batch: ${medicine.batchNumber}",
                    daysUntilExpiry = days,
                    userId = currentUserId
                ))
            }
        }

        // Check stock alerts based on user preferences
        if (medicine.quantity == 0 && userProfile.notifyOutOfStock) {
            alerts.add(DrugAlert(
                medicineId = medicine.id,
                medicineName = medicine.name,
                alertType = AlertType.OUT_OF_STOCK,
                message = "${medicine.name} is OUT OF STOCK!",
                currentStock = 0,
                minimumStock = medicine.minimumStock,
                userId = currentUserId
            ))
        } else if (medicine.isLowStock() && userProfile.notifyLowStock) {
            alerts.add(DrugAlert(
                medicineId = medicine.id,
                medicineName = medicine.name,
                alertType = AlertType.LOW_STOCK,
                message = "${medicine.name} is low — only ${medicine.quantity} units left.",
                currentStock = medicine.quantity,
                minimumStock = medicine.minimumStock,
                userId = currentUserId
            ))
        }

        // Only create alerts if push notifications are enabled
        if (userProfile.pushNotifications) {
            alerts.forEach { alert ->
                val ref = alertsCollection().document()
                ref.set(alert.copy(id = ref.id)).await()
            }
        }
    }

    // ─── User Profile ─────────────────────────────────────────────────────────

    suspend fun getUserProfile(): UserProfile? {
        return userDocument().get().await().toObject(UserProfile::class.java)
    }

    suspend fun saveUserProfile(profile: UserProfile) {
        userDocument().set(profile, com.google.firebase.firestore.SetOptions.merge()).await()
    }

    suspend fun updateNotificationSettings(
        expiryDays: Int,
        lowStock: Boolean,
        outOfStock: Boolean,
        pushNotifications: Boolean,
        vendorOrders: Boolean,
        orderDelays: Boolean,
        dailyDigest: Boolean,
        weeklyReport: Boolean
    ) {
        userDocument().update(
            "notifyExpiryDays", expiryDays,
            "notifyLowStock", lowStock,
            "notifyOutOfStock", outOfStock,
            "pushNotifications", pushNotifications,
            "notifyVendorOrders", vendorOrders,
            "notifyOrderDelays", orderDelays,
            "dailyDigest", dailyDigest,
            "weeklyReport", weeklyReport
        ).await()
    }

    // ─── Analytics ────────────────────────────────────────────────────────────

    suspend fun getAnalyticsData(): AnalyticsData {
        val medicines = medicinesCollection().get().await().toObjects(Medicine::class.java)

        val categoryMap = mutableMapOf<String, Int>()
        medicines.forEach { m ->
            categoryMap[m.category] = (categoryMap[m.category] ?: 0) + m.quantity
        }

        val mostUsed = medicines.maxByOrNull { it.quantity }
        val mostExpired = medicines.filter { it.isExpired() }
        val totalValue = medicines.sumOf { it.totalValue() }
        val expiryWaste = if (medicines.isNotEmpty())
            (mostExpired.size.toDouble() / medicines.size * 100).toInt() else 0

        return AnalyticsData(
            categoryDistribution = categoryMap,
            mostUsedMedicine = mostUsed?.name ?: "-",
            expiredCount = mostExpired.size,
            totalInventoryValue = totalValue,
            expiryWastePercent = expiryWaste,
            totalMedicines = medicines.size,
            lowStockCount = medicines.count { it.isLowStock() }
        )
    }
}

// ─── Data classes for results ─────────────────────────────────────────────────

data class DashboardStats(
    val totalMedicines: Int = 0,
    val expiringSoon: Int = 0,
    val lowStock: Int = 0,
    val activeAlerts: Int = 0,
    val totalInventoryValue: Double = 0.0
)

data class AnalyticsData(
    val categoryDistribution: Map<String, Int> = emptyMap(),
    val mostUsedMedicine: String = "",
    val expiredCount: Int = 0,
    val totalInventoryValue: Double = 0.0,
    val expiryWastePercent: Int = 0,
    val totalMedicines: Int = 0,
    val lowStockCount: Int = 0
)

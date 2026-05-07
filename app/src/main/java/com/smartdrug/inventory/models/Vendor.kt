package com.smartdrug.inventory.models

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Vendor(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val contactPerson: String = "",
    val email: String = "",
    val phone: String = "",
    val address: String = "",
    val city: String = "",
    val state: String = "",
    val postalCode: String = "",
    val country: String = "",
    val taxId: String = "",
    val licenseNumber: String = "",
    val paymentTerms: String = "",
    val notes: String = "",
    val isActive: Boolean = true,
    val rating: Float = 0f,
    val totalOrders: Int = 0,
    val userId: String = "",
    @ServerTimestamp
    val createdAt: Date? = null,
    @ServerTimestamp
    val updatedAt: Date? = null
) {
    fun getFullAddress(): String {
        return listOf(address, city, state, postalCode, country)
            .filter { it.isNotBlank() }
            .joinToString(", ")
    }

    fun getDisplayName(): String = if (name.isNotBlank()) name else contactPerson

    fun isPreferredVendor(): Boolean = rating >= 4.0f && totalOrders >= 5
}

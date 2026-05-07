package com.smartdrug.inventory.models

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class PurchaseOrderItem(
    val medicineId: String = "",
    val medicineName: String = "",
    val batchNumber: String = "",
    val quantity: Int = 0,
    val unitPrice: Double = 0.0,
    val total: Double = 0.0
)

data class PurchaseOrder(
    @DocumentId
    val id: String = "",
    val orderNumber: String = "",
    val vendorId: String = "",
    val vendorName: String = "",
    val orderDate: Date? = null,
    val expectedDeliveryDate: Date? = null,
    val actualDeliveryDate: Date? = null,
    val status: OrderStatus = OrderStatus.PENDING,
    val items: List<PurchaseOrderItem> = emptyList(),
    val subtotal: Double = 0.0,
    val taxAmount: Double = 0.0,
    val discountAmount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val paymentStatus: PaymentStatus = PaymentStatus.PENDING,
    val paymentMethod: String = "",
    val notes: String = "",
    val createdBy: String = "",
    val userId: String = "",
    @ServerTimestamp
    val createdAt: Date? = null,
    @ServerTimestamp
    val updatedAt: Date? = null
) {
    fun getTotalItems(): Int = items.sumOf { it.quantity }
    
    fun getFormattedStatus(): String = status.displayName
    
    fun getFormattedPaymentStatus(): String = paymentStatus.displayName
    
    fun isOverdue(): Boolean {
        val expected = expectedDeliveryDate ?: return false
        val today = Date()
        return expected.before(today) && status != OrderStatus.DELIVERED && status != OrderStatus.CANCELLED
    }
    
    fun getDaysUntilDelivery(): Long {
        val expected = expectedDeliveryDate ?: return Long.MAX_VALUE
        val today = Date()
        val diff = expected.time - today.time
        return diff / (1000 * 60 * 60 * 24)
    }
}

enum class OrderStatus(val displayName: String) {
    PENDING("Pending"),
    CONFIRMED("Confirmed"),
    PROCESSING("Processing"),
    SHIPPED("Shipped"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled")
}

enum class PaymentStatus(val displayName: String) {
    PENDING("Pending"),
    PARTIAL("Partial"),
    PAID("Paid"),
    OVERDUE("Overdue"),
    CANCELLED("Cancelled")
}

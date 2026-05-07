package com.smartdrug.inventory.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.smartdrug.inventory.models.PurchaseOrder
import com.smartdrug.inventory.models.Vendor
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class VendorRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val currentUserId: String
        get() = auth.currentUser?.uid ?: throw IllegalStateException("User not logged in")

    // ─── Collection References ───────────────────────────────────────────────

    private fun vendorsCollection() =
        db.collection("users").document(currentUserId).collection("vendors")

    private fun purchaseOrdersCollection() =
        db.collection("users").document(currentUserId).collection("purchaseOrders")

    // ─── Vendor CRUD ────────────────────────────────────────────────────────

    fun getVendorsFlow(): Flow<List<Vendor>> = callbackFlow {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }

        val listener = db.collection("users").document(uid).collection("vendors")
            .orderBy("name", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("VendorRepository", "Firestore Error (Vendors): ${error.message}")
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.toObjects(Vendor::class.java) ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addVendor(vendor: Vendor): String {
        val docRef = vendorsCollection().document()
        val withUser = vendor.copy(id = docRef.id, userId = currentUserId)
        docRef.set(withUser).await()
        return docRef.id
    }

    suspend fun updateVendor(vendor: Vendor) {
        vendorsCollection().document(vendor.id).set(vendor).await()
    }

    suspend fun deleteVendor(vendorId: String) {
        vendorsCollection().document(vendorId).delete().await()
        // Also delete associated purchase orders
        val orders = purchaseOrdersCollection()
            .whereEqualTo("vendorId", vendorId).get().await()
        orders.documents.forEach { it.reference.delete() }
    }

    suspend fun getVendorById(vendorId: String): Vendor? {
        return vendorsCollection().document(vendorId).get().await()
            .toObject(Vendor::class.java)
    }

    suspend fun searchVendors(query: String): List<Vendor> {
        val all = vendorsCollection().orderBy("name").get().await()
            .toObjects(Vendor::class.java)
        return all.filter {
            it.name.contains(query, ignoreCase = true) ||
                    it.contactPerson.contains(query, ignoreCase = true) ||
                    it.email.contains(query, ignoreCase = true) ||
                    it.phone.contains(query, ignoreCase = true)
        }
    }

    suspend fun getActiveVendors(): List<Vendor> {
        return vendorsCollection()
            .whereEqualTo("isActive", true)
            .orderBy("name")
            .get().await()
            .toObjects(Vendor::class.java)
    }

    suspend fun getPreferredVendors(): List<Vendor> {
        val all = vendorsCollection().get().await().toObjects(Vendor::class.java)
        return all.filter { it.isPreferredVendor() }
    }

    // ─── Purchase Order CRUD ───────────────────────────────────────────────────

    fun getPurchaseOrdersFlow(): Flow<List<PurchaseOrder>> = callbackFlow {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }

        val listener = db.collection("users").document(uid).collection("purchaseOrders")
            .orderBy("orderDate", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("VendorRepository", "Firestore Error (Purchase Orders): ${error.message}")
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.toObjects(PurchaseOrder::class.java) ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addPurchaseOrder(purchaseOrder: PurchaseOrder): String {
        val docRef = purchaseOrdersCollection().document()
        val withUser = purchaseOrder.copy(id = docRef.id, userId = currentUserId)
        docRef.set(withUser).await()
        return docRef.id
    }

    suspend fun updatePurchaseOrder(purchaseOrder: PurchaseOrder) {
        purchaseOrdersCollection().document(purchaseOrder.id).set(purchaseOrder).await()
    }

    suspend fun deletePurchaseOrder(orderId: String) {
        purchaseOrdersCollection().document(orderId).delete().await()
    }

    suspend fun getPurchaseOrderById(orderId: String): PurchaseOrder? {
        return purchaseOrdersCollection().document(orderId).get().await()
            .toObject(PurchaseOrder::class.java)
    }

    suspend fun getPurchaseOrdersByVendor(vendorId: String): List<PurchaseOrder> {
        return purchaseOrdersCollection()
            .whereEqualTo("vendorId", vendorId)
            .orderBy("orderDate", Query.Direction.DESCENDING)
            .get().await()
            .toObjects(PurchaseOrder::class.java)
    }

    suspend fun getPendingPurchaseOrders(): List<PurchaseOrder> {
        return purchaseOrdersCollection()
            .whereEqualTo("status", "PENDING")
            .orderBy("orderDate", Query.Direction.ASCENDING)
            .get().await()
            .toObjects(PurchaseOrder::class.java)
    }

    suspend fun getOverdueOrders(): List<PurchaseOrder> {
        val all = purchaseOrdersCollection().get().await().toObjects(PurchaseOrder::class.java)
        return all.filter { it.isOverdue() }
    }

    // ─── Vendor Statistics ─────────────────────────────────────────────────────

    suspend fun getVendorStats(): VendorStats {
        val vendors = vendorsCollection().get().await().toObjects(Vendor::class.java)
        val orders = purchaseOrdersCollection().get().await().toObjects(PurchaseOrder::class.java)
        
        val totalVendors = vendors.size
        val activeVendors = vendors.count { it.isActive }
        val preferredVendors = vendors.count { it.isPreferredVendor() }
        val pendingOrders = orders.count { it.status.name == "PENDING" }
        val overdueOrders = orders.count { it.isOverdue() }
        val totalOrderValue = orders.filter { it.status.name != "CANCELLED" }.sumOf { it.totalAmount }
        
        return VendorStats(
            totalVendors = totalVendors,
            activeVendors = activeVendors,
            preferredVendors = preferredVendors,
            pendingOrders = pendingOrders,
            overdueOrders = overdueOrders,
            totalOrderValue = totalOrderValue
        )
    }
}

// ─── Data classes for results ─────────────────────────────────────────────────

data class VendorStats(
    val totalVendors: Int = 0,
    val activeVendors: Int = 0,
    val preferredVendors: Int = 0,
    val pendingOrders: Int = 0,
    val overdueOrders: Int = 0,
    val totalOrderValue: Double = 0.0
)

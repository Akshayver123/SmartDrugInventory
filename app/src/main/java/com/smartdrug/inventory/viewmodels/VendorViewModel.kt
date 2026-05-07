package com.smartdrug.inventory.viewmodels

import androidx.lifecycle.*
import com.smartdrug.inventory.models.PurchaseOrder
import com.smartdrug.inventory.models.Vendor
import com.smartdrug.inventory.repository.VendorRepository
import com.smartdrug.inventory.repository.VendorStats
import kotlinx.coroutines.launch

class VendorViewModel : ViewModel() {

    private val repository = VendorRepository()

    // ── Live Data ───────────────────────────────────────────────────────────────
    val vendors: LiveData<List<Vendor>> =
        repository.getVendorsFlow().asLiveData()

    val purchaseOrders: LiveData<List<PurchaseOrder>> =
        repository.getPurchaseOrdersFlow().asLiveData()

    // ── Operation result (true = success) ─────────────────────────────────────
    private val _operationResult = MutableLiveData<Boolean>()
    val operationResult: LiveData<Boolean> = _operationResult

    // ── Vendor Stats ───────────────────────────────────────────────────────────
    private val _vendorStats = MutableLiveData<VendorStats>()
    val vendorStats: LiveData<VendorStats> = _vendorStats

    // ── Search Results ────────────────────────────────────────────────────────
    private val _vendorSearchResults = MutableLiveData<List<Vendor>>()
    val vendorSearchResults: LiveData<List<Vendor>> = _vendorSearchResults

    private val _orderSearchResults = MutableLiveData<List<PurchaseOrder>>()
    val orderSearchResults: LiveData<List<PurchaseOrder>> = _orderSearchResults

    // ── Single item fetch ───────────────────────────────────────────────────────
    private val _selectedVendor = MutableLiveData<Vendor?>()
    private val _selectedOrder = MutableLiveData<PurchaseOrder?>()

    fun getVendorById(id: String): LiveData<Vendor?> {
        viewModelScope.launch {
            try {
                _selectedVendor.value = repository.getVendorById(id)
            } catch (e: Exception) {
                _selectedVendor.value = null
            }
        }
        return _selectedVendor
    }

    fun getPurchaseOrderById(id: String): LiveData<PurchaseOrder?> {
        viewModelScope.launch {
            try {
                _selectedOrder.value = repository.getPurchaseOrderById(id)
            } catch (e: Exception) {
                _selectedOrder.value = null
            }
        }
        return _selectedOrder
    }

    // ── Vendor CRUD ────────────────────────────────────────────────────────────
    fun addVendor(vendor: Vendor) {
        viewModelScope.launch {
            try {
                repository.addVendor(vendor)
                _operationResult.value = true
            } catch (e: Exception) {
                _operationResult.value = false
            }
        }
    }

    fun updateVendor(vendor: Vendor) {
        viewModelScope.launch {
            try {
                repository.updateVendor(vendor)
                _operationResult.value = true
            } catch (e: Exception) {
                _operationResult.value = false
            }
        }
    }

    fun deleteVendor(vendorId: String) {
        viewModelScope.launch {
            try {
                repository.deleteVendor(vendorId)
                _operationResult.value = true
            } catch (e: Exception) {
                _operationResult.value = false
            }
        }
    }

    // ── Purchase Order CRUD ─────────────────────────────────────────────────────
    fun addPurchaseOrder(purchaseOrder: PurchaseOrder) {
        viewModelScope.launch {
            try {
                repository.addPurchaseOrder(purchaseOrder)
                _operationResult.value = true
            } catch (e: Exception) {
                _operationResult.value = false
            }
        }
    }

    fun updatePurchaseOrder(purchaseOrder: PurchaseOrder) {
        viewModelScope.launch {
            try {
                repository.updatePurchaseOrder(purchaseOrder)
                _operationResult.value = true
            } catch (e: Exception) {
                _operationResult.value = false
            }
        }
    }

    fun deletePurchaseOrder(orderId: String) {
        viewModelScope.launch {
            try {
                repository.deletePurchaseOrder(orderId)
                _operationResult.value = true
            } catch (e: Exception) {
                _operationResult.value = false
            }
        }
    }

    // ── Search Functions ───────────────────────────────────────────────────────
    fun searchVendors(query: String) {
        viewModelScope.launch {
            try {
                _vendorSearchResults.value = repository.searchVendors(query)
            } catch (e: Exception) {
                _vendorSearchResults.value = emptyList()
            }
        }
    }

    fun searchPurchaseOrders(query: String) {
        viewModelScope.launch {
            try {
                val allOrders = purchaseOrders.value ?: emptyList()
                val results = allOrders.filter { order ->
                    order.orderNumber.contains(query, ignoreCase = true) ||
                    order.vendorName.contains(query, ignoreCase = true) ||
                    order.items.any { it.medicineName.contains(query, ignoreCase = true) }
                }
                _orderSearchResults.value = results
            } catch (e: Exception) {
                _orderSearchResults.value = emptyList()
            }
        }
    }

    // ── Filter Functions ───────────────────────────────────────────────────────
    fun getActiveVendors(): LiveData<List<Vendor>> = liveData {
        try {
            emit(repository.getActiveVendors())
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    fun getPreferredVendors(): LiveData<List<Vendor>> = liveData {
        try {
            emit(repository.getPreferredVendors())
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    fun getPendingOrders(): LiveData<List<PurchaseOrder>> = liveData {
        try {
            emit(repository.getPendingPurchaseOrders())
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    fun getOverdueOrders(): LiveData<List<PurchaseOrder>> = liveData {
        try {
            emit(repository.getOverdueOrders())
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    fun getOrdersByVendor(vendorId: String): LiveData<List<PurchaseOrder>> = liveData {
        try {
            emit(repository.getPurchaseOrdersByVendor(vendorId))
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    // ── Stats ─────────────────────────────────────────────────────────────────────
    fun loadVendorStats() {
        viewModelScope.launch {
            try {
                _vendorStats.value = repository.getVendorStats()
            } catch (e: Exception) { /* handle */ }
        }
    }

    // ── Utility Functions ───────────────────────────────────────────────────────
    fun generateOrderNumber(): String {
        return "PO-${System.currentTimeMillis()}"
    }

    fun clearOperationResult() {
        _operationResult.value = null
    }
}

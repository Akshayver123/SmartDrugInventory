package com.smartdrug.inventory.activities

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.SearchView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.smartdrug.inventory.R
import com.smartdrug.inventory.adapters.PurchaseOrderAdapter
import com.smartdrug.inventory.databinding.ActivityPurchaseOrderBinding
import com.smartdrug.inventory.models.OrderStatus
import com.smartdrug.inventory.models.PurchaseOrder
import com.smartdrug.inventory.viewmodels.VendorViewModel
import java.text.SimpleDateFormat
import java.util.*

class PurchaseOrderActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPurchaseOrderBinding
    private val viewModel: VendorViewModel by viewModels()
    private lateinit var orderAdapter: PurchaseOrderAdapter
    private var filterVendorId: String? = null
    private var filterStatus: OrderStatus? = null

    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPurchaseOrderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        filterVendorId = intent.getStringExtra("vendor_id")
        val vendorName = intent.getStringExtra("vendor_name")

        setupToolbar(vendorName)
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupToolbar(vendorName: String?) {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            title = vendorName?.let { "$it - Orders" } ?: "Purchase Orders"
        }
    }

    private fun setupRecyclerView() {
        orderAdapter = PurchaseOrderAdapter { order, action ->
            when (action) {
                "view" -> viewOrderDetails(order)
                "edit" -> editOrder(order)
                "delete" -> deleteOrder(order)
                "status" -> updateOrderStatus(order)
            }
        }
        
        binding.recyclerViewOrders.apply {
            layoutManager = LinearLayoutManager(this@PurchaseOrderActivity)
            adapter = orderAdapter
        }
    }

    private fun setupClickListeners() {
        binding.fabAddOrder.setOnClickListener {
            val intent = Intent(this, AddPurchaseOrderActivity::class.java)
            filterVendorId?.let { vendorId ->
                intent.putExtra("vendor_id", vendorId)
            }
            startActivity(intent)
        }

        binding.chipPending.setOnClickListener {
            filterByStatus(OrderStatus.PENDING)
        }

        binding.chipConfirmed.setOnClickListener {
            filterByStatus(OrderStatus.CONFIRMED)
        }

        binding.chipProcessing.setOnClickListener {
            filterByStatus(OrderStatus.PROCESSING)
        }

        binding.chipShipped.setOnClickListener {
            filterByStatus(OrderStatus.SHIPPED)
        }

        binding.chipDelivered.setOnClickListener {
            filterByStatus(OrderStatus.DELIVERED)
        }

        binding.chipAll.setOnClickListener {
            clearFilters()
        }
    }

    private fun observeViewModel() {
        viewModel.purchaseOrders.observe(this) { orders ->
            val filteredOrders = filterOrders(orders)
            orderAdapter.submitList(filteredOrders)
            updateEmptyState(filteredOrders.isEmpty())
        }

        viewModel.orderSearchResults.observe(this) { results ->
            orderAdapter.submitList(results)
            updateEmptyState(results.isEmpty())
        }

        viewModel.operationResult.observe(this) { success ->
            if (success) {
                showToast("Operation completed successfully")
            } else {
                showToast("Operation failed")
            }
            viewModel.clearOperationResult()
        }

        // Load specific vendor orders if vendor is selected
        filterVendorId?.let { vendorId ->
            viewModel.getOrdersByVendor(vendorId).observe(this) { orders ->
                orderAdapter.submitList(orders)
                updateEmptyState(orders.isEmpty())
            }
        }
    }

    private fun filterOrders(orders: List<PurchaseOrder>): List<PurchaseOrder> {
        var filtered = orders

        // Filter by vendor if specified
        filterVendorId?.let { vendorId ->
            filtered = filtered.filter { it.vendorId == vendorId }
        }

        // Filter by status if specified
        filterStatus?.let { status ->
            filtered = filtered.filter { it.status == status }
        }

        return filtered
    }

    private fun filterByStatus(status: OrderStatus) {
        filterStatus = status
        viewModel.purchaseOrders.value?.let { orders ->
            orderAdapter.submitList(filterOrders(orders))
        }
    }

    private fun clearFilters() {
        filterStatus = null
        viewModel.purchaseOrders.value?.let { orders ->
            val filtered = if (filterVendorId != null) {
                orders.filter { it.vendorId == filterVendorId }
            } else orders
            orderAdapter.submitList(filtered)
        }
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        binding.textViewEmptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.recyclerViewOrders.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    private fun viewOrderDetails(order: PurchaseOrder) {
        val intent = Intent(this, PurchaseOrderDetailActivity::class.java)
        intent.putExtra("order_id", order.id)
        startActivity(intent)
    }

    private fun editOrder(order: PurchaseOrder) {
        val intent = Intent(this, AddPurchaseOrderActivity::class.java)
        intent.putExtra("order_id", order.id)
        startActivity(intent)
    }

    private fun deleteOrder(order: PurchaseOrder) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Delete Purchase Order")
            .setMessage("Are you sure you want to delete order ${order.orderNumber}?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deletePurchaseOrder(order.id)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateOrderStatus(order: PurchaseOrder) {
        val statuses = OrderStatus.values()
        val statusNames = statuses.map { it.displayName }.toTypedArray()
        
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Update Order Status")
            .setItems(statusNames) { _, which ->
                val newStatus = statuses[which]
                val updatedOrder = order.copy(status = newStatus)
                viewModel.updatePurchaseOrder(updatedOrder)
            }
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_purchase_order, menu)
        
        val searchItem = menu?.findItem(R.id.action_search)
        val searchView = searchItem?.actionView as? SearchView
        
        searchView?.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let { viewModel.searchPurchaseOrders(it) }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                newText?.let { viewModel.searchPurchaseOrders(it) }
                return true
            }
        })
        
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            R.id.action_pending_orders -> {
                viewModel.getPendingOrders().observe(this) { orders ->
                    orderAdapter.submitList(orders)
                }
                true
            }
            R.id.action_overdue_orders -> {
                viewModel.getOverdueOrders().observe(this) { orders ->
                    orderAdapter.submitList(orders)
                }
                true
            }
            R.id.action_refresh -> {
                // Refresh data
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showToast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }
}

package com.smartdrug.inventory.activities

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
import com.smartdrug.inventory.adapters.VendorAdapter
import com.smartdrug.inventory.databinding.ActivityVendorManagementBinding
import com.smartdrug.inventory.models.Vendor
import com.smartdrug.inventory.viewmodels.VendorViewModel

class VendorManagementActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVendorManagementBinding
    private val viewModel: VendorViewModel by viewModels()
    private lateinit var vendorAdapter: VendorAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVendorManagementBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            title = "Vendor Management"
        }
    }

    private fun setupRecyclerView() {
        vendorAdapter = VendorAdapter { vendor, action ->
            when (action) {
                "view" -> viewVendorDetails(vendor)
                "edit" -> editVendor(vendor)
                "delete" -> deleteVendor(vendor)
                "orders" -> viewVendorOrders(vendor)
            }
        }
        
        binding.recyclerViewVendors.apply {
            layoutManager = LinearLayoutManager(this@VendorManagementActivity)
            adapter = vendorAdapter
        }
    }

    private fun setupClickListeners() {
        binding.fabAddVendor.setOnClickListener {
            startActivity(Intent(this, AddVendorActivity::class.java))
        }

        binding.cardPurchaseOrders.setOnClickListener {
            startActivity(Intent(this, PurchaseOrderActivity::class.java))
        }

        binding.cardVendorStats.setOnClickListener {
            // Show vendor statistics or navigate to stats view
            viewModel.loadVendorStats()
        }
    }

    private fun observeViewModel() {
        viewModel.vendors.observe(this) { vendors ->
            vendorAdapter.submitList(vendors)
            binding.textViewEmptyState.visibility = if (vendors.isEmpty()) View.VISIBLE else View.GONE
            binding.recyclerViewVendors.visibility = if (vendors.isEmpty()) View.GONE else View.VISIBLE
        }

        viewModel.vendorSearchResults.observe(this) { results ->
            vendorAdapter.submitList(results)
        }

        viewModel.operationResult.observe(this) { success ->
            if (success) {
                showToast("Operation completed successfully")
            } else {
                showToast("Operation failed")
            }
            viewModel.clearOperationResult()
        }

        viewModel.vendorStats.observe(this) { stats ->
            updateStatsCards(stats)
        }
    }

    private fun updateStatsCards(stats: com.smartdrug.inventory.repository.VendorStats) {
        binding.textViewTotalVendors.text = stats.totalVendors.toString()
        binding.textViewActiveVendors.text = stats.activeVendors.toString()
        binding.textViewPendingOrders.text = stats.pendingOrders.toString()
        binding.textViewTotalValue.text = String.format("%.2f", stats.totalOrderValue)
    }

    private fun viewVendorDetails(vendor: Vendor) {
        val intent = Intent(this, VendorDetailActivity::class.java)
        intent.putExtra("vendor_id", vendor.id)
        startActivity(intent)
    }

    private fun editVendor(vendor: Vendor) {
        val intent = Intent(this, AddVendorActivity::class.java)
        intent.putExtra("vendor_id", vendor.id)
        startActivity(intent)
    }

    private fun deleteVendor(vendor: Vendor) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Delete Vendor")
            .setMessage("Are you sure you want to delete ${vendor.name}? This will also delete all associated purchase orders.")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteVendor(vendor.id)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun viewVendorOrders(vendor: Vendor) {
        val intent = Intent(this, PurchaseOrderActivity::class.java)
        intent.putExtra("vendor_id", vendor.id)
        intent.putExtra("vendor_name", vendor.name)
        startActivity(intent)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_vendor_management, menu)
        
        val searchItem = menu?.findItem(R.id.action_search)
        val searchView = searchItem?.actionView as? SearchView
        
        searchView?.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let { viewModel.searchVendors(it) }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                newText?.let { viewModel.searchVendors(it) }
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
            R.id.action_filter_active -> {
                viewModel.getActiveVendors().observe(this) { vendors ->
                    vendorAdapter.submitList(vendors)
                }
                true
            }
            R.id.action_filter_preferred -> {
                viewModel.getPreferredVendors().observe(this) { vendors ->
                    vendorAdapter.submitList(vendors)
                }
                true
            }
            R.id.action_refresh -> {
                viewModel.loadVendorStats()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showToast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }
}

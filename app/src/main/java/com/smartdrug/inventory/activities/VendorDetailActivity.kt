package com.smartdrug.inventory.activities

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.smartdrug.inventory.R
import com.smartdrug.inventory.databinding.ActivityVendorDetailBinding
import com.smartdrug.inventory.viewmodels.VendorViewModel

class VendorDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVendorDetailBinding
    private val viewModel: VendorViewModel by viewModels()
    private var vendorId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVendorDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        vendorId = intent.getStringExtra("vendor_id")
        
        setupToolbar()
        setupClickListeners()
        observeViewModel()

        vendorId?.let { id ->
            viewModel.getVendorById(id).observe(this) { vendor ->
                vendor?.let { populateVendorDetails(it) }
            }
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            title = "Vendor Details"
        }
    }

    private fun setupClickListeners() {
        binding.buttonEditVendor.setOnClickListener {
            val intent = Intent(this, AddVendorActivity::class.java)
            intent.putExtra("vendor_id", vendorId)
            startActivity(intent)
        }

        binding.buttonViewOrders.setOnClickListener {
            val intent = Intent(this, PurchaseOrderActivity::class.java)
            intent.putExtra("vendor_id", vendorId)
            startActivity(intent)
        }

        binding.buttonCreateOrder.setOnClickListener {
            val intent = Intent(this, AddPurchaseOrderActivity::class.java)
            intent.putExtra("vendor_id", vendorId)
            startActivity(intent)
        }
    }

    private fun observeViewModel() {
        viewModel.getOrdersByVendor(vendorId ?: "").observe(this) { orders ->
            binding.textViewTotalOrders.text = "${orders.size} orders"
            binding.textViewTotalValue.text = String.format("₹%.2f", orders.sumOf { it.totalAmount })
        }
    }

    private fun populateVendorDetails(vendor: com.smartdrug.inventory.models.Vendor) {
        binding.textViewVendorName.text = vendor.name
        binding.textViewContactPerson.text = vendor.contactPerson
        binding.textViewEmail.text = vendor.email
        binding.textViewPhone.text = vendor.phone
        binding.textViewAddress.text = vendor.getFullAddress()
        binding.textViewTaxId.text = vendor.taxId
        binding.textViewLicenseNumber.text = vendor.licenseNumber
        binding.textViewPaymentTerms.text = vendor.paymentTerms
        binding.textViewNotes.text = vendor.notes
        
        binding.ratingBar.rating = vendor.rating
        binding.textViewRating.text = String.format("%.1f", vendor.rating)
        
        binding.textViewStatus.text = if (vendor.isActive) "Active" else "Inactive"
        binding.textViewTotalOrders.text = "${vendor.totalOrders} orders"
        
        if (vendor.isPreferredVendor()) {
            binding.badgePreferred.visibility = android.view.View.VISIBLE
        } else {
            binding.badgePreferred.visibility = android.view.View.GONE
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_vendor_detail, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            R.id.action_edit -> {
                val intent = Intent(this, AddVendorActivity::class.java)
                intent.putExtra("vendor_id", vendorId)
                startActivity(intent)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}

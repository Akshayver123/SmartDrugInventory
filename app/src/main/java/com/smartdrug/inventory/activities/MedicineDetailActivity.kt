package com.smartdrug.inventory.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.smartdrug.inventory.R
import com.smartdrug.inventory.databinding.ActivityMedicineDetailBinding
import com.smartdrug.inventory.models.Medicine
import com.smartdrug.inventory.viewmodels.MedicineViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

class MedicineDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMedicineDetailBinding
    private val viewModel: MedicineViewModel by viewModels()
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    companion object {
        const val EXTRA_MEDICINE_ID = "medicine_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMedicineDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val medicineId = intent.getStringExtra(EXTRA_MEDICINE_ID)
        if (medicineId == null) { finish(); return }

        setupToolbar()
        observeMedicine(medicineId)

        binding.btnEdit.setOnClickListener {
            val intent = Intent(this, AddMedicineActivity::class.java)
            intent.putExtra(AddMedicineActivity.EXTRA_MEDICINE_ID, medicineId)
            startActivity(intent)
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Medicine Detail"
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }
    }

    private fun observeMedicine(id: String) {
        viewModel.getMedicineById(id).observe(this) { medicine ->
            medicine ?: return@observe
            bindMedicine(medicine)
        }
    }

    private fun bindMedicine(m: Medicine) {
        supportActionBar?.title = m.name

        // Status banner
        val days = m.daysUntilExpiry()
        val (icon, message, bgColor) = when {
            m.isExpired()          -> Triple("🔴", "This medicine has EXPIRED", R.color.red_light)
            days <= 7              -> Triple("🔴", "Expires in $days days — Critical!", R.color.red_light)
            m.isExpiringSoon(30)   -> Triple("🟡", "Expiring in $days days", R.color.amber_light)
            m.isLowStock()         -> Triple("🟡", "Low stock — only ${m.quantity} units left", R.color.amber_light)
            else                   -> Triple("🟢", "In Stock — Good Condition", R.color.green_light)
        }
        binding.tvStatusIcon.text = icon
        binding.tvStatusMessage.text = message
        binding.statusBanner.setBackgroundColor(ContextCompat.getColor(this, bgColor))

        val statusText = m.getStatusText()
        binding.tvStatusPill.text = statusText
        val (pillBg, pillText) = when {
            m.isExpired() || days <= 7  -> Pair(R.color.red_light, R.color.red_dark)
            m.isExpiringSoon(30)
                || m.isLowStock()       -> Pair(R.color.amber_light, R.color.amber_dark)
            else                         -> Pair(R.color.green_light, R.color.green_dark)
        }
        binding.tvStatusPill.backgroundTintList = ContextCompat.getColorStateList(this, pillBg)
        binding.tvStatusPill.setTextColor(ContextCompat.getColor(this, pillText))

        // Basic info rows — using the included include_detail_row views
        setRow(binding.rowName.root,         "Medicine Name",  m.name)
        setRow(binding.rowGeneric.root,      "Generic Name",   m.genericName.ifEmpty { "—" })
        setRow(binding.rowBatch.root,        "Batch Number",   m.batchNumber)
        setRow(binding.rowCategory.root,     "Category",       m.category.ifEmpty { "—" })
        setRow(binding.rowManufacturer.root, "Manufacturer",   m.manufacturer.ifEmpty { "—" })
        setRow(binding.rowSupplier.root,     "Supplier",       m.supplier.ifEmpty { "—" })

        // Stock & pricing
        setRow(binding.rowQuantity.root,  "Quantity",       "${m.quantity} units")
        setRow(binding.rowMinStock.root,  "Min Stock Alert","${m.minimumStock} units")
        setRow(binding.rowUnitPrice.root, "Unit Price",     currencyFormat.format(m.unitPrice))
        setRow(binding.rowMrp.root,       "MRP",            currencyFormat.format(m.mrp))
        setRow(binding.rowTotalValue.root,"Total Value",    currencyFormat.format(m.totalValue()))

        // Dates
        setRow(binding.rowExpiry.root,   "Expiry Date",     m.expiryDate?.let { dateFormat.format(it) } ?: "—")
        setRow(binding.rowManufDate.root,"Manufacture Date",m.manufactureDate?.let { dateFormat.format(it) } ?: "—")
        setRow(binding.rowLocation.root, "Storage Location",m.location.ifEmpty { "—" })
    }

    /**
     * Sets label and value on an included include_detail_row view.
     * Each included layout has tvLabel and tvValue inside a LinearLayout root.
     */
    private fun setRow(rowView: View, label: String, value: String) {
        rowView.findViewById<android.widget.TextView>(R.id.tvLabel).text = label
        rowView.findViewById<android.widget.TextView>(R.id.tvValue).text = value
    }
}

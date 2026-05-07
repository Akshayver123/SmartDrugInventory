package com.smartdrug.inventory.activities

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.smartdrug.inventory.databinding.ActivityAddVendorBinding
import com.smartdrug.inventory.models.Vendor
import com.smartdrug.inventory.viewmodels.VendorViewModel

class AddVendorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddVendorBinding
    private val viewModel: VendorViewModel by viewModels()
    private var editVendorId: String? = null
    private var currentVendor: Vendor? = null

    companion object {
        const val EXTRA_VENDOR_ID = "vendor_id"
        val PAYMENT_TERMS = arrayOf(
            "Net 30", "Net 60", "Net 90", "COD", "Advance Payment", "Other"
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddVendorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        editVendorId = intent.getStringExtra(EXTRA_VENDOR_ID)
        setupToolbar()
        setupPaymentTermsDropdown()
        setupClickListeners()
        observeViewModel()

        if (editVendorId != null) {
            loadVendorData()
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            title = if (editVendorId != null) "Edit Vendor" else "Add Vendor"
        }
    }

    private fun setupPaymentTermsDropdown() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, PAYMENT_TERMS)
        binding.autoCompleteTextViewPaymentTerms.setAdapter(adapter)
    }

    private fun setupClickListeners() {
        binding.buttonSave.setOnClickListener {
            saveVendor()
        }

        binding.switchVendorStatus.setOnCheckedChangeListener { _, isChecked ->
            binding.textViewStatus.text = if (isChecked) "Active" else "Inactive"
        }
    }

    private fun loadVendorData() {
        viewModel.getVendorById(editVendorId!!).observe(this) { vendor ->
            vendor?.let {
                currentVendor = it
                populateFields(it)
            }
        }
    }

    private fun populateFields(vendor: Vendor) {
        binding.editTextVendorName.setText(vendor.name)
        binding.editTextContactPerson.setText(vendor.contactPerson)
        binding.editTextEmail.setText(vendor.email)
        binding.editTextPhone.setText(vendor.phone)
        binding.editTextAddress.setText(vendor.address)
        binding.editTextCity.setText(vendor.city)
        binding.editTextState.setText(vendor.state)
        binding.editTextPostalCode.setText(vendor.postalCode)
        binding.editTextCountry.setText(vendor.country)
        binding.editTextTaxId.setText(vendor.taxId)
        binding.editTextLicenseNumber.setText(vendor.licenseNumber)
        binding.autoCompleteTextViewPaymentTerms.setText(vendor.paymentTerms, false)
        binding.editTextNotes.setText(vendor.notes)
        binding.switchVendorStatus.isChecked = vendor.isActive
        binding.ratingBarVendor.rating = vendor.rating
    }

    private fun saveVendor() {
        if (!validateInputs()) {
            return
        }

        val name = binding.editTextVendorName.text.toString().trim()
        val contactPerson = binding.editTextContactPerson.text.toString().trim()
        val email = binding.editTextEmail.text.toString().trim()
        val phone = binding.editTextPhone.text.toString().trim()
        val address = binding.editTextAddress.text.toString().trim()
        val city = binding.editTextCity.text.toString().trim()
        val state = binding.editTextState.text.toString().trim()
        val postalCode = binding.editTextPostalCode.text.toString().trim()
        val country = binding.editTextCountry.text.toString().trim()
        val taxId = binding.editTextTaxId.text.toString().trim()
        val licenseNumber = binding.editTextLicenseNumber.text.toString().trim()
        val paymentTerms = binding.autoCompleteTextViewPaymentTerms.text.toString().trim()
        val notes = binding.editTextNotes.text.toString().trim()
        val isActive = binding.switchVendorStatus.isChecked
        val rating = binding.ratingBarVendor.rating

        val vendor = if (editVendorId != null && currentVendor != null) {
            currentVendor!!.copy(
                name = name,
                contactPerson = contactPerson,
                email = email,
                phone = phone,
                address = address,
                city = city,
                state = state,
                postalCode = postalCode,
                country = country,
                taxId = taxId,
                licenseNumber = licenseNumber,
                paymentTerms = paymentTerms,
                notes = notes,
                isActive = isActive,
                rating = rating
            )
        } else {
            Vendor(
                id = editVendorId ?: "",
                name = name,
                contactPerson = contactPerson,
                email = email,
                phone = phone,
                address = address,
                city = city,
                state = state,
                postalCode = postalCode,
                country = country,
                taxId = taxId,
                licenseNumber = licenseNumber,
                paymentTerms = paymentTerms,
                notes = notes,
                isActive = isActive,
                rating = rating,
                totalOrders = 0
            )
        }

        if (editVendorId != null) {
            viewModel.updateVendor(vendor)
        } else {
            viewModel.addVendor(vendor)
        }
    }

    private fun validateInputs(): Boolean {
        var isValid = true

        if (binding.editTextVendorName.text.toString().trim().isEmpty()) {
            binding.editTextVendorName.error = "Vendor name is required"
            isValid = false
        }

        if (binding.editTextContactPerson.text.toString().trim().isEmpty()) {
            binding.editTextContactPerson.error = "Contact person is required"
            isValid = false
        }

        if (binding.editTextPhone.text.toString().trim().isEmpty()) {
            binding.editTextPhone.error = "Phone number is required"
            isValid = false
        }

        val email = binding.editTextEmail.text.toString().trim()
        if (email.isNotEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.editTextEmail.error = "Invalid email format"
            isValid = false
        }

        val phone = binding.editTextPhone.text.toString().trim()
        if (phone.length < 10) {
            binding.editTextPhone.error = "Phone number must be at least 10 digits"
            isValid = false
        }

        return isValid
    }

    private fun observeViewModel() {
        viewModel.operationResult.observe(this) { success ->
            if (success) {
                val message = if (editVendorId != null) "Vendor updated successfully" else "Vendor added successfully"
                showToast(message)
                finish()
            } else {
                showToast("Operation failed. Please try again.")
            }
            viewModel.clearOperationResult()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}

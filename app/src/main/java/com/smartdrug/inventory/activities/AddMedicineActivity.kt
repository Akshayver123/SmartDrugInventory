package com.smartdrug.inventory.activities

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.smartdrug.inventory.R
import com.smartdrug.inventory.databinding.ActivityAddMedicineBinding
import com.smartdrug.inventory.models.Medicine
import com.smartdrug.inventory.viewmodels.MedicineViewModel
import java.text.SimpleDateFormat
import java.util.*

class AddMedicineActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddMedicineBinding
    private val viewModel: MedicineViewModel by viewModels()

    private var selectedExpiryDate: Date? = null
    private var selectedManufactureDate: Date? = null
    private var editMedicineId: String? = null

    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    companion object {
        const val EXTRA_MEDICINE_ID = "medicine_id"
        val CATEGORIES = arrayOf(
            "Antibiotic", "Analgesic / Pain Relief", "Antidiabetic",
            "Antihypertensive", "Antacid / GI", "Antihistamine",
            "Vitamin / Supplement", "Cardiovascular", "Antifungal",
            "Antiseptic", "Ayurvedic", "Other"
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddMedicineBinding.inflate(layoutInflater)
        setContentView(binding.root)

        editMedicineId = intent.getStringExtra(EXTRA_MEDICINE_ID)
        setupToolbar()
        setupCategoryDropdown()
        setupDatePickers()
        setupClickListeners()
        observeViewModel()

        if (editMedicineId != null) {
            loadMedicineForEdit(editMedicineId!!)
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = if (editMedicineId != null) "Edit Medicine" else "Add Medicine"
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }
    }

    private fun setupCategoryDropdown() {
        val adapter = ArrayAdapter(this, R.layout.item_dropdown, CATEGORIES)
        binding.actvCategory.setAdapter(adapter)
    }

//    private fun setupDatePickers() {
//        binding.etExpiryDate.setOnClickListener { showDatePicker(isExpiry = true) }
//        binding.tilExpiryDate.setEndIconOnClickListener { showDatePicker(isExpiry = true) }
//
//        binding.etManufactureDate.setOnClickListener { showDatePicker(isExpiry = false) }
//        binding.tilManufactureDate.setEndIconOnClickListener { showDatePicker(isExpiry = false) }
//    }
    private fun setupDatePickers() {

        // Disable keyboard typing
        binding.etExpiryDate.keyListener = null
        binding.etManufactureDate.keyListener = null

        binding.etExpiryDate.isFocusable = false
        binding.etManufactureDate.isFocusable = false

        binding.etExpiryDate.setOnClickListener {
            showDatePicker(true)
        }

        binding.tilExpiryDate.setEndIconOnClickListener {
            showDatePicker(true)
        }

        binding.etManufactureDate.setOnClickListener {
            showDatePicker(false)
        }

        binding.tilManufactureDate.setEndIconOnClickListener {
            showDatePicker(false)
        }
    }

//    private fun showDatePicker(isExpiry: Boolean) {
//        val cal = Calendar.getInstance()
//        val dialog = DatePickerDialog(
//            this,
//            R.style.DatePickerTheme,
//            { _, year, month, day ->
//                val selected = Calendar.getInstance().apply {
//                    set(year, month, day)
//                }.time
//                if (isExpiry) {
//                    selectedExpiryDate = selected
//                    binding.etExpiryDate.setText(dateFormat.format(selected))
//                } else {
//                    selectedManufactureDate = selected
//                    binding.etManufactureDate.setText(dateFormat.format(selected))
//                }
//            },
//            cal.get(Calendar.YEAR),
//            cal.get(Calendar.MONTH),
//            cal.get(Calendar.DAY_OF_MONTH)
//        )
//        if (isExpiry) dialog.datePicker.minDate = System.currentTimeMillis()
//        dialog.show()
//    }
    private fun showDatePicker(isExpiry: Boolean) {

        val calendar = Calendar.getInstance()

        val datePickerDialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->

                val selectedCalendar = Calendar.getInstance()
                selectedCalendar.set(year, month, dayOfMonth)

                val selectedDate = selectedCalendar.time

                if (isExpiry) {
                    selectedExpiryDate = selectedDate
                    binding.etExpiryDate.setText(
                        dateFormat.format(selectedDate)
                    )
                } else {
                    selectedManufactureDate = selectedDate
                    binding.etManufactureDate.setText(
                        dateFormat.format(selectedDate)
                    )
                }
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        // Expiry date cannot be past date
        if (isExpiry) {
            datePickerDialog.datePicker.minDate =
                System.currentTimeMillis() - 1000
        }

        datePickerDialog.show()
    }

    private fun setupClickListeners() {
        binding.btnSave.setOnClickListener { saveMedicine() }
        binding.btnCancel.setOnClickListener { finish() }
    }

    private fun loadMedicineForEdit(medicineId: String) {
        viewModel.getMedicineById(medicineId).observe(this) { medicine ->
            medicine ?: return@observe
            binding.etName.setText(medicine.name)
            binding.etGenericName.setText(medicine.genericName)
            binding.etBatchNumber.setText(medicine.batchNumber)
            binding.actvCategory.setText(medicine.category, false)
            binding.etManufacturer.setText(medicine.manufacturer)
            binding.etSupplier.setText(medicine.supplier)
            binding.etQuantity.setText(medicine.quantity.toString())
            binding.etMinStock.setText(medicine.minimumStock.toString())
            binding.etUnitPrice.setText(medicine.unitPrice.toString())
            binding.etMrp.setText(medicine.mrp.toString())
            binding.etLocation.setText(medicine.location)
            binding.etDescription.setText(medicine.description)
            medicine.expiryDate?.let {
                selectedExpiryDate = it
                binding.etExpiryDate.setText(dateFormat.format(it))
            }
            medicine.manufactureDate?.let {
                selectedManufactureDate = it
                binding.etManufactureDate.setText(dateFormat.format(it))
            }
        }
    }

    private fun saveMedicine() {
        if (!validateForm()) return

        val medicine = Medicine(
            id = editMedicineId ?: "",
            name = binding.etName.text.toString().trim(),
            genericName = binding.etGenericName.text.toString().trim(),
            batchNumber = binding.etBatchNumber.text.toString().trim(),
            category = binding.actvCategory.text.toString().trim(),
            manufacturer = binding.etManufacturer.text.toString().trim(),
            supplier = binding.etSupplier.text.toString().trim(),
            quantity = binding.etQuantity.text.toString().toIntOrNull() ?: 0,
            minimumStock = binding.etMinStock.text.toString().toIntOrNull() ?: 10,
            unitPrice = binding.etUnitPrice.text.toString().toDoubleOrNull() ?: 0.0,
            mrp = binding.etMrp.text.toString().toDoubleOrNull() ?: 0.0,
            expiryDate = selectedExpiryDate,
            manufactureDate = selectedManufactureDate,
            location = binding.etLocation.text.toString().trim(),
            description = binding.etDescription.text.toString().trim()
        )

        showLoading(true)
        if (editMedicineId != null) {
            viewModel.updateMedicine(medicine)
        } else {
            viewModel.addMedicine(medicine)
        }
    }

    private fun validateForm(): Boolean {
        var isValid = true
        if (binding.etName.text.isNullOrBlank()) {
            binding.tilName.error = "Medicine name is required"
            isValid = false
        } else binding.tilName.error = null

        if (binding.etBatchNumber.text.isNullOrBlank()) {
            binding.tilBatchNumber.error = "Batch number is required"
            isValid = false
        } else binding.tilBatchNumber.error = null

        if (binding.etQuantity.text.isNullOrBlank()) {
            binding.tilQuantity.error = "Quantity is required"
            isValid = false
        } else binding.tilQuantity.error = null

        if (selectedExpiryDate == null) {
            binding.tilExpiryDate.error = "Expiry date is required"
            isValid = false
        } else binding.tilExpiryDate.error = null

        return isValid
    }

    private fun observeViewModel() {
        viewModel.operationResult.observe(this) { success ->
            showLoading(false)
            if (success) {
                val msg = if (editMedicineId != null) "Medicine updated!" else "Medicine added!"
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                setResult(RESULT_OK)
                finish()
            } else {
                Toast.makeText(this, "Operation failed. Please try again.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnSave.isEnabled = !show
    }
}

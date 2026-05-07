package com.smartdrug.inventory.fragments

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.smartdrug.inventory.activities.AddMedicineActivity
import com.smartdrug.inventory.activities.MedicineDetailActivity
import com.smartdrug.inventory.adapters.MedicineAdapter
import com.smartdrug.inventory.databinding.FragmentInventoryBinding
import com.smartdrug.inventory.models.Medicine
import com.smartdrug.inventory.viewmodels.MedicineViewModel

class InventoryFragment : Fragment() {

    private var _binding: FragmentInventoryBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MedicineViewModel by viewModels()
    private lateinit var medicineAdapter: MedicineAdapter

    private var currentFilter = "All"
    private var allMedicines = listOf<Medicine>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInventoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearch()
        setupFilters()
        setupFab()
        observeData()
    }

    private fun setupRecyclerView() {
        medicineAdapter = MedicineAdapter(
            onItemClick = { medicine ->
                val intent = Intent(requireContext(), MedicineDetailActivity::class.java)
                intent.putExtra(MedicineDetailActivity.EXTRA_MEDICINE_ID, medicine.id)
                startActivity(intent)
            },
            onEditClick = { medicine ->
                val intent = Intent(requireContext(), AddMedicineActivity::class.java)
                intent.putExtra(AddMedicineActivity.EXTRA_MEDICINE_ID, medicine.id)
                startActivity(intent)
            },
            onDeleteClick = { medicine -> confirmDelete(medicine) }
        )
        binding.rvMedicines.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = medicineAdapter
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                filterAndDisplay(s.toString())
            }
        })
    }

    private fun setupFilters() {
        val chips = listOf(
            binding.chipAll, binding.chipInStock,
            binding.chipExpiringSoon, binding.chipLowStock, binding.chipExpired
        )
        val labels = listOf("All", "In Stock", "Expiring Soon", "Low Stock", "Expired")

        chips.forEachIndexed { index, chip ->
            chip.setOnClickListener {
                currentFilter = labels[index]
                chips.forEach { c -> c.isChecked = false }
                chip.isChecked = true
                filterAndDisplay(binding.etSearch.text.toString())
            }
        }
        binding.chipAll.isChecked = true
    }

    private fun setupFab() {
        binding.fabAddMedicine.setOnClickListener {
            startActivity(Intent(requireContext(), AddMedicineActivity::class.java))
        }
    }

    private fun observeData() {
        viewModel.medicines.observe(viewLifecycleOwner) { medicines ->
            allMedicines = medicines
            filterAndDisplay(binding.etSearch.text.toString())
            binding.tvMedicineCount.text = "${medicines.size} medicines"
        }
    }

    private fun filterAndDisplay(query: String) {
        var filtered = allMedicines

        // Apply search filter
        if (query.isNotBlank()) {
            filtered = filtered.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.genericName.contains(query, ignoreCase = true) ||
                        it.batchNumber.contains(query, ignoreCase = true) ||
                        it.supplier.contains(query, ignoreCase = true)
            }
        }

        // Apply category filter
        filtered = when (currentFilter) {
            "In Stock" -> filtered.filter { !it.isLowStock() && !it.isExpired() }
            "Expiring Soon" -> filtered.filter { it.isExpiringSoon(30) && !it.isExpired() }
            "Low Stock" -> filtered.filter { it.isLowStock() }
            "Expired" -> filtered.filter { it.isExpired() }
            else -> filtered
        }

        medicineAdapter.submitList(filtered)
        binding.tvEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        binding.rvMedicines.visibility = if (filtered.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun confirmDelete(medicine: Medicine) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Medicine")
            .setMessage("Are you sure you want to delete ${medicine.name}?\nThis action cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteMedicine(medicine.id)
                Toast.makeText(requireContext(), "${medicine.name} deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

package com.smartdrug.inventory.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.smartdrug.inventory.activities.AddMedicineActivity
import com.smartdrug.inventory.activities.VendorManagementActivity
import com.smartdrug.inventory.adapters.AlertPreviewAdapter
import com.smartdrug.inventory.databinding.FragmentDashboardBinding
import com.smartdrug.inventory.models.UserProfile
import com.smartdrug.inventory.viewmodels.MedicineViewModel
import java.text.SimpleDateFormat
import java.util.*

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MedicineViewModel by viewModels()
    private lateinit var alertAdapter: AlertPreviewAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        setupRecyclerView()
        observeData()
        loadUserGreeting()
        viewModel.loadDashboardStats()
    }

    private fun setupUI() {
        val dateStr = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(Date())
        binding.tvDate.text = dateStr

        binding.btnAddMedicine.setOnClickListener {
            startActivity(Intent(requireContext(), AddMedicineActivity::class.java))
        }
        binding.btnAddStock.setOnClickListener {
            startActivity(Intent(requireContext(), AddMedicineActivity::class.java))
        }
        binding.btnAnalytics.setOnClickListener {
            // Navigate to analytics tab
            requireActivity().findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(
                com.smartdrug.inventory.R.id.bottom_navigation_view
            ).selectedItemId = com.smartdrug.inventory.R.id.analyticsFragment
        }
        binding.btnVendorManagement.setOnClickListener {
            startActivity(Intent(requireContext(), VendorManagementActivity::class.java))
        }
    }

    private fun setupRecyclerView() {
        alertAdapter = AlertPreviewAdapter { alert ->
            viewModel.dismissAlert(alert.id)
        }
        binding.rvAlerts.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = alertAdapter
        }
    }

    private fun observeData() {
        viewModel.dashboardStats.observe(viewLifecycleOwner) { stats ->
            binding.tvTotalMedicines.text = stats.totalMedicines.toString()
            binding.tvExpiringSoon.text = stats.expiringSoon.toString()
            binding.tvLowStock.text = stats.lowStock.toString()
            binding.tvActiveAlerts.text = stats.activeAlerts.toString()
        }

        viewModel.activeAlerts.observe(viewLifecycleOwner) { alerts ->
            alertAdapter.submitList(alerts.take(5)) // Show top 5 on dashboard
            binding.tvAlertCount.text = "${alerts.size} Active Alert${if (alerts.size != 1) "s" else ""}"
            binding.tvNoAlerts.visibility = if (alerts.isEmpty()) View.VISIBLE else View.GONE
            binding.rvAlerts.visibility = if (alerts.isEmpty()) View.GONE else View.VISIBLE
        }
    }

    private fun loadUserGreeting() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        FirebaseFirestore.getInstance().collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                val profile = doc.toObject(UserProfile::class.java)
                val firstName = profile?.name?.split(" ")?.firstOrNull() ?: "Doctor"
                binding.tvGreeting.text = "Hello, $firstName 👋"
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

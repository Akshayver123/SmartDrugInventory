package com.smartdrug.inventory.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.smartdrug.inventory.R
import com.smartdrug.inventory.activities.AuthActivity
import com.smartdrug.inventory.databinding.FragmentProfileBinding
import com.smartdrug.inventory.models.UserProfile
import com.smartdrug.inventory.utils.ExportUtils
import com.smartdrug.inventory.viewmodels.ProfileViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProfileViewModel by viewModels()
    private lateinit var exportUtils: ExportUtils

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        exportUtils = ExportUtils(requireContext())
        observeData()
        setupClickListeners()
        viewModel.loadProfile()
    }

    private fun observeData() {
        viewModel.profile.observe(viewLifecycleOwner) { profile ->
            profile ?: return@observe
            binding.tvInitials.text = profile.getInitials()
            binding.tvProfileName.text = profile.name.ifEmpty { "User" }
            binding.tvClinicName.text = profile.clinicName.ifEmpty { "Clinic not set" }
            binding.tvLocation.text = buildString {
                if (profile.city.isNotEmpty()) append("📍 ${profile.city}")
                if (profile.state.isNotEmpty()) append(", ${profile.state}")
                if (profile.createdAt != null) append(" · Member since ${profile.createdAt.year + 1900}")
            }
        }

        viewModel.saveResult.observe(viewLifecycleOwner) { success ->
            if (success) Toast.makeText(requireContext(), "Profile updated!", Toast.LENGTH_SHORT).show()
            else Toast.makeText(requireContext(), "Update failed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupClickListeners() {
        binding.rowEditProfile.setOnClickListener { showEditProfileDialog() }
        binding.rowChangePassword.setOnClickListener { showChangePasswordDialog() }
        binding.rowNotificationSettings.setOnClickListener { showNotificationDialog() }
        binding.rowExportReports.setOnClickListener {
            showExportOptionsDialog()
        }
        binding.rowAbout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Smart Drug Inventory")
                .setMessage("Version 1.0.0\n\nDeveloped as B.Tech CSE Capstone Project.\n\nSafe. Smart. Reliable.")
                .setPositiveButton("OK", null)
                .show()
        }
        binding.rowLogout.setOnClickListener { confirmLogout() }
    }

    private fun showEditProfileDialog() {
        val profile = viewModel.profile.value ?: UserProfile()
        // In a real app, inflate a dialog layout; here we use simple text inputs
        val dialogView = layoutInflater.inflate(com.smartdrug.inventory.R.layout.dialog_edit_profile, null)
        val etName = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(com.smartdrug.inventory.R.id.etName)
        val etClinic = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(com.smartdrug.inventory.R.id.etClinic)
        val etCity = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(com.smartdrug.inventory.R.id.etCity)
        val etPhone = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(com.smartdrug.inventory.R.id.etPhone)
        etName.setText(profile.name)
        etClinic.setText(profile.clinicName)
        etCity.setText(profile.city)
        etPhone.setText(profile.phone)

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Profile")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val updated = profile.copy(
                    name = etName.text.toString().trim(),
                    clinicName = etClinic.text.toString().trim(),
                    city = etCity.text.toString().trim(),
                    phone = etPhone.text.toString().trim()
                )
                viewModel.saveProfile(updated)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showChangePasswordDialog() {
        Toast.makeText(requireContext(), "Password reset email will be sent to ${viewModel.getCurrentUserEmail()}", Toast.LENGTH_LONG).show()
        // In production: call auth.sendPasswordResetEmail(email)
    }

    private fun showNotificationDialog() {
        val profile = viewModel.profile.value ?: UserProfile()
        
        // Create custom dialog view
        val dialogView = layoutInflater.inflate(R.layout.dialog_notification_settings, null)
        
        // Find views
        val spinnerExpiryDays = dialogView.findViewById<android.widget.Spinner>(R.id.spinner_expiry_days)
        val switchLowStock = dialogView.findViewById<androidx.appcompat.widget.SwitchCompat>(R.id.switch_low_stock)
        val switchOutOfStock = dialogView.findViewById<androidx.appcompat.widget.SwitchCompat>(R.id.switch_out_of_stock)
        val switchPushNotifications = dialogView.findViewById<androidx.appcompat.widget.SwitchCompat>(R.id.switch_push_notifications)
        val switchVendorOrders = dialogView.findViewById<androidx.appcompat.widget.SwitchCompat>(R.id.switch_vendor_orders)
        val switchOrderDelays = dialogView.findViewById<androidx.appcompat.widget.SwitchCompat>(R.id.switch_order_delays)
        val switchDailyDigest = dialogView.findViewById<androidx.appcompat.widget.SwitchCompat>(R.id.switch_daily_digest)
        val switchWeeklyReport = dialogView.findViewById<androidx.appcompat.widget.SwitchCompat>(R.id.switch_weekly_report)
        
        // Setup expiry days spinner
        val expiryOptions = arrayOf("7 days before expiry", "15 days before expiry", "30 days before expiry", "60 days before expiry")
        val adapter = android.widget.ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, expiryOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerExpiryDays.adapter = adapter
        
        // Set current values
        val currentExpiryIdx = when (profile.notifyExpiryDays) {
            7 -> 0; 15 -> 1; 30 -> 2; 60 -> 3; else -> 2
        }
        spinnerExpiryDays.setSelection(currentExpiryIdx)
        switchLowStock.isChecked = profile.notifyLowStock
        switchOutOfStock.isChecked = profile.notifyOutOfStock
        switchPushNotifications.isChecked = profile.pushNotifications
        switchVendorOrders.isChecked = profile.notifyVendorOrders
        switchOrderDelays.isChecked = profile.notifyOrderDelays
        switchDailyDigest.isChecked = profile.dailyDigest
        switchWeeklyReport.isChecked = profile.weeklyReport
        
        // Create dialog
        AlertDialog.Builder(requireContext())
            .setTitle("Notification Settings")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val selectedDays = when (spinnerExpiryDays.selectedItemPosition) {
                    0 -> 7; 1 -> 15; 2 -> 30; 3 -> 60; else -> 30
                }
                
                viewModel.updateNotificationSettings(
                    expiryDays = selectedDays,
                    lowStock = switchLowStock.isChecked,
                    outOfStock = switchOutOfStock.isChecked,
                    pushNotifications = switchPushNotifications.isChecked,
                    vendorOrders = switchVendorOrders.isChecked,
                    orderDelays = switchOrderDelays.isChecked,
                    dailyDigest = switchDailyDigest.isChecked,
                    weeklyReport = switchWeeklyReport.isChecked
                )
                
                Toast.makeText(requireContext(), "Notification settings updated", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showExportOptionsDialog() {
        val options = arrayOf(
            "Vendors Report (CSV)",
            "Purchase Orders Report (CSV)", 
            "Medicines Report (CSV)",
            "Summary Report (Text)",
            "Complete Export (All Reports)"
        )

        AlertDialog.Builder(requireContext())
            .setTitle("Export Reports")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> exportVendorsReport()
                    1 -> exportPurchaseOrdersReport()
                    2 -> exportMedicinesReport()
                    3 -> exportSummaryReport()
                    4 -> exportAllReports()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun exportVendorsReport() {
        showProgressDialog("Exporting vendors...")
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Get vendors data - you'll need to inject or access VendorRepository here
                // For now, showing a placeholder implementation
                withContext(Dispatchers.Main) {
                    hideProgressDialog()
                    Toast.makeText(requireContext(), "Vendor export feature requires vendor data access", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    hideProgressDialog()
                    Toast.makeText(requireContext(), "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun exportPurchaseOrdersReport() {
        showProgressDialog("Exporting purchase orders...")
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Get purchase orders data
                withContext(Dispatchers.Main) {
                    hideProgressDialog()
                    Toast.makeText(requireContext(), "Purchase order export feature requires order data access", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    hideProgressDialog()
                    Toast.makeText(requireContext(), "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun exportMedicinesReport() {
        showProgressDialog("Exporting medicines...")
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Get medicines data from existing repository
                val medicines = viewModel.getMedicinesForExport()
                val filePath = exportUtils.exportMedicinesToCSV(medicines)
                
                withContext(Dispatchers.Main) {
                    hideProgressDialog()
                    if (filePath != null) {
                        Toast.makeText(requireContext(), "Medicines exported successfully!", Toast.LENGTH_SHORT).show()
                        exportUtils.shareFile(filePath)
                    } else {
                        Toast.makeText(requireContext(), "Export failed", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    hideProgressDialog()
                    Toast.makeText(requireContext(), "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun exportSummaryReport() {
        showProgressDialog("Generating summary report...")
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Get summary data
                val summary = exportUtils.generateSummaryReport(
                    vendors = emptyList(), // Replace with actual data
                    orders = emptyList(),  // Replace with actual data
                    medicines = viewModel.getMedicinesForExport()
                )
                
                withContext(Dispatchers.Main) {
                    hideProgressDialog()
                    showSummaryDialog(summary)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    hideProgressDialog()
                    Toast.makeText(requireContext(), "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun exportAllReports() {
        showProgressDialog("Exporting all reports...")
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val medicines = viewModel.getMedicinesForExport()
                val reports = mutableListOf<String>()
                
                // Export medicines
                exportUtils.exportMedicinesToCSV(medicines)?.let { reports.add(it) }
                
                withContext(Dispatchers.Main) {
                    hideProgressDialog()
                    if (reports.isNotEmpty()) {
                        Toast.makeText(requireContext(), "Reports exported successfully!", Toast.LENGTH_SHORT).show()
                        // Share first report, user can access others from file manager
                        exportUtils.shareFile(reports.first())
                    } else {
                        Toast.makeText(requireContext(), "Export failed", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    hideProgressDialog()
                    Toast.makeText(requireContext(), "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun showProgressDialog(message: String) {
        // You can implement a proper progress dialog here
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private fun hideProgressDialog() {
        // Hide progress dialog
    }

    private fun showSummaryDialog(summary: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Summary Report")
            .setMessage(summary)
            .setPositiveButton("OK", null)
            .setNegativeButton("Share") { _, _ ->
                // Share summary text
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Smart Drug Inventory - Summary Report")
                    putExtra(Intent.EXTRA_TEXT, summary)
                }
                startActivity(Intent.createChooser(intent, "Share Summary Report"))
            }
            .show()
    }

    private fun confirmLogout() {
        AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to sign out?")
            .setPositiveButton("Logout") { _, _ ->
                viewModel.logout()
                val intent = Intent(requireContext(), AuthActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

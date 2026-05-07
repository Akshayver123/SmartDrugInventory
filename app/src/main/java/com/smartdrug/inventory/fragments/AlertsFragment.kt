package com.smartdrug.inventory.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.smartdrug.inventory.adapters.AlertAdapter
import com.smartdrug.inventory.databinding.FragmentAlertsBinding
import com.smartdrug.inventory.models.AlertType
import com.smartdrug.inventory.models.DrugAlert
import com.smartdrug.inventory.viewmodels.MedicineViewModel

class AlertsFragment : Fragment() {

    private var _binding: FragmentAlertsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MedicineViewModel by viewModels()
    private lateinit var alertAdapter: AlertAdapter

    private var allAlerts = listOf<DrugAlert>()
    private var currentTab = 0 // 0=All, 1=Expiry, 2=Stock

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAlertsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupTabs()
        observeData()
    }

    private fun setupRecyclerView() {
        alertAdapter = AlertAdapter { alert ->
            viewModel.dismissAlert(alert.id)
        }
        binding.rvAlerts.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = alertAdapter
        }
    }

    private fun setupTabs() {
        binding.tabAll.setOnClickListener { selectTab(0) }
        binding.tabExpiry.setOnClickListener { selectTab(1) }
        binding.tabStock.setOnClickListener { selectTab(2) }
        selectTab(0)
    }

    private fun selectTab(tab: Int) {
        currentTab = tab
        val tabs = listOf(binding.tabAll, binding.tabExpiry, binding.tabStock)
        tabs.forEachIndexed { index, tabView ->
            if (index == tab) {
                tabView.setBackgroundResource(com.smartdrug.inventory.R.drawable.bg_tab_active)
                tabView.setTextColor(resources.getColor(com.smartdrug.inventory.R.color.green_primary, null))
            } else {
                tabView.setBackgroundResource(0)
                tabView.setTextColor(resources.getColor(com.smartdrug.inventory.R.color.text_secondary, null))
            }
        }
        filterAlerts()
    }

    private fun observeData() {
        viewModel.activeAlerts.observe(viewLifecycleOwner) { alerts ->
            allAlerts = alerts
            updateSummary(alerts)
            filterAlerts()
        }
    }

    private fun updateSummary(alerts: List<DrugAlert>) {
        val critical = alerts.count { it.isCritical() }
        val warning = alerts.count { !it.isCritical() }
        binding.tvCriticalCount.text = critical.toString()
        binding.tvWarningCount.text = warning.toString()
        binding.tvTotalCount.text = alerts.size.toString()
    }

    private fun filterAlerts() {
        val filtered = when (currentTab) {
            1 -> allAlerts.filter {
                it.alertType == AlertType.EXPIRY_CRITICAL ||
                        it.alertType == AlertType.EXPIRY_WARNING
            }
            2 -> allAlerts.filter {
                it.alertType == AlertType.LOW_STOCK ||
                        it.alertType == AlertType.OUT_OF_STOCK
            }
            else -> allAlerts
        }
        alertAdapter.submitList(filtered)
        binding.tvNoAlerts.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        binding.rvAlerts.visibility = if (filtered.isEmpty()) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

package com.smartdrug.inventory.fragments

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.PercentFormatter
import com.smartdrug.inventory.databinding.FragmentAnalyticsBinding
import com.smartdrug.inventory.viewmodels.MedicineViewModel

class AnalyticsFragment : Fragment() {

    private var _binding: FragmentAnalyticsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MedicineViewModel by viewModels()

    private val chartColors = listOf(
        Color.parseColor("#2E7D32"),
        Color.parseColor("#66BB6A"),
        Color.parseColor("#F9A825"),
        Color.parseColor("#D32F2F"),
        Color.parseColor("#1565C0"),
        Color.parseColor("#7B1FA2"),
        Color.parseColor("#00838F"),
        Color.parseColor("#E65100")
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAnalyticsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupCharts()
        setupFilterChips()
        observeData()
        viewModel.loadAnalyticsData()
    }

    private fun setupCharts() {
        // Pie / Donut chart setup
        binding.pieChart.apply {
            setUsePercentValues(true)
            description.isEnabled = false
            setExtraOffsets(5f, 5f, 5f, 5f)
            dragDecelerationFrictionCoef = 0.95f
            isDrawHoleEnabled = true
            setHoleColor(Color.WHITE)
            setTransparentCircleAlpha(110)
            holeRadius = 58f
            transparentCircleRadius = 61f
            setDrawCenterText(true)
            centerText = "Categories"
            setCenterTextSize(12f)
            rotationAngle = 0f
            isRotationEnabled = true
            isHighlightPerTapEnabled = true
            legend.apply {
                verticalAlignment = Legend.LegendVerticalAlignment.BOTTOM
                horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
                orientation = Legend.LegendOrientation.HORIZONTAL
                setDrawInside(false)
                xEntrySpace = 7f
                yEntrySpace = 0f
                yOffset = 0f
            }
            setEntryLabelColor(Color.WHITE)
            setEntryLabelTextSize(12f)
        }

        // Bar chart setup
        binding.barChart.apply {
            description.isEnabled = false
            setMaxVisibleValueCount(60)
            setPinchZoom(false)
            setDrawBarShadow(false)
            setDrawValueAboveBar(true)
            legend.isEnabled = false
            axisLeft.apply {
                setLabelCount(8, false)
                setPosition(com.github.mikephil.charting.components.YAxis.YAxisLabelPosition.OUTSIDE_CHART)
                spaceTop = 15f
                axisMinimum = 0f
            }
            axisRight.isEnabled = false
            xAxis.apply {
                position = com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
            }
        }
    }

    private fun setupFilterChips() {
        binding.chipWeek.setOnClickListener { viewModel.loadAnalyticsData() }
        binding.chipMonth.setOnClickListener { viewModel.loadAnalyticsData() }
        binding.chipQuarter.setOnClickListener { viewModel.loadAnalyticsData() }
    }

    private fun observeData() {
        viewModel.analyticsData.observe(viewLifecycleOwner) { data ->
            // Pie chart data
            val pieEntries = data.categoryDistribution.entries.mapIndexed { _, entry ->
                PieEntry(entry.value.toFloat(), entry.key)
            }
            if (pieEntries.isNotEmpty()) {
                val pieDataSet = PieDataSet(pieEntries, "").apply {
                    sliceSpace = 3f
                    selectionShift = 5f
                    colors = chartColors.take(pieEntries.size)
                }
                val pieData = PieData(pieDataSet).apply {
                    setValueFormatter(PercentFormatter())
                    setValueTextSize(11f)
                    setValueTextColor(Color.WHITE)
                }
                binding.pieChart.data = pieData
                binding.pieChart.highlightValues(null)
                binding.pieChart.invalidate()
            }

            // Bar chart – mock monthly usage (would come from real transaction data)
            val barEntries = listOf(
                BarEntry(0f, 65f), BarEntry(1f, 78f), BarEntry(2f, 90f),
                BarEntry(3f, 81f), BarEntry(4f, 56f), BarEntry(5f, 70f)
            )
            val barDataSet = BarDataSet(barEntries, "Units Dispensed").apply {
                colors = listOf(
                    Color.parseColor("#A5D6A7"),
                    Color.parseColor("#A5D6A7"),
                    Color.parseColor("#A5D6A7"),
                    Color.parseColor("#A5D6A7"),
                    Color.parseColor("#A5D6A7"),
                    Color.parseColor("#2E7D32") // current month highlighted
                )
                valueTextSize = 10f
            }
            binding.barChart.data = BarData(barDataSet).apply { barWidth = 0.9f }
            binding.barChart.invalidate()

            // Insight cards
            binding.tvMostUsed.text = data.mostUsedMedicine
            binding.tvExpiredCount.text = "${data.expiredCount} items"
            binding.tvTotalValue.text = "₹${String.format("%,.0f", data.totalInventoryValue)}"
            binding.tvWastePercent.text = "${data.expiryWastePercent}%"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

package com.smartdrug.inventory.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smartdrug.inventory.R
import com.smartdrug.inventory.databinding.ItemAlertBinding
import com.smartdrug.inventory.databinding.ItemAlertPreviewBinding
import com.smartdrug.inventory.models.AlertType
import com.smartdrug.inventory.models.DrugAlert

// Full alert list adapter (Alerts tab)
class AlertAdapter(
    private val onDismiss: (DrugAlert) -> Unit
) : ListAdapter<DrugAlert, AlertAdapter.AlertViewHolder>(DiffCallback()) {

    inner class AlertViewHolder(private val binding: ItemAlertBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(alert: DrugAlert) {
            binding.tvAlertName.text = alert.medicineName
            binding.tvAlertMessage.text = alert.message

            val (iconRes, colorRes, bgColorRes) = when (alert.alertType) {
                AlertType.EXPIRY_CRITICAL, AlertType.OUT_OF_STOCK ->
                    Triple("🔴", R.color.red_primary, R.color.red_light)
                AlertType.EXPIRY_WARNING, AlertType.LOW_STOCK ->
                    Triple("🟡", R.color.amber_primary, R.color.amber_light)
            }
            binding.tvAlertIcon.text = iconRes
            binding.viewAlertBar.setBackgroundColor(
                ContextCompat.getColor(binding.root.context, colorRes)
            )
            binding.tvAlertDays.text = when (alert.alertType) {
                AlertType.EXPIRY_CRITICAL, AlertType.EXPIRY_WARNING ->
                    if (alert.daysUntilExpiry < 0) "Expired"
                    else "${alert.daysUntilExpiry}d left"
                AlertType.OUT_OF_STOCK -> "0 units"
                AlertType.LOW_STOCK -> "${alert.currentStock} units"
            }

            val (bgColor, textColor) = when (alert.alertType) {
                AlertType.EXPIRY_CRITICAL, AlertType.OUT_OF_STOCK ->
                    Pair(R.color.red_light, R.color.red_dark)
                else -> Pair(R.color.amber_light, R.color.amber_dark)
            }
            binding.tvAlertDays.backgroundTintList =
                ContextCompat.getColorStateList(binding.root.context, bgColor)
            binding.tvAlertDays.setTextColor(
                ContextCompat.getColor(binding.root.context, textColor)
            )

            binding.btnDismiss.setOnClickListener { onDismiss(alert) }
            binding.btnRestock.setOnClickListener {
                // Would navigate to add stock screen
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = AlertViewHolder(
        ItemAlertBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: AlertViewHolder, position: Int) = holder.bind(getItem(position))

    class DiffCallback : DiffUtil.ItemCallback<DrugAlert>() {
        override fun areItemsTheSame(o: DrugAlert, n: DrugAlert) = o.id == n.id
        override fun areContentsTheSame(o: DrugAlert, n: DrugAlert) = o == n
    }
}

// Compact preview adapter for Dashboard
class AlertPreviewAdapter(
    private val onDismiss: (DrugAlert) -> Unit
) : ListAdapter<DrugAlert, AlertPreviewAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val binding: ItemAlertPreviewBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(alert: DrugAlert) {
            val icon = if (alert.isCritical()) "🔴" else "🟡"
            binding.tvPreviewText.text = "$icon ${alert.medicineName}"
            binding.tvPreviewSub.text = alert.message
            val barColor = if (alert.isCritical()) R.color.red_primary else R.color.amber_primary
            binding.viewPreviewBar.setBackgroundColor(
                ContextCompat.getColor(binding.root.context, barColor)
            )
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemAlertPreviewBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    class DiffCallback : DiffUtil.ItemCallback<DrugAlert>() {
        override fun areItemsTheSame(o: DrugAlert, n: DrugAlert) = o.id == n.id
        override fun areContentsTheSame(o: DrugAlert, n: DrugAlert) = o == n
    }
}

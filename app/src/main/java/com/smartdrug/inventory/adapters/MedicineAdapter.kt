package com.smartdrug.inventory.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smartdrug.inventory.R
import com.smartdrug.inventory.databinding.ItemMedicineBinding
import com.smartdrug.inventory.models.Medicine
import java.text.SimpleDateFormat
import java.util.*

class MedicineAdapter(
    private val onItemClick: (Medicine) -> Unit,
    private val onEditClick: (Medicine) -> Unit,
    private val onDeleteClick: (Medicine) -> Unit
) : ListAdapter<Medicine, MedicineAdapter.MedicineViewHolder>(DiffCallback()) {

    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    inner class MedicineViewHolder(private val binding: ItemMedicineBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(medicine: Medicine) {
            binding.tvMedicineName.text = medicine.name
            binding.tvGenericName.text = medicine.genericName.ifEmpty { medicine.category }
            binding.tvBatch.text = "Batch: ${medicine.batchNumber}"
            binding.tvQuantity.text = "${medicine.quantity} units"
            binding.tvExpiry.text = medicine.expiryDate?.let {
                "Exp: ${dateFormat.format(it)}"
            } ?: "No expiry date"

            // Status pill
            val status = medicine.getStatusText()
            binding.tvStatus.text = status
            val (bgColor, textColor) = when {
                medicine.isExpired() -> Pair(R.color.red_light, R.color.red_dark)
                medicine.isExpiringSoon(7) -> Pair(R.color.red_light, R.color.red_dark)
                medicine.isExpiringSoon(30) -> Pair(R.color.amber_light, R.color.amber_dark)
                medicine.isLowStock() -> Pair(R.color.amber_light, R.color.amber_dark)
                else -> Pair(R.color.green_light, R.color.green_dark)
            }
            binding.tvStatus.backgroundTintList =
                ContextCompat.getColorStateList(binding.root.context, bgColor)
            binding.tvStatus.setTextColor(
                ContextCompat.getColor(binding.root.context, textColor)
            )

            // Left accent bar
            val accentColor = when {
                medicine.isExpired() || medicine.isExpiringSoon(7) -> R.color.red_primary
                medicine.isExpiringSoon(30) || medicine.isLowStock() -> R.color.amber_primary
                else -> R.color.green_primary
            }
            binding.viewAccent.setBackgroundColor(
                ContextCompat.getColor(binding.root.context, accentColor)
            )

            binding.root.setOnClickListener { onItemClick(medicine) }
            binding.btnEdit.setOnClickListener { onEditClick(medicine) }
            binding.btnDelete.setOnClickListener { onDeleteClick(medicine) }

            // Days indicator
            val days = medicine.daysUntilExpiry()
            binding.tvDaysLeft.apply {
                visibility = if (days <= 30) View.VISIBLE else View.GONE
                text = when {
                    days < 0 -> "EXPIRED"
                    days == 0L -> "Expires TODAY"
                    else -> "$days days left"
                }
                setTextColor(ContextCompat.getColor(
                    context,
                    if (days <= 7) R.color.red_primary else R.color.amber_primary
                ))
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MedicineViewHolder {
        val binding = ItemMedicineBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MedicineViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MedicineViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DiffCallback : DiffUtil.ItemCallback<Medicine>() {
        override fun areItemsTheSame(oldItem: Medicine, newItem: Medicine) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Medicine, newItem: Medicine) = oldItem == newItem
    }
}

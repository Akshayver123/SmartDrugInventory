package com.smartdrug.inventory.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smartdrug.inventory.R
import com.smartdrug.inventory.databinding.ItemVendorBinding
import com.smartdrug.inventory.models.Vendor

class VendorAdapter(
    private val onVendorAction: (Vendor, String) -> Unit
) : ListAdapter<Vendor, VendorAdapter.VendorViewHolder>(DiffCallback()) {

    inner class VendorViewHolder(private val binding: ItemVendorBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(vendor: Vendor) {
            binding.tvVendorName.text = vendor.name
            binding.tvContactPerson.text = vendor.contactPerson
            
            // Contact info
            val contactInfo = mutableListOf<String>()
            if (vendor.email.isNotEmpty()) contactInfo.add(vendor.email)
            if (vendor.phone.isNotEmpty()) contactInfo.add(vendor.phone)
            binding.tvContactInfo.text = contactInfo.joinToString(" • ")

            // Address
            val address = vendor.getFullAddress()
            binding.tvAddress.text = if (address.isNotEmpty()) address else "No address provided"

            // Status
            binding.tvStatus.text = if (vendor.isActive) "Active" else "Inactive"
            val statusColor = if (vendor.isActive) R.color.green_primary else R.color.text_hint
            binding.tvStatus.setTextColor(ContextCompat.getColor(binding.root.context, statusColor))

            // Rating
            binding.ratingBar.rating = vendor.rating
            binding.tvRating.text = String.format("%.1f", vendor.rating)

            // Stats
            binding.tvTotalOrders.text = "${vendor.totalOrders} orders"
            
            // Preferred badge
            if (vendor.isPreferredVendor()) {
                binding.badgePreferred.visibility = View.VISIBLE
            } else {
                binding.badgePreferred.visibility = View.GONE
            }

            // Click listeners
            binding.root.setOnClickListener {
                onVendorAction(vendor, "view")
            }

            binding.btnEdit.setOnClickListener {
                onVendorAction(vendor, "edit")
            }

            binding.btnDelete.setOnClickListener {
                onVendorAction(vendor, "delete")
            }

            binding.btnOrders.setOnClickListener {
                onVendorAction(vendor, "orders")
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VendorViewHolder {
        val binding = ItemVendorBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VendorViewHolder(binding)
    }

    override fun onBindViewHolder(holder: VendorViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DiffCallback : DiffUtil.ItemCallback<Vendor>() {
        override fun areItemsTheSame(oldItem: Vendor, newItem: Vendor): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Vendor, newItem: Vendor): Boolean {
            return oldItem == newItem
        }
    }
}

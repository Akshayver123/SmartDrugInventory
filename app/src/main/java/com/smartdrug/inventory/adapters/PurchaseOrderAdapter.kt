package com.smartdrug.inventory.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smartdrug.inventory.R
import com.smartdrug.inventory.databinding.ItemPurchaseOrderBinding
import com.smartdrug.inventory.models.OrderStatus
import com.smartdrug.inventory.models.PaymentStatus
import com.smartdrug.inventory.models.PurchaseOrder
import java.text.SimpleDateFormat
import java.util.*

class PurchaseOrderAdapter(
    private val onOrderAction: (PurchaseOrder, String) -> Unit
) : ListAdapter<PurchaseOrder, PurchaseOrderAdapter.OrderViewHolder>(DiffCallback()) {

    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    inner class OrderViewHolder(private val binding: ItemPurchaseOrderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(order: PurchaseOrder) {
            binding.tvOrderNumber.text = order.orderNumber
            binding.tvVendorName.text = order.vendorName
            
            // Order date
            binding.tvOrderDate.text = order.orderDate?.let {
                "Ordered: ${dateFormat.format(it)}"
            } ?: "No date"

            // Expected delivery
            binding.tvExpectedDelivery.text = order.expectedDeliveryDate?.let {
                "Expected: ${dateFormat.format(it)}"
            } ?: "No delivery date"

            // Status
            binding.tvStatus.text = order.getFormattedStatus()
            val statusColor = when (order.status) {
                OrderStatus.PENDING -> R.color.amber_dark
                OrderStatus.CONFIRMED -> R.color.blue_primary
                OrderStatus.PROCESSING -> R.color.blue_primary
                OrderStatus.SHIPPED -> R.color.purple_primary
                OrderStatus.DELIVERED -> R.color.green_primary
                OrderStatus.CANCELLED -> R.color.red_dark
            }
            binding.tvStatus.setTextColor(ContextCompat.getColor(binding.root.context, statusColor))

            // Payment status
            binding.tvPaymentStatus.text = order.getFormattedPaymentStatus()
            val paymentColor = when (order.paymentStatus) {
                PaymentStatus.PAID -> R.color.green_primary
                PaymentStatus.PARTIAL -> R.color.amber_dark
                PaymentStatus.PENDING -> R.color.text_hint
                PaymentStatus.OVERDUE -> R.color.red_dark
                PaymentStatus.CANCELLED -> R.color.red_dark
            }
            binding.tvPaymentStatus.setTextColor(ContextCompat.getColor(binding.root.context, paymentColor))

            // Total amount
            binding.tvTotalAmount.text = String.format("₹%.2f", order.totalAmount)

            // Items count
            binding.tvItemsCount.text = "${order.items.size} items"

            // Overdue indicator
            if (order.isOverdue()) {
                binding.indicatorOverdue.visibility = View.VISIBLE
            } else {
                binding.indicatorOverdue.visibility = View.GONE
            }

            // Click listeners
            binding.root.setOnClickListener {
                onOrderAction(order, "view")
            }

            binding.btnEdit.setOnClickListener {
                onOrderAction(order, "edit")
            }

            binding.btnDelete.setOnClickListener {
                onOrderAction(order, "delete")
            }

            binding.btnStatus.setOnClickListener {
                onOrderAction(order, "status")
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemPurchaseOrderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return OrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DiffCallback : DiffUtil.ItemCallback<PurchaseOrder>() {
        override fun areItemsTheSame(oldItem: PurchaseOrder, newItem: PurchaseOrder): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: PurchaseOrder, newItem: PurchaseOrder): Boolean {
            return oldItem == newItem
        }
    }
}

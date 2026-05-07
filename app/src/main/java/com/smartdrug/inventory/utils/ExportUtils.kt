package com.smartdrug.inventory.utils

import android.content.Context
import android.content.Intent
import android.os.Environment
import android.widget.Toast
import androidx.core.content.FileProvider
import com.smartdrug.inventory.models.PurchaseOrder
import com.smartdrug.inventory.models.Vendor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

class ExportUtils(private val context: Context) {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val dateTimeFormat = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault())

    suspend fun exportVendorsToCSV(vendors: List<Vendor>): String? = withContext(Dispatchers.IO) {
        try {
            val fileName = "vendors_export_${dateTimeFormat.format(Date())}.csv"
            val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)
            
            FileWriter(file).use { writer ->
                // Write header
                writer.appendLine("Vendor Name,Contact Person,Email,Phone,Address,City,State,Postal Code,Country,Tax ID,License Number,Payment Terms,Status,Rating,Total Orders,Created At,Updated At")
                
                // Write data
                vendors.forEach { vendor ->
                    val row = listOf(
                        escapeCsv(vendor.name),
                        escapeCsv(vendor.contactPerson),
                        escapeCsv(vendor.email),
                        escapeCsv(vendor.phone),
                        escapeCsv(vendor.address),
                        escapeCsv(vendor.city),
                        escapeCsv(vendor.state),
                        escapeCsv(vendor.postalCode),
                        escapeCsv(vendor.country),
                        escapeCsv(vendor.taxId),
                        escapeCsv(vendor.licenseNumber),
                        escapeCsv(vendor.paymentTerms),
                        if (vendor.isActive) "Active" else "Inactive",
                        vendor.rating.toString(),
                        vendor.totalOrders.toString(),
                        vendor.createdAt?.let { dateFormat.format(it) } ?: "",
                        vendor.updatedAt?.let { dateFormat.format(it) } ?: ""
                    ).joinToString(",")
                    writer.appendLine(row)
                }
            }
            
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun exportPurchaseOrdersToCSV(orders: List<PurchaseOrder>): String? = withContext(Dispatchers.IO) {
        try {
            val fileName = "purchase_orders_export_${dateTimeFormat.format(Date())}.csv"
            val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)
            
            FileWriter(file).use { writer ->
                // Write header
                writer.appendLine("Order Number,Vendor Name,Order Date,Expected Delivery,Actual Delivery,Status,Items Count,Subtotal,Tax Amount,Discount Amount,Total Amount,Payment Status,Payment Method,Notes,Created At,Updated At")
                
                // Write data
                orders.forEach { order ->
                    val row = listOf(
                        escapeCsv(order.orderNumber),
                        escapeCsv(order.vendorName),
                        order.orderDate?.let { dateFormat.format(it) } ?: "",
                        order.expectedDeliveryDate?.let { dateFormat.format(it) } ?: "",
                        order.actualDeliveryDate?.let { dateFormat.format(it) } ?: "",
                        order.getFormattedStatus(),
                        order.items.size.toString(),
                        order.subtotal.toString(),
                        order.taxAmount.toString(),
                        order.discountAmount.toString(),
                        order.totalAmount.toString(),
                        order.getFormattedPaymentStatus(),
                        escapeCsv(order.paymentMethod),
                        escapeCsv(order.notes),
                        order.createdAt?.let { dateFormat.format(it) } ?: "",
                        order.updatedAt?.let { dateFormat.format(it) } ?: ""
                    ).joinToString(",")
                    writer.appendLine(row)
                }
            }
            
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun exportMedicinesToCSV(medicines: List<com.smartdrug.inventory.models.Medicine>): String? = withContext(Dispatchers.IO) {
        try {
            val fileName = "medicines_export_${dateTimeFormat.format(Date())}.csv"
            val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)
            
            FileWriter(file).use { writer ->
                // Write header
                writer.appendLine("Medicine Name,Generic Name,Batch Number,Category,Manufacturer,Supplier,Quantity,Minimum Stock,Unit Price,MRP,Expiry Date,Manufacture Date,Location,Description,Status,Created At,Updated At")
                
                // Write data
                medicines.forEach { medicine ->
                    val row = listOf(
                        escapeCsv(medicine.name),
                        escapeCsv(medicine.genericName),
                        escapeCsv(medicine.batchNumber),
                        escapeCsv(medicine.category),
                        escapeCsv(medicine.manufacturer),
                        escapeCsv(medicine.supplier),
                        medicine.quantity.toString(),
                        medicine.minimumStock.toString(),
                        medicine.unitPrice.toString(),
                        medicine.mrp.toString(),
                        medicine.expiryDate?.let { dateFormat.format(it) } ?: "",
                        medicine.manufactureDate?.let { dateFormat.format(it) } ?: "",
                        escapeCsv(medicine.location),
                        escapeCsv(medicine.description),
                        medicine.getStatusText(),
                        medicine.createdAt?.let { dateFormat.format(it) } ?: "",
                        medicine.updatedAt?.let { dateFormat.format(it) } ?: ""
                    ).joinToString(",")
                    writer.appendLine(row)
                }
            }
            
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun shareFile(filePath: String) {
        try {
            val file = File(filePath)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Smart Drug Inventory - Export Report")
                putExtra(Intent.EXTRA_TEXT, "Please find the exported report attached.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(intent, "Share Export Report")
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Failed to share file", Toast.LENGTH_SHORT).show()
        }
    }

    private fun escapeCsv(value: String): String {
        return if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }

    fun generateSummaryReport(
        vendors: List<Vendor>,
        orders: List<PurchaseOrder>,
        medicines: List<com.smartdrug.inventory.models.Medicine>
    ): String {
        return buildString {
            appendLine("SMART DRUG INVENTORY - SUMMARY REPORT")
            appendLine("Generated on: ${SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())}")
            appendLine("=".repeat(50))
            appendLine()
            
            appendLine("VENDOR SUMMARY")
            appendLine("-".repeat(20))
            appendLine("Total Vendors: ${vendors.size}")
            appendLine("Active Vendors: ${vendors.count { it.isActive }}")
            appendLine("Preferred Vendors: ${vendors.count { it.isPreferredVendor() }}")
            appendLine("Average Rating: ${if (vendors.isNotEmpty()) String.format("%.1f", vendors.map { it.rating }.average()) else "0.0"}")
            appendLine()
            
            appendLine("PURCHASE ORDER SUMMARY")
            appendLine("-".repeat(30))
            appendLine("Total Orders: ${orders.size}")
            appendLine("Pending Orders: ${orders.count { it.status.name == "PENDING" }}")
            appendLine("Completed Orders: ${orders.count { it.status.name == "DELIVERED" }}")
            appendLine("Overdue Orders: ${orders.count { it.isOverdue() }}")
            appendLine("Total Order Value: ₹${String.format("%.2f", orders.sumOf { it.totalAmount })}")
            appendLine()
            
            appendLine("INVENTORY SUMMARY")
            appendLine("-".repeat(20))
            appendLine("Total Medicines: ${medicines.size}")
            appendLine("Low Stock Items: ${medicines.count { it.isLowStock() }}")
            appendLine("Expiring Soon (30 days): ${medicines.count { it.isExpiringSoon(30) && !it.isExpired() }}")
            appendLine("Expired Items: ${medicines.count { it.isExpired() }}")
            appendLine("Total Inventory Value: ₹${String.format("%.2f", medicines.sumOf { it.totalValue() })}")
            appendLine()
            
            appendLine("TOP SUPPLIERS BY ORDERS")
            appendLine("-".repeat(25))
            vendors.sortedByDescending { it.totalOrders }.take(5).forEach { vendor ->
                appendLine("${vendor.name}: ${vendor.totalOrders} orders (Rating: ${vendor.rating})")
            }
        }
    }
}

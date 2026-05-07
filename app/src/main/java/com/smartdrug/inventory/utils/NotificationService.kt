package com.smartdrug.inventory.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.smartdrug.inventory.R
import com.smartdrug.inventory.activities.MainActivity
import com.smartdrug.inventory.models.UserProfile
import com.smartdrug.inventory.repository.FirebaseRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull

class NotificationService(private val context: Context) {

    companion object {
        const val CHANNEL_EXPIRY = "expiry_alerts"
        const val CHANNEL_STOCK = "stock_alerts"
        const val CHANNEL_VENDOR = "vendor_alerts"
        const val CHANNEL_REPORTS = "reports_digests"
        const val CHANNEL_GENERAL = "general_notifications"
    }

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channels = listOf(
                NotificationChannel(
                    CHANNEL_EXPIRY,
                    "Expiry Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Medicine expiry notifications"
                    enableVibration(true)
                    setShowBadge(true)
                },
                NotificationChannel(
                    CHANNEL_STOCK,
                    "Stock Alerts",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Low stock and out of stock notifications"
                    enableVibration(true)
                },
                NotificationChannel(
                    CHANNEL_VENDOR,
                    "Vendor Updates",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Vendor order and delivery notifications"
                    enableVibration(true)
                },
                NotificationChannel(
                    CHANNEL_REPORTS,
                    "Reports & Digests",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Daily and weekly reports"
                    setShowBadge(false)
                },
                NotificationChannel(
                    CHANNEL_GENERAL,
                    "General",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "General notifications"
                }
            )

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            channels.forEach { notificationManager.createNotificationChannel(it) }
        }
    }

    fun showExpiryAlert(medicineName: String, daysUntilExpiry: Long, batchNumber: String) {
        val title = when {
            daysUntilExpiry < 0 -> "Medicine Expired!"
            daysUntilExpiry <= 7 -> "Critical: Medicine Expiring Soon!"
            else -> "Medicine Expiring Soon"
        }

        val message = when {
            daysUntilExpiry < 0 -> "$medicineName has expired. Batch: $batchNumber"
            daysUntilExpiry == 0L -> "$medicineName expires today! Batch: $batchNumber"
            daysUntilExpiry == 1L -> "$medicineName expires tomorrow! Batch: $batchNumber"
            else -> "$medicineName expires in $daysUntilExpiry days. Batch: $batchNumber"
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("open_tab", "alerts")
        }

        showNotification(
            channelId = CHANNEL_EXPIRY,
            notificationId = medicineName.hashCode(),
            title = title,
            message = message,
            intent = intent,
            priority = if (daysUntilExpiry <= 7) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT
        )
    }

    fun showStockAlert(medicineName: String, currentStock: Int, minimumStock: Int, isOutOfStock: Boolean) {
        val title = if (isOutOfStock) "Out of Stock!" else "Low Stock Alert"
        val message = if (isOutOfStock) {
            "$medicineName is out of stock!"
        } else {
            "$medicineName is running low - only $currentStock units left (min: $minimumStock)"
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("open_tab", "inventory")
        }

        showNotification(
            channelId = CHANNEL_STOCK,
            notificationId = medicineName.hashCode() + 1000,
            title = title,
            message = message,
            intent = intent,
            priority = NotificationCompat.PRIORITY_DEFAULT
        )
    }

    fun showVendorOrderAlert(vendorName: String, orderNumber: String, status: String) {
        val title = "Order Update: $vendorName"
        val message = "Order $orderNumber is now $status"

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("open_tab", "vendors")
        }

        showNotification(
            channelId = CHANNEL_VENDOR,
            notificationId = orderNumber.hashCode(),
            title = title,
            message = message,
            intent = intent,
            priority = NotificationCompat.PRIORITY_DEFAULT
        )
    }

    fun showDailyDigest(stats: DailyDigestStats) {
        val title = "Daily Inventory Digest"
        val message = buildString {
            appendLine("${stats.totalMedicines} medicines in stock")
            appendLine("${stats.expiringSoon} expiring soon")
            appendLine("${stats.lowStock} low stock items")
            appendLine("${stats.totalValue} total value")
        }

        showNotification(
            channelId = CHANNEL_REPORTS,
            notificationId = "daily_digest".hashCode(),
            title = title,
            message = message.trim(),
            intent = null,
            priority = NotificationCompat.PRIORITY_LOW
        )
    }

    fun showWeeklyReport(stats: WeeklyReportStats) {
        val title = "Weekly Inventory Report"
        val message = buildString {
            appendLine("Added: ${stats.medicinesAdded} medicines")
            appendLine("Expired: ${stats.medicinesExpired} medicines")
            appendLine("Orders processed: ${stats.ordersProcessed}")
            appendLine("Total orders value: ₹${stats.totalOrderValue}")
        }

        showNotification(
            channelId = CHANNEL_REPORTS,
            notificationId = "weekly_report".hashCode(),
            title = title,
            message = message.trim(),
            intent = null,
            priority = NotificationCompat.PRIORITY_LOW
        )
    }

    private fun showNotification(
        channelId: String,
        notificationId: Int,
        title: String,
        message: String,
        intent: Intent?,
        priority: Int
    ) {
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(priority)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))

        if (intent != null) {
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.setContentIntent(pendingIntent)
        }

        try {
            val notificationManager = NotificationManagerCompat.from(context)
            notificationManager.notify(notificationId, builder.build())
        } catch (e: SecurityException) {
            // Handle permission denied
        }
    }
}

// Data classes for digest statistics
data class DailyDigestStats(
    val totalMedicines: Int,
    val expiringSoon: Int,
    val lowStock: Int,
    val totalValue: String
)

data class WeeklyReportStats(
    val medicinesAdded: Int,
    val medicinesExpired: Int,
    val ordersProcessed: Int,
    val totalOrderValue: String
)

// Worker for daily digest
class DailyDigestWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val repository = FirebaseRepository()
            val notificationService = NotificationService(applicationContext)
            
            // Get user profile to check if daily digest is enabled
            val userProfile = repository.getUserProfile()
            
            if (userProfile?.dailyDigest == true && userProfile.pushNotifications) {
                // Get dashboard stats
                val stats = repository.getDashboardStats()
                
                val digestStats = DailyDigestStats(
                    totalMedicines = stats.totalMedicines,
                    expiringSoon = stats.expiringSoon,
                    lowStock = stats.lowStock,
                    totalValue = String.format("₹%.2f", stats.totalInventoryValue)
                )
                
                notificationService.showDailyDigest(digestStats)
            }
            
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}

package com.smartdrug.inventory.utils

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.smartdrug.inventory.R
import com.smartdrug.inventory.activities.MainActivity
import com.smartdrug.inventory.models.Medicine
import kotlinx.coroutines.tasks.await

class ExpiryCheckWorker(
    private val context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        const val WORK_NAME = "smart_drug_expiry_check"
    }

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override suspend fun doWork(): Result {
        val uid = auth.currentUser?.uid ?: return Result.success()

        return try {
            val snapshot = db.collection("users")
                .document(uid)
                .collection("medicines")
                .get()
                .await()

            val medicines = snapshot.toObjects(Medicine::class.java)

            val expired       = medicines.filter { it.isExpired() }
            val criticalExpiry = medicines.filter { !it.isExpired() && it.daysUntilExpiry() <= 7 }
            val warningExpiry  = medicines.filter { !it.isExpired() && it.daysUntilExpiry() in 8..30 }
            val outOfStock     = medicines.filter { it.quantity == 0 }
            val lowStock       = medicines.filter { it.quantity > 0 && it.isLowStock() }

            // Fire notification only if there are issues
            if (expired.isNotEmpty() || criticalExpiry.isNotEmpty()) {
                val count = expired.size + criticalExpiry.size
                fireNotification(
                    channelId = SmartDrugFCMService.CHANNEL_ID_EXPIRY,
                    title = "⚠ $count Critical Expiry Alert${if (count > 1) "s" else ""}",
                    body = buildExpiryMessage(expired, criticalExpiry),
                    notifId = 1001
                )
            } else if (warningExpiry.isNotEmpty()) {
                fireNotification(
                    channelId = SmartDrugFCMService.CHANNEL_ID_EXPIRY,
                    title = "📅 ${warningExpiry.size} Medicine${if (warningExpiry.size > 1) "s" else ""} Expiring Soon",
                    body = warningExpiry.take(3).joinToString(", ") { it.name } +
                            if (warningExpiry.size > 3) " & ${warningExpiry.size - 3} more…" else "",
                    notifId = 1002
                )
            }

            if (outOfStock.isNotEmpty() || lowStock.isNotEmpty()) {
                val total = outOfStock.size + lowStock.size
                fireNotification(
                    channelId = SmartDrugFCMService.CHANNEL_ID_STOCK,
                    title = "📦 $total Stock Alert${if (total > 1) "s" else ""}",
                    body = buildStockMessage(outOfStock, lowStock),
                    notifId = 1003
                )
            }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private fun buildExpiryMessage(
        expired: List<Medicine>,
        critical: List<Medicine>
    ): String {
        val sb = StringBuilder()
        if (expired.isNotEmpty()) {
            sb.append("Expired: ")
            sb.append(expired.take(2).joinToString(", ") { it.name })
            if (expired.size > 2) sb.append(" & ${expired.size - 2} more")
        }
        if (critical.isNotEmpty()) {
            if (sb.isNotEmpty()) sb.append(". ")
            sb.append("Expiring ≤7d: ")
            sb.append(critical.take(2).joinToString(", ") { "${it.name} (${it.daysUntilExpiry()}d)" })
            if (critical.size > 2) sb.append(" & ${critical.size - 2} more")
        }
        return sb.toString()
    }

    private fun buildStockMessage(
        outOfStock: List<Medicine>,
        lowStock: List<Medicine>
    ): String {
        val sb = StringBuilder()
        if (outOfStock.isNotEmpty()) {
            sb.append("Out of stock: ")
            sb.append(outOfStock.take(2).joinToString(", ") { it.name })
            if (outOfStock.size > 2) sb.append(" & ${outOfStock.size - 2} more")
        }
        if (lowStock.isNotEmpty()) {
            if (sb.isNotEmpty()) sb.append(". ")
            sb.append("Low stock: ")
            sb.append(lowStock.take(2).joinToString(", ") { "${it.name} (${it.quantity})" })
            if (lowStock.size > 2) sb.append(" & ${lowStock.size - 2} more")
        }
        return sb.toString()
    }

    private fun fireNotification(
        channelId: String,
        title: String,
        body: String,
        notifId: Int
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pi = PendingIntent.getActivity(
            context, notifId, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(notifId, notification)
    }
}

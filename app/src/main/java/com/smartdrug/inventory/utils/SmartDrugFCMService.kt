package com.smartdrug.inventory.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.smartdrug.inventory.R
import com.smartdrug.inventory.activities.MainActivity

class SmartDrugFCMService : FirebaseMessagingService() {

    companion object {
        const val CHANNEL_ID_EXPIRY = "expiry_alerts"
        const val CHANNEL_ID_STOCK = "stock_alerts"

        fun createNotificationChannels(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

                val expiryChannel = NotificationChannel(
                    CHANNEL_ID_EXPIRY,
                    "Expiry Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Notifications for medicines expiring soon"
                    enableVibration(true)
                }

                val stockChannel = NotificationChannel(
                    CHANNEL_ID_STOCK,
                    "Stock Alerts",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Notifications for low stock medicines"
                }

                manager.createNotificationChannel(expiryChannel)
                manager.createNotificationChannel(stockChannel)
            }
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        val title = remoteMessage.notification?.title ?: "Smart Drug Inventory"
        val body = remoteMessage.notification?.body ?: ""
        val alertType = remoteMessage.data["alertType"] ?: "expiry"
        val channelId = if (alertType.contains("stock")) CHANNEL_ID_STOCK else CHANNEL_ID_EXPIRY

        showNotification(title, body, channelId)
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Save token to Firestore for targeted notifications
        val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("users").document(uid)
                .update("fcmToken", token)
        }
    }

    private fun showNotification(title: String, message: String, channelId: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(System.currentTimeMillis().toInt(), notification)
    }
}

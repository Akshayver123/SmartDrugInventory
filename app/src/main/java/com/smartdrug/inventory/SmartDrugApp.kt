package com.smartdrug.inventory

import android.app.Application
import androidx.work.Configuration
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.google.firebase.FirebaseApp
import com.smartdrug.inventory.utils.ExpiryCheckWorker
import com.smartdrug.inventory.utils.SmartDrugFCMService
import java.util.concurrent.TimeUnit

class SmartDrugApp : Application(), Configuration.Provider {

    override fun getWorkManagerConfiguration(): Configuration {
        return Configuration.Builder()
            .setMinimumLoggingLevel(android.util.Log.INFO)
            .build()
    }

    override fun onCreate() {
        super.onCreate()

        // Initialise Firebase
        FirebaseApp.initializeApp(this)

        // Initialize WorkManager manually
        WorkManager.initialize(this, workManagerConfiguration)

        // Create notification channels (required for Android 8+)
        SmartDrugFCMService.createNotificationChannels(this)

        // Schedule daily background expiry check
        scheduleExpiryCheckWorker()
    }

    private fun scheduleExpiryCheckWorker() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val workRequest = PeriodicWorkRequestBuilder<ExpiryCheckWorker>(
            1, TimeUnit.DAYS
        )
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            ExpiryCheckWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}

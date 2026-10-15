package com.safesignal.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.google.firebase.FirebaseApp
import com.safesignal.app.data.local.AppDatabase

class SafeSignalApplication : Application() {

    companion object {
        const val SAFE_MODE_CHANNEL_ID = "safesignal_active_protection"
        const val SOS_ALERT_CHANNEL_ID = "safesignal_sos_alert"
        lateinit var instance: SafeSignalApplication
            private set
    }

    val database: AppDatabase by lazy {
        AppDatabase.getDatabase(this)
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        try {
            FirebaseApp.initializeApp(this)
        } catch (e: Exception) {
            android.util.Log.e("SafeSignalApp", "Firebase init warning: ${e.message}")
        }
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // Safe Mode persistent foreground channel
            val safeModeChannel = NotificationChannel(
                SAFE_MODE_CHANNEL_ID,
                "SafeSignal Active Protection",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows when background voice & shake protection is active"
                setShowBadge(false)
            }

            // High importance SOS alert channel
            val sosChannel = NotificationChannel(
                SOS_ALERT_CHANNEL_ID,
                "SafeSignal Emergency Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Emergency countdown and SOS broadcast notifications"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500, 200, 500)
            }

            notificationManager.createNotificationChannel(safeModeChannel)
            notificationManager.createNotificationChannel(sosChannel)
        }
    }
}

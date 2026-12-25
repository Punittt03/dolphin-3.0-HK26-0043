package com.safesignal.app.service

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import com.safesignal.app.R
import com.safesignal.app.SafeSignalApplication
import com.safesignal.app.data.model.TriggerType
import com.safesignal.app.data.preferences.UserPreferences
import com.safesignal.app.emergency.EmergencyOrchestrator
import com.safesignal.app.location.LocationTracker
import com.safesignal.app.sensors.ShakeDetector
import com.safesignal.app.sensors.CrashDetector
import com.safesignal.app.sensors.AndroidVoiceDetector
import com.safesignal.app.sensors.VoskVoiceDetector
import com.safesignal.app.ui.MainActivity

class SafeModeForegroundService : LifecycleService() {

    private val TAG = "SafeModeService"

    private lateinit var prefs: UserPreferences
    private lateinit var locationTracker: LocationTracker
    private lateinit var emergencyOrchestrator: EmergencyOrchestrator
    private var shakeDetector: ShakeDetector? = null
    private var crashDetector: CrashDetector? = null
    private var voskDetector: VoskVoiceDetector? = null
    private var androidVoiceDetector: AndroidVoiceDetector? = null

    companion object {
        const val ACTION_START_SAFE_MODE = "ACTION_START_SAFE_MODE"
        const val ACTION_STOP_SAFE_MODE = "ACTION_STOP_SAFE_MODE"
        const val ACTION_TRIGGER_SOS_IMMEDIATE = "ACTION_TRIGGER_SOS_IMMEDIATE"
        private const val NOTIFICATION_ID = 1001

        fun startService(context: Context) {
            val intent = Intent(context, SafeModeForegroundService::class.java).apply {
                action = ACTION_START_SAFE_MODE
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopService(context: Context) {
            val intent = Intent(context, SafeModeForegroundService::class.java).apply {
                action = ACTION_STOP_SAFE_MODE
            }
            context.startService(intent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        prefs = UserPreferences.getInstance(this)
        locationTracker = LocationTracker(this)
        emergencyOrchestrator = EmergencyOrchestrator.getInstance(this, locationTracker)
        emergencyOrchestrator.attachLifecycleOwner(this)

        // Initialize Shake Sensor
        shakeDetector = ShakeDetector(this) {
            Log.w(TAG, "🚨 Shake pattern detected by Background Service!")
            emergencyOrchestrator.triggerSos(TriggerType.SHAKE)
        }.apply {
            shakeThreshold = prefs.getShakeThreshold()
        }

        // Initialize Vehicular Crash & High-G Collision Sensor
        crashDetector = CrashDetector(this) {
            Log.w(TAG, "💥 Severe vehicle crash impact detected by Background Service!")
            emergencyOrchestrator.triggerSos(TriggerType.ACCIDENT_CRASH)
        }.apply {
            crashThreshold = prefs.getCrashSensitivity()
        }

        // Initialize Multi-lingual Voice Detector
        val onTrigger: (String) -> Unit = { phrase ->
            Log.w(TAG, "🚨 Trigger phrase '$phrase' heard by Background Service!")
            emergencyOrchestrator.triggerSos(TriggerType.VOICE_PHRASE)
        }
        val onCancel: (String) -> Unit = { phrase ->
            Log.i(TAG, "✅ Cancel phrase '$phrase' heard by Background Service!")
            emergencyOrchestrator.cancelSos()
        }

        androidVoiceDetector = AndroidVoiceDetector(this, onTrigger, onCancel).apply {
            updatePhrases(prefs.getTriggerPhrase(), prefs.getCancelPhrase())
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)

        when (intent?.action) {
            ACTION_START_SAFE_MODE -> {
                startForegroundWithNotification()
                startProtectionEngines()
            }
            ACTION_STOP_SAFE_MODE -> {
                stopProtectionEngines()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
            ACTION_TRIGGER_SOS_IMMEDIATE -> {
                emergencyOrchestrator.triggerSos(TriggerType.BUTTON)
            }
        }

        return START_STICKY
    }

    private fun startForegroundWithNotification() {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingOpenApp = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val triggerSosIntent = Intent(this, SafeModeForegroundService::class.java).apply {
            action = ACTION_TRIGGER_SOS_IMMEDIATE
        }
        val pendingTrigger = PendingIntent.getService(
            this,
            1,
            triggerSosIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification: Notification = NotificationCompat.Builder(this, SafeSignalApplication.SAFE_MODE_CHANNEL_ID)
            .setContentTitle("SafeSignal Active Protection ON")
            .setContentText("Listening: \"${prefs.getTriggerPhrase()}\" • Shake & Crash detection active")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setOngoing(true)
            .setContentIntent(pendingOpenApp)
            .addAction(android.R.drawable.ic_dialog_alert, "TRIGGER SOS NOW", pendingTrigger)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) { // Android 14+
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION or
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA or
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION or
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA or
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun startProtectionEngines() {
        Log.i(TAG, "Starting SafeSignal background protection engines...")
        locationTracker.startTracking()
        
        if (prefs.isShakeDetectionEnabled()) {
            shakeDetector?.shakeThreshold = prefs.getShakeThreshold()
            shakeDetector?.start()
        }

        if (prefs.isCrashDetectionEnabled()) {
            crashDetector?.crashThreshold = prefs.getCrashSensitivity()
            crashDetector?.start()
        }
        
        if (prefs.isVoiceDetectionEnabled()) {
            androidVoiceDetector?.updateLanguage(prefs.getVoiceLanguage())
            androidVoiceDetector?.updatePhrases(prefs.getTriggerPhrase(), prefs.getCancelPhrase())
            androidVoiceDetector?.startListening()
        }

        if (prefs.isBleMeshEnabled()) {
            com.safesignal.app.mesh.BleMeshRelayManager.getInstance(this).startRelayServer()
        }
        
        prefs.setSafeModeEnabled(true)
    }

    private fun stopProtectionEngines() {
        Log.i(TAG, "Stopping SafeSignal background protection engines...")
        locationTracker.stopTracking()
        shakeDetector?.stop()
        crashDetector?.stop()
        androidVoiceDetector?.stop()
        com.safesignal.app.mesh.BleMeshRelayManager.getInstance(this).stopRelayServer()
        prefs.setSafeModeEnabled(false)
    }

    override fun onDestroy() {
        super.onDestroy()
        stopProtectionEngines()
    }

    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return null
    }
}

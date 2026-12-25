package com.safesignal.app.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * CrashDetector: High-G Vehicular Collision & Impact Sensor Detector
 * Monitors accelerometer spikes (> 24.0 m/s² ~ 2.5G) representing violent
 * collision impact or rollover.
 *
 * NOTE: Only active when Safe Mode is switched ON.
 */
class CrashDetector(
    private val context: Context,
    private val onCrashDetected: () -> Unit
) : SensorEventListener {

    private val TAG = "CrashDetector"
    private var sensorManager: SensorManager? = null
    private var accelerometer: Sensor? = null

    // Crash impact force threshold (m/s²). 24.0 m/s² is ~2.45G
    var crashThreshold: Float = 24.0f

    private var lastX = 0f
    private var lastY = 0f
    private var lastZ = 0f
    private var lastUpdate = 0L

    private val COOLDOWN_MS = 6000L // 6 seconds cooldown
    private var lastTriggerTime = 0L

    fun start() {
        if (sensorManager == null) {
            sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        }

        accelerometer?.let { sensor ->
            sensorManager?.registerListener(
                this,
                sensor,
                SensorManager.SENSOR_DELAY_GAME
            )
            Log.d(TAG, "CrashDetector armed with threshold: $crashThreshold m/s²")
        } ?: Log.e(TAG, "Accelerometer sensor not found for CrashDetector.")
    }

    fun stop() {
        sensorManager?.unregisterListener(this)
        Log.d(TAG, "CrashDetector disarmed.")
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || event.sensor.type != Sensor.TYPE_ACCELEROMETER) return

        val now = System.currentTimeMillis()
        if (now - lastTriggerTime < COOLDOWN_MS) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        if (lastUpdate == 0L) {
            lastUpdate = now
            lastX = x
            lastY = y
            lastZ = z
            return
        }

        val timeDiff = now - lastUpdate
        if (timeDiff > 40) { // 25 Hz sampling check
            lastUpdate = now

            val totalAccel = sqrt((x * x + y * y + z * z).toDouble()).toFloat()
            val deltaAccel = abs(totalAccel - SensorManager.GRAVITY_EARTH)

            // Severe collision impact detection
            if (totalAccel >= crashThreshold || deltaAccel >= crashThreshold) {
                Log.w(TAG, "💥 CRASH IMPACT DETECTED! Total=$totalAccel m/s², Delta=$deltaAccel m/s² (Threshold: $crashThreshold)")
                lastTriggerTime = now
                vibrateCrashPattern()
                onCrashDetected()
            }

            lastX = x
            lastY = y
            lastZ = z
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun vibrateCrashPattern() {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }

            val pattern = longArrayOf(0, 300, 100, 300, 100, 400)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(pattern, -1)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Crash vibration error: ${e.message}")
        }
    }
}

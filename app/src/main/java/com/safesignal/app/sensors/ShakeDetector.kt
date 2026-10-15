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

class ShakeDetector(
    private val context: Context,
    private val onShakeTriggered: () -> Unit
) : SensorEventListener {

    private val TAG = "ShakeDetector"
    private var sensorManager: SensorManager? = null
    private var accelerometer: Sensor? = null

    // Sensitivity threshold (net acceleration force) - default 8.5f (responsive and natural)
    var shakeThreshold: Float = 8.5f

    private var lastX = 0f
    private var lastY = 0f
    private var lastZ = 0f
    private var lastUpdate = 0L

    private var shakeCount = 0
    private var firstShakeTimestamp = 0L
    private var lastShakeTimestamp = 0L
    private val SHAKE_WINDOW_MS = 3000L // 3 seconds window
    private val MIN_SHAKES_REQUIRED = 2 // 2 distinct firm shakes
    private val COOLDOWN_MS = 3000L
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
                SensorManager.SENSOR_DELAY_UI
            )
            Log.d(TAG, "Shake detection sensor registered with threshold $shakeThreshold")
        } ?: Log.e(TAG, "Accelerometer not available on this device.")
    }

    fun stop() {
        sensorManager?.unregisterListener(this)
        shakeCount = 0
        Log.d(TAG, "Shake detection sensor unregistered.")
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
        if (timeDiff > 80) {
            lastUpdate = now

            // Calculate speed / delta
            val deltaX = abs(x - lastX)
            val deltaY = abs(y - lastY)
            val deltaZ = abs(z - lastZ)
            val speed = ((deltaX + deltaY + deltaZ) / timeDiff) * 1000

            val totalAccel = sqrt((x * x + y * y + z * z).toDouble()).toFloat()
            val netForce = abs(totalAccel - SensorManager.GRAVITY_EARTH)

            // Trigger if speed is high or net force exceeds threshold
            if (netForce > shakeThreshold || speed > 500f) {
                if (shakeCount == 0) {
                    firstShakeTimestamp = now
                    shakeCount = 1
                    lastShakeTimestamp = now
                    Log.d(TAG, "Shake 1 registered! (netForce=$netForce, speed=$speed)")
                } else {
                    val timeSinceFirst = now - firstShakeTimestamp
                    val timeSinceLast = now - lastShakeTimestamp

                    if (timeSinceFirst <= SHAKE_WINDOW_MS) {
                        if (timeSinceLast >= 150L) { // Avoid counting the exact same oscillation
                            shakeCount++
                            lastShakeTimestamp = now
                            Log.d(TAG, "Shake $shakeCount registered! (netForce=$netForce, speed=$speed)")

                            if (shakeCount >= MIN_SHAKES_REQUIRED) {
                                Log.w(TAG, "🚨 Emergency Shake Pattern Confirmed! ($shakeCount shakes)")
                                lastTriggerTime = now
                                shakeCount = 0
                                vibrateBriefly()
                                onShakeTriggered()
                            }
                        }
                    } else {
                        // Window expired, restart count
                        firstShakeTimestamp = now
                        shakeCount = 1
                        lastShakeTimestamp = now
                    }
                }
            }

            lastX = x
            lastY = y
            lastZ = z
        }
    }

    private fun vibrateBriefly() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(120, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                @Suppress("DEPRECATION")
                vibrator?.vibrate(120)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Vibration failed: ${e.message}")
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}

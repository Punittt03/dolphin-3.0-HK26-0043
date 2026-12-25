package com.safesignal.app.location

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.location.Location
import android.os.BatteryManager
import android.os.Looper
import android.util.Log
import com.google.android.gms.location.*
import com.google.android.gms.tasks.CancellationTokenSource
import com.safesignal.app.SafeSignalApplication
import com.safesignal.app.data.model.CachedLocation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class LocationTracker(private val context: Context) {

    private val TAG = "LocationTracker"
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private val locationDao = SafeSignalApplication.instance.database.locationCacheDao()
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _currentLocation = MutableStateFlow<Location?>(null)
    val currentLocation: StateFlow<Location?> = _currentLocation.asStateFlow()

    private var isTracking = false

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            result.lastLocation?.let { location ->
                _currentLocation.value = location
                // Cache breadcrumb locally every 20-30 seconds
                saveBreadcrumb(location)
                try {
                    com.safesignal.app.journey.JourneyMonitoringEngine.getInstance(context).onLocationUpdate(location)
                } catch (e: Exception) {
                    Log.e(TAG, "Journey monitor location dispatch warning: ${e.message}")
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun startTracking() {
        if (isTracking) return
        isTracking = true

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            25_000L // 25 seconds interval
        ).apply {
            setMinUpdateIntervalMillis(15_000L) // Fastest update interval
            setMinUpdateDistanceMeters(5f)
            setWaitForAccurateLocation(false)
        }.build()

        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
            Log.d(TAG, "Location tracking started successfully.")
        } catch (e: SecurityException) {
            Log.e(TAG, "Location permission missing: ${e.message}")
        }
    }

    fun stopTracking() {
        if (!isTracking) return
        isTracking = false
        try {
            fusedLocationClient.removeLocationUpdates(locationCallback)
            Log.d(TAG, "Location tracking stopped.")
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping location updates: ${e.message}")
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchFreshLocation(): Location? {
        return try {
            val cts = CancellationTokenSource()
            val location = fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cts.token
            ).await()

            if (location != null) {
                _currentLocation.value = location
                saveBreadcrumb(location)
                location
            } else {
                getLastCachedLocation()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Could not fetch fresh GPS, falling back to cached: ${e.message}")
            getLastCachedLocation()
        }
    }

    private fun saveBreadcrumb(location: Location) {
        scope.launch {
            val batteryLevel = getBatteryPercentage()
            val cacheEntity = CachedLocation(
                timestamp = System.currentTimeMillis(),
                latitude = location.latitude,
                longitude = location.longitude,
                accuracy = location.accuracy,
                batteryPercent = batteryLevel,
                isSyncedToCloud = false
            )
            locationDao.insertLocation(cacheEntity)
        }
    }

    private suspend fun getLastCachedLocation(): Location? {
        val cached = locationDao.getLastKnownLocation() ?: return null
        return Location("cached_offline").apply {
            latitude = cached.latitude
            longitude = cached.longitude
            accuracy = cached.accuracy
            time = cached.timestamp
        }
    }

    private fun getBatteryPercentage(): Int {
        val batteryIntent = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        return if (level >= 0 && scale > 0) {
            (level * 100) / scale
        } else {
            100
        }
    }
}

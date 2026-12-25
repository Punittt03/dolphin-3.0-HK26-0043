package com.safesignal.app.journey

import android.content.Context
import android.location.Location
import android.util.Log
import com.safesignal.app.data.model.TriggerType
import com.safesignal.app.data.preferences.UserPreferences
import com.safesignal.app.emergency.EmergencyOrchestrator
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class JourneyMonitoringEngine(
    private val context: Context,
    private val emergencyOrchestrator: EmergencyOrchestrator
) {
    private val TAG = "JourneyEngine"
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val prefs = UserPreferences.getInstance(context)

    private val _status = MutableStateFlow(JourneyStatus())
    val status: StateFlow<JourneyStatus> = _status.asStateFlow()

    private var activePlan: JourneyPlan? = null
    private var lastStationaryAnchor: GeoPoint? = null
    private var stationarySinceTimestamp: Long = 0L
    private var anomalyCountdownJob: Job? = null

    companion object {
        @Volatile
        private var INSTANCE: JourneyMonitoringEngine? = null

        fun getInstance(context: Context, orchestrator: EmergencyOrchestrator? = null): JourneyMonitoringEngine {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: JourneyMonitoringEngine(
                    context.applicationContext,
                    orchestrator ?: EmergencyOrchestrator.getInstance(context.applicationContext)
                ).also { INSTANCE = it }
            }
        }
    }

    fun startJourney(
        destination: JourneyDestination,
        currentLocation: Location?,
        customPolyline: List<GeoPoint>? = null
    ) {
        val originPoint = if (currentLocation != null) {
            GeoPoint(currentLocation.latitude, currentLocation.longitude)
        } else {
            // Default nearby fallback
            GeoPoint(destination.point.latitude - 0.02, destination.point.longitude - 0.02)
        }

        val routePoints = customPolyline ?: PolylineUtil.generateRouteWaypoints(originPoint, destination.point, 20)
        val totalDistanceKm = PolylineUtil.distanceMeters(originPoint, destination.point) / 1000.0

        val plan = JourneyPlan(
            id = UUID.randomUUID().toString().substring(0, 8),
            destination = destination,
            originPoint = originPoint,
            routePoints = routePoints,
            startTime = System.currentTimeMillis(),
            deviationThresholdMeters = prefs.getRouteDeviationThreshold(),
            unusualStopMinutes = prefs.getUnusualStopMinutes()
        )

        activePlan = plan
        lastStationaryAnchor = originPoint
        stationarySinceTimestamp = System.currentTimeMillis()
        prefs.setSafeWalkActive(true)

        _status.value = JourneyStatus(
            isActive = true,
            destinationName = destination.name,
            destinationAddress = destination.address,
            totalRouteDistanceKm = totalDistanceKm,
            distanceRemainingKm = totalDistanceKm,
            progressPercent = 0.05f,
            currentDeviationMeters = 0.0,
            isStationary = false,
            stationaryDurationSeconds = 0L,
            activeAnomaly = AnomalyType.NONE,
            statusMessage = "Safe Walk Active • Following expected route"
        )

        Log.i(TAG, "🚀 Safe Walk started towards '${destination.name}' (${String.format("%.2f", totalDistanceKm)} km)")
    }

    fun onLocationUpdate(location: Location) {
        val plan = activePlan ?: return
        if (!_status.value.isActive) return

        val currentPoint = GeoPoint(location.latitude, location.longitude)
        val distanceToDestMeters = PolylineUtil.distanceMeters(currentPoint, plan.destination.point)
        val distanceRemainingKm = distanceToDestMeters / 1000.0

        // 1. Check Arrival
        if (distanceToDestMeters <= 80.0) {
            handleDestinationArrived()
            return
        }

        // 2. Calculate Route Deviation
        val deviationMeters = PolylineUtil.shortestDistanceToRouteMeters(currentPoint, plan.routePoints)
        val isDeviated = deviationMeters > plan.deviationThresholdMeters

        // 3. Check Stationary / Unusual Stop
        val now = System.currentTimeMillis()
        val anchor = lastStationaryAnchor ?: currentPoint
        val distFromAnchor = PolylineUtil.distanceMeters(currentPoint, anchor)

        var stationarySeconds = 0L
        var isStationary = false

        if (distFromAnchor < 35.0) {
            stationarySeconds = (now - stationarySinceTimestamp) / 1000L
            isStationary = stationarySeconds > 30L
        } else {
            // User moved beyond 35 meters -> update anchor
            lastStationaryAnchor = currentPoint
            stationarySinceTimestamp = now
            stationarySeconds = 0L
            isStationary = false
        }

        val isUnusualStop = stationarySeconds >= (plan.unusualStopMinutes * 60L) && distanceToDestMeters > 100.0

        // Progress Calculation
        val totalInitialMeters = plan.routePoints.let {
            if (it.isNotEmpty()) PolylineUtil.distanceMeters(it.first(), it.last()) else 1000.0
        }
        val coveredMeters = (totalInitialMeters - distanceToDestMeters).coerceAtLeast(0.0)
        val progress = (coveredMeters / totalInitialMeters.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)

        // Evaluate Anomalies
        val currentAnomaly = _status.value.activeAnomaly

        if (isDeviated && currentAnomaly == AnomalyType.NONE) {
            triggerAnomalyWarning(
                AnomalyType.ROUTE_DEVIATION,
                "🚨 ROUTE DEVIATION: You are ${deviationMeters.toInt()}m off your expected route!"
            )
        } else if (isUnusualStop && currentAnomaly == AnomalyType.NONE) {
            triggerAnomalyWarning(
                AnomalyType.UNUSUAL_STOP,
                "⚠️ UNUSUAL STOP: Vehicle stationary for ${stationarySeconds / 60}m ${stationarySeconds % 60}s!"
            )
        }

        _status.value = _status.value.copy(
            distanceRemainingKm = distanceRemainingKm,
            progressPercent = progress,
            currentDeviationMeters = deviationMeters,
            isStationary = isStationary,
            stationaryDurationSeconds = stationarySeconds,
            statusMessage = when {
                _status.value.activeAnomaly == AnomalyType.ROUTE_DEVIATION ->
                    "⚠️ Route Deviation (${deviationMeters.toInt()}m off route)"
                _status.value.activeAnomaly == AnomalyType.UNUSUAL_STOP ->
                    "⚠️ Stationary in transit (${stationarySeconds / 60} min)"
                else -> "On Route • Deviation: ${deviationMeters.toInt()}m"
            }
        )
    }

    private fun triggerAnomalyWarning(type: AnomalyType, message: String) {
        Log.w(TAG, "Anomaly triggered: $type - $message")
        anomalyCountdownJob?.cancel()

        val totalCountdownSec = 30
        _status.value = _status.value.copy(
            activeAnomaly = type,
            secondsUntilAutoSos = totalCountdownSec,
            statusMessage = message
        )

        anomalyCountdownJob = scope.launch {
            for (sec in totalCountdownSec downTo 1) {
                _status.value = _status.value.copy(secondsUntilAutoSos = sec)
                delay(1000L)
            }

            // If countdown expires without user dismissing, escalate to SOS!
            Log.e(TAG, "🚨 Anomaly countdown expired! Escalate to Full Emergency SOS ($type)")
            val trigger = when (type) {
                AnomalyType.ROUTE_DEVIATION -> TriggerType.ROUTE_DEVIATION
                AnomalyType.UNUSUAL_STOP -> TriggerType.UNUSUAL_STOP
                else -> TriggerType.BUTTON
            }
            emergencyOrchestrator.triggerSos(trigger)
            _status.value = _status.value.copy(
                activeAnomaly = AnomalyType.NONE,
                secondsUntilAutoSos = 0,
                statusMessage = "Emergency SOS Dispatched to Family & Authorities!"
            )
        }
    }

    fun dismissActiveAnomaly() {
        Log.i(TAG, "User acknowledged safety anomaly: I am Safe.")
        anomalyCountdownJob?.cancel()
        stationarySinceTimestamp = System.currentTimeMillis()
        _status.value = _status.value.copy(
            activeAnomaly = AnomalyType.NONE,
            secondsUntilAutoSos = 0,
            statusMessage = "Safe Walk Active • User acknowledged safe"
        )
    }

    fun escalateImmediateSos() {
        anomalyCountdownJob?.cancel()
        val trigger = when (_status.value.activeAnomaly) {
            AnomalyType.ROUTE_DEVIATION -> TriggerType.ROUTE_DEVIATION
            AnomalyType.UNUSUAL_STOP -> TriggerType.UNUSUAL_STOP
            else -> TriggerType.BUTTON
        }
        emergencyOrchestrator.triggerSos(trigger)
    }

    private fun handleDestinationArrived() {
        Log.i(TAG, "🎉 User has arrived safely at destination!")
        anomalyCountdownJob?.cancel()
        _status.value = _status.value.copy(
            isActive = false,
            activeAnomaly = AnomalyType.DESTINATION_ARRIVED,
            progressPercent = 1.0f,
            distanceRemainingKm = 0.0,
            statusMessage = "🎉 Arrived Safely at ${_status.value.destinationName}!"
        )
        prefs.setSafeWalkActive(false)
        activePlan = null
    }

    fun stopJourney() {
        Log.i(TAG, "Safe Walk stopped by user.")
        anomalyCountdownJob?.cancel()
        prefs.setSafeWalkActive(false)
        activePlan = null
        _status.value = JourneyStatus(
            isActive = false,
            statusMessage = "Safe Walk Standby"
        )
    }
}

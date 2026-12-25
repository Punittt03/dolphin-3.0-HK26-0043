package com.safesignal.app.journey

data class GeoPoint(
    val latitude: Double,
    val longitude: Double
)

data class JourneyDestination(
    val name: String,
    val address: String,
    val point: GeoPoint,
    val iconName: String = "Place"
)

enum class AnomalyType {
    NONE,
    ROUTE_DEVIATION,
    UNUSUAL_STOP,
    DESTINATION_ARRIVED
}

data class JourneyPlan(
    val id: String,
    val destination: JourneyDestination,
    val originPoint: GeoPoint,
    val routePoints: List<GeoPoint>,
    val startTime: Long,
    val deviationThresholdMeters: Float = 500f,
    val unusualStopMinutes: Int = 3
)

data class JourneyStatus(
    val isActive: Boolean = false,
    val destinationName: String = "",
    val destinationAddress: String = "",
    val totalRouteDistanceKm: Double = 0.0,
    val distanceRemainingKm: Double = 0.0,
    val progressPercent: Float = 0f,
    val currentDeviationMeters: Double = 0.0,
    val isStationary: Boolean = false,
    val stationaryDurationSeconds: Long = 0L,
    val activeAnomaly: AnomalyType = AnomalyType.NONE,
    val secondsUntilAutoSos: Int = 0,
    val statusMessage: String = "Journey Standby"
)

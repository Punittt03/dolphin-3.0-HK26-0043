package com.safesignal.app.location

import com.safesignal.app.data.model.PoliceStation
import kotlin.math.*

object HaversineUtil {

    private const val EARTH_RADIUS_KM = 6371.0

    /**
     * Calculates the great-circle distance between two GPS coordinates in kilometers.
     */
    fun calculateDistanceKm(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)

        val originLat = Math.toRadians(lat1)
        val targetLat = Math.toRadians(lat2)

        val a = sin(dLat / 2).pow(2) +
                sin(dLon / 2).pow(2) * cos(originLat) * cos(targetLat)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return EARTH_RADIUS_KM * c
    }

    /**
     * Finds the nearest police station from a list of stations using Haversine distance.
     * Returns null if the list is empty.
     */
    fun findNearestPoliceStation(
        currentLat: Double,
        currentLon: Double,
        stations: List<PoliceStation>
    ): Pair<PoliceStation, Double>? {
        if (stations.isEmpty()) return null

        var nearestStation: PoliceStation? = null
        var minDistance = Double.MAX_VALUE

        for (station in stations) {
            val distance = calculateDistanceKm(
                lat1 = currentLat,
                lon1 = currentLon,
                lat2 = station.latitude,
                lon2 = station.longitude
            )
            if (distance < minDistance) {
                minDistance = distance
                nearestStation = station
            }
        }

        return nearestStation?.let { it to minDistance }
    }
}

package com.safesignal.app.journey

import kotlin.math.*

object PolylineUtil {

    private const val EARTH_RADIUS_METERS = 6371000.0

    /**
     * Decodes a Google Maps encoded polyline string into a List of GeoPoints.
     * Uses standard 5-bit chunk ASCII-63 decoding.
     */
    fun decodePolyline(encoded: String): List<GeoPoint> {
        val poly = ArrayList<GeoPoint>()
        var index = 0
        val len = encoded.length
        var lat = 0
        var lng = 0

        while (index < len) {
            var b: Int
            var shift = 0
            var result = 0
            do {
                b = encoded[index++].code - 63
                result = result or (b and 0x1f shl shift)
                shift += 5
            } while (b >= 0x20)
            val dlat = if (result and 1 != 0) (result shr 1).inv() else result shr 1
            lat += dlat

            shift = 0
            result = 0
            do {
                b = encoded[index++].code - 63
                result = result or (b and 0x1f shl shift)
                shift += 5
            } while (b >= 0x20)
            val dlng = if (result and 1 != 0) (result shr 1).inv() else result shr 1
            lng += dlng

            val p = GeoPoint(lat.toDouble() / 1E5, lng.toDouble() / 1E5)
            poly.add(p)
        }
        return poly
    }

    /**
     * Generates a sequence of route waypoints along the geodesic arc between origin and destination.
     * Guaranteed to have at least start and end point.
     */
    fun generateRouteWaypoints(origin: GeoPoint, destination: GeoPoint, segments: Int = 15): List<GeoPoint> {
        val list = mutableListOf<GeoPoint>()
        for (i in 0..segments) {
            val fraction = i.toDouble() / segments.toDouble()
            val lat = origin.latitude + fraction * (destination.latitude - origin.latitude)
            val lng = origin.longitude + fraction * (destination.longitude - origin.longitude)
            list.add(GeoPoint(lat, lng))
        }
        return list
    }

    /**
     * Calculates distance in meters between two GeoPoints using Haversine formula.
     */
    fun distanceMeters(p1: GeoPoint, p2: GeoPoint): Double {
        val dLat = Math.toRadians(p2.latitude - p1.latitude)
        val dLon = Math.toRadians(p2.longitude - p1.longitude)
        val lat1 = Math.toRadians(p1.latitude)
        val lat2 = Math.toRadians(p2.latitude)

        val a = sin(dLat / 2).pow(2) +
                sin(dLon / 2).pow(2) * cos(lat1) * cos(lat2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return EARTH_RADIUS_METERS * c
    }

    /**
     * Calculates the minimum perpendicular distance in meters from point P to line segment AB.
     */
    fun distanceToSegmentMeters(p: GeoPoint, a: GeoPoint, b: GeoPoint): Double {
        val x = p.longitude
        val y = p.latitude
        val x1 = a.longitude
        val y1 = a.latitude
        val x2 = b.longitude
        val y2 = b.latitude

        val dx = x2 - x1
        val dy = y2 - y1

        if (dx == 0.0 && dy == 0.0) {
            return distanceMeters(p, a)
        }

        // Project point P onto line segment AB: parameter t
        val t = ((x - x1) * dx + (y - y1) * dy) / (dx * dx + dy * dy)

        val closestPoint = when {
            t <= 0.0 -> a
            t >= 1.0 -> b
            else -> GeoPoint(y1 + t * dy, x1 + t * dx)
        }

        return distanceMeters(p, closestPoint)
    }

    /**
     * Finds the minimum distance from current point to any segment in the route polyline.
     */
    fun shortestDistanceToRouteMeters(current: GeoPoint, route: List<GeoPoint>): Double {
        if (route.isEmpty()) return 0.0
        if (route.size == 1) return distanceMeters(current, route[0])

        var minDistance = Double.MAX_VALUE
        for (i in 0 until route.size - 1) {
            val dist = distanceToSegmentMeters(current, route[i], route[i + 1])
            if (dist < minDistance) {
                minDistance = dist
            }
        }
        return minDistance
    }
}

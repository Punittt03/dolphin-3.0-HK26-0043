package com.safesignal.app.location

import com.safesignal.app.data.model.PoliceStation
import org.junit.Assert.*
import org.junit.Test

class HaversineUtilTest {

    @Test
    fun `test distance between identical points is zero`() {
        val dist = HaversineUtil.calculateDistanceKm(28.6139, 77.2090, 28.6139, 77.2090)
        assertEquals(0.0, dist, 0.00001)
    }

    @Test
    fun `test known distance between Connaught Place and India Gate`() {
        // Connaught Place: 28.6315, 77.2167
        // India Gate: 28.6129, 77.2295
        // Expected distance: ~2.4 km
        val distKm = HaversineUtil.calculateDistanceKm(28.6315, 77.2167, 28.6129, 77.2295)
        assertEquals(2.4, distKm, 0.3)
    }

    @Test
    fun `test antipodal points do not produce NaN`() {
        // North Pole to South Pole
        val distPole = HaversineUtil.calculateDistanceKm(90.0, 0.0, -90.0, 0.0)
        assertFalse("Antipodal points distance must not be NaN", distPole.isNaN())
        assertEquals(20015.0, distPole, 50.0) // ~20,015 km half circumference

        // (0, 0) to (0, 180)
        val distEquatorAntipodal = HaversineUtil.calculateDistanceKm(0.0, 0.0, 0.0, 180.0)
        assertFalse("Equatorial antipodal distance must not be NaN", distEquatorAntipodal.isNaN())
        assertEquals(20015.0, distEquatorAntipodal, 50.0)
    }

    @Test
    fun `test invalid NaN or out-of-range coordinates`() {
        val distNaN = HaversineUtil.calculateDistanceKm(Double.NaN, 77.0, 28.0, 77.0)
        assertTrue(distNaN.isNaN())

        val distOutOfRange = HaversineUtil.calculateDistanceKm(95.0, 77.0, 28.0, 77.0)
        assertTrue(distOutOfRange.isNaN())
    }

    @Test
    fun `test findNearestPoliceStation with empty or null island coordinates`() {
        val stations = listOf(
            PoliceStation(id = 1, name = "Connaught Place PS", phoneNumber = "100", latitude = 28.632, longitude = 77.218),
            PoliceStation(id = 2, name = "India Gate PS", phoneNumber = "100", latitude = 28.612, longitude = 77.229)
        )

        // Empty list returns null
        assertNull(HaversineUtil.findNearestPoliceStation(28.62, 77.22, emptyList()))

        // Null Island (0.0, 0.0) returns null to avoid matching uninitialized GPS to Delhi stations
        assertNull(HaversineUtil.findNearestPoliceStation(0.0, 0.0, stations))

        // NaN coordinates returns null
        assertNull(HaversineUtil.findNearestPoliceStation(Double.NaN, 77.22, stations))

        // Normal location near Connaught Place
        val nearest = HaversineUtil.findNearestPoliceStation(28.6315, 77.2167, stations)
        assertNotNull(nearest)
        assertEquals("Connaught Place PS", nearest!!.first.name)
        assertTrue(nearest.second < 1.0)
    }

    @Test
    fun `test distance in meters and formatting`() {
        val meters = HaversineUtil.calculateDistanceMeters(28.6315, 77.2167, 28.6315, 77.2167)
        assertEquals(0.0, meters, 0.01)

        val formattedShort = HaversineUtil.formatDistance(0.45)
        assertEquals("450 m", formattedShort)

        val formattedLong = HaversineUtil.formatDistance(3.72)
        assertEquals("3.7 km", formattedLong)
    }
}

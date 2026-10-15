package com.safesignal.app.data.local

import androidx.room.*
import com.safesignal.app.data.model.PoliceStation

@Dao
interface PoliceStationDao {
    @Query("SELECT * FROM police_stations")
    suspend fun getAllStations(): List<PoliceStation>

    @Query("SELECT * FROM police_stations WHERE latitude BETWEEN :minLat AND :maxLat AND longitude BETWEEN :minLng AND :maxLng")
    suspend fun getStationsInBoundingBox(minLat: Double, maxLat: Double, minLng: Double, maxLng: Double): List<PoliceStation>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStations(stations: List<PoliceStation>)

    @Query("SELECT COUNT(*) FROM police_stations")
    suspend fun getStationCount(): Int
}

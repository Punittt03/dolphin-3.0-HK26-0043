package com.safesignal.app.data.local

import androidx.room.*
import com.safesignal.app.data.model.CachedLocation
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationCacheDao {
    @Query("SELECT * FROM location_cache ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastKnownLocation(): CachedLocation?

    @Query("SELECT * FROM location_cache ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentLocations(limit: Int): List<CachedLocation>

    @Query("SELECT * FROM location_cache WHERE isSyncedToCloud = 0 ORDER BY timestamp ASC")
    suspend fun getUnsyncedLocations(): List<CachedLocation>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocation(location: CachedLocation): Long

    @Query("UPDATE location_cache SET isSyncedToCloud = 1 WHERE id IN (:ids)")
    suspend fun markAsSynced(ids: List<Long>)

    @Query("DELETE FROM location_cache WHERE timestamp < :olderThanTimestamp")
    suspend fun deleteOldLocations(olderThanTimestamp: Long)
}

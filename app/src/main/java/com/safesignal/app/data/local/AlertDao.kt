package com.safesignal.app.data.local

import androidx.room.*
import com.safesignal.app.data.model.AlertRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface AlertDao {
    @Query("SELECT * FROM alert_history ORDER BY timestamp DESC")
    fun getAllAlerts(): Flow<List<AlertRecord>>

    @Query("SELECT * FROM alert_history WHERE alertId = :id")
    suspend fun getAlertById(id: String): AlertRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: AlertRecord)

    @Update
    suspend fun updateAlert(alert: AlertRecord)

    @Query("DELETE FROM alert_history WHERE alertId = :id")
    suspend fun deleteAlert(id: String)
}

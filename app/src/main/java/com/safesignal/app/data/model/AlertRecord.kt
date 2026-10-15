package com.safesignal.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TriggerType {
    BUTTON,
    SHAKE,
    VOICE_PHRASE,
    LOW_BATTERY_AUTO,
    TEST_MODE
}

enum class AlertStatus {
    TRIGGERED,
    CANCELLED,
    ACTIVE_STREAMING,
    RESOLVED
}

@Entity(tableName = "alert_history")
data class AlertRecord(
    @PrimaryKey
    val alertId: String,
    val timestamp: Long,
    val triggerType: TriggerType,
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float,
    val status: AlertStatus,
    val smsSentCount: Int = 0,
    val callPlacedTo: String = "",
    val evidenceChunksRecorded: Int = 0,
    val liveTrackingUrl: String = "",
    val nearestPoliceStationName: String = "",
    val batteryPercent: Int = 100
)

package com.safesignal.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "police_stations")
data class PoliceStation(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val phoneNumber: String,
    val latitude: Double,
    val longitude: Double,
    val district: String = "",
    val state: String = "",
    val emergencyHelpline: String = "8176899218"
)

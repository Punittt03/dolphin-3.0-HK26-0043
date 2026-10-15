package com.safesignal.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.safesignal.app.data.model.AlertRecord
import com.safesignal.app.data.model.CachedLocation
import com.safesignal.app.data.model.EmergencyContact
import com.safesignal.app.data.model.PoliceStation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        EmergencyContact::class,
        PoliceStation::class,
        AlertRecord::class,
        CachedLocation::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun contactDao(): ContactDao
    abstract fun policeStationDao(): PoliceStationDao
    abstract fun alertDao(): AlertDao
    abstract fun locationCacheDao(): LocationCacheDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "safesignal_database"
                )
                    .addCallback(DatabaseCallback(context))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val context: Context
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val database = getDatabase(context)
                        populateInitialPoliceStations(database.policeStationDao())
                    } catch (e: Exception) {
                        android.util.Log.e("AppDatabase", "Seeding error: ${e.message}")
                    }
                }
            }

            private suspend fun populateInitialPoliceStations(policeStationDao: PoliceStationDao) {
                val defaultStations = listOf(
                    PoliceStation(
                        name = "Demo Central Security Station (Test)",
                        phoneNumber = "8176899218",
                        latitude = 28.6139,
                        longitude = 77.2090,
                        district = "Central",
                        state = "National",
                        emergencyHelpline = "8176899218"
                    ),
                    PoliceStation(
                        name = "Demo North Safety Hub (Test)",
                        phoneNumber = "8176899218",
                        latitude = 28.6328,
                        longitude = 77.2197,
                        district = "New Delhi",
                        state = "Delhi",
                        emergencyHelpline = "8176899218"
                    ),
                    PoliceStation(
                        name = "Demo South Safety Hub (Test)",
                        phoneNumber = "8176899218",
                        latitude = 18.9067,
                        longitude = 72.8147,
                        district = "South Mumbai",
                        state = "Maharashtra",
                        emergencyHelpline = "8176899218"
                    ),
                    PoliceStation(
                        name = "Demo Urban Safety Station (Test)",
                        phoneNumber = "8176899218",
                        latitude = 12.9767,
                        longitude = 77.5928,
                        district = "Bengaluru Urban",
                        state = "Karnataka",
                        emergencyHelpline = "8176899218"
                    ),
                    PoliceStation(
                        name = "Demo East Safety Hub (Test)",
                        phoneNumber = "8176899218",
                        latitude = 22.5510,
                        longitude = 88.3533,
                        district = "Kolkata",
                        state = "West Bengal",
                        emergencyHelpline = "8176899218"
                    ),
                    PoliceStation(
                        name = "Demo Cyber Safety Center (Test)",
                        phoneNumber = "8176899218",
                        latitude = 28.5355,
                        longitude = 77.3910,
                        district = "National",
                        state = "National",
                        emergencyHelpline = "8176899218"
                    )
                )
                policeStationDao.insertStations(defaultStations)
            }
        }
    }
}

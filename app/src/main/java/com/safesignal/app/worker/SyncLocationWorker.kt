package com.safesignal.app.worker

import android.content.Context
import android.util.Log
import androidx.work.*
import com.google.firebase.database.FirebaseDatabase
import com.safesignal.app.SafeSignalApplication
import kotlinx.coroutines.tasks.await

class SyncLocationWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    private val TAG = "SyncLocationWorker"
    private val locationDao = SafeSignalApplication.instance.database.locationCacheDao()

    override suspend fun doWork(): Result {
        return try {
            val unsyncedLocations = locationDao.getUnsyncedLocations()
            if (unsyncedLocations.isEmpty()) {
                return Result.success()
            }

            val db = FirebaseDatabase.getInstance().reference.child("offline_breadcrumbs")
            val syncedIds = mutableListOf<Long>()

            for (point in unsyncedLocations) {
                val pointData = mapOf(
                    "timestamp" to point.timestamp,
                    "latitude" to point.latitude,
                    "longitude" to point.longitude,
                    "accuracy" to point.accuracy,
                    "battery" to point.batteryPercent
                )
                db.push().setValue(pointData).await()
                syncedIds.add(point.id)
            }

            locationDao.markAsSynced(syncedIds)
            Log.i(TAG, "Successfully synced ${syncedIds.size} offline location breadcrumbs to Firebase.")
            Result.success()

        } catch (e: Exception) {
            Log.e(TAG, "Location sync failed: ${e.message}")
            Result.retry()
        }
    }

    companion object {
        fun enqueue(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val syncWork = OneTimeWorkRequestBuilder<SyncLocationWorker>()
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueue(syncWork)
        }
    }
}

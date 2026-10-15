package com.safesignal.app.worker

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.work.*
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import kotlinx.coroutines.tasks.await
import java.io.File
import java.util.concurrent.TimeUnit

class UploadEvidenceWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    private val TAG = "UploadEvidenceWorker"

    override suspend fun doWork(): Result {
        val filePath = inputData.getString(KEY_FILE_PATH) ?: return Result.failure()
        val alertId = inputData.getString(KEY_ALERT_ID) ?: return Result.failure()
        val chunkIndex = inputData.getInt(KEY_CHUNK_INDEX, 0)

        val file = File(filePath)
        if (!file.exists()) {
            Log.e(TAG, "Evidence file not found: $filePath")
            return Result.failure()
        }

        return try {
            val storageRef = Firebase.storage.reference
            val chunkRef = storageRef.child("evidence/$alertId/chunk_${chunkIndex}_${file.name}")

            val uploadTask = chunkRef.putFile(Uri.fromFile(file)).await()
            val downloadUrl = chunkRef.downloadUrl.await().toString()

            Log.i(TAG, "Evidence chunk #$chunkIndex uploaded successfully! URL: $downloadUrl")

            // Optionally clean up local file if uploaded
            val outputData = workDataOf(
                KEY_DOWNLOAD_URL to downloadUrl,
                KEY_CHUNK_INDEX to chunkIndex
            )
            Result.success(outputData)

        } catch (e: Exception) {
            Log.e(TAG, "Evidence upload failed: ${e.message}, will retry when network is available.")
            Result.retry()
        }
    }

    companion object {
        const val KEY_FILE_PATH = "key_file_path"
        const val KEY_ALERT_ID = "key_alert_id"
        const val KEY_CHUNK_INDEX = "key_chunk_index"
        const val KEY_DOWNLOAD_URL = "key_download_url"

        fun enqueue(context: Context, alertId: String, chunkIndex: Int, file: File) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val data = workDataOf(
                KEY_FILE_PATH to file.absolutePath,
                KEY_ALERT_ID to alertId,
                KEY_CHUNK_INDEX to chunkIndex
            )

            val uploadWork = OneTimeWorkRequestBuilder<UploadEvidenceWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.SECONDS)
                .setInputData(data)
                .addTag("upload_evidence_$alertId")
                .build()

            WorkManager.getInstance(context).enqueue(uploadWork)
        }
    }
}

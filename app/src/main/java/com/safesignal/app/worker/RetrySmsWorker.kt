package com.safesignal.app.worker

import android.content.Context
import android.util.Log
import androidx.work.*
import com.safesignal.app.emergency.SmsHelper
import java.util.concurrent.TimeUnit

class RetrySmsWorker(
    private val appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    private val TAG = "RetrySmsWorker"
    private val smsHelper = SmsHelper(appContext)

    override suspend fun doWork(): Result {
        val phoneNumber = inputData.getString(KEY_PHONE_NUMBER) ?: return Result.failure()
        val message = inputData.getString(KEY_MESSAGE) ?: return Result.failure()

        var succeeded = false
        var failureException: Exception? = null

        smsHelper.sendSms(
            recipientNumber = phoneNumber,
            message = message,
            onSuccess = {
                succeeded = true
            },
            onFailure = { ex ->
                failureException = ex
            }
        )

        return if (succeeded) {
            Log.i(TAG, "Queued SMS successfully delivered to $phoneNumber")
            Result.success()
        } else {
            Log.w(TAG, "Queued SMS retry failed: ${failureException?.message}")
            Result.retry()
        }
    }

    companion object {
        const val KEY_PHONE_NUMBER = "key_phone_number"
        const val KEY_MESSAGE = "key_message"

        fun enqueue(context: Context, phoneNumber: String, message: String) {
            val data = workDataOf(
                KEY_PHONE_NUMBER to phoneNumber,
                KEY_MESSAGE to message
            )

            val retrySmsWork = OneTimeWorkRequestBuilder<RetrySmsWorker>()
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)
                .setInputData(data)
                .build()

            WorkManager.getInstance(context).enqueue(retrySmsWork)
        }
    }
}

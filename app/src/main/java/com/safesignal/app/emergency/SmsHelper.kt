package com.safesignal.app.emergency

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.telephony.SmsManager
import android.util.Log

class SmsHelper(private val context: Context) {

    private val TAG = "SmsHelper"

    fun sendSms(
        recipientNumber: String,
        message: String,
        onSuccess: (() -> Unit)? = null,
        onFailure: ((Exception) -> Unit)? = null
    ) {
        val cleanNumber = recipientNumber.replace("[^0-9+]".toRegex(), "")
        if (cleanNumber.isEmpty()) {
            Log.e(TAG, "Cannot send SMS: Recipient phone number is empty.")
            onFailure?.invoke(IllegalArgumentException("Empty phone number"))
            return
        }

        try {
            val smsManager: SmsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(SmsManager::class.java)
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }

            val parts = smsManager.divideMessage(message)
            val sentIntents = ArrayList<PendingIntent>()

            for (i in parts.indices) {
                val sentIntent = PendingIntent.getBroadcast(
                    context,
                    i,
                    Intent("SMS_SENT_ACTION"),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
                sentIntents.add(sentIntent)
            }

            smsManager.sendMultipartTextMessage(
                cleanNumber,
                null,
                parts,
                sentIntents,
                null
            )

            Log.i(TAG, "Emergency SMS dispatched to $cleanNumber: '$message'")
            onSuccess?.invoke()

        } catch (e: Exception) {
            Log.e(TAG, "SMS dispatch failed for $cleanNumber: ${e.message}")
            onFailure?.invoke(e)
        }
    }
}

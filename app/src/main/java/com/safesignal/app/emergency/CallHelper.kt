package com.safesignal.app.emergency

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log

class CallHelper(private val context: Context) {

    private val TAG = "CallHelper"

    @SuppressLint("MissingPermission")
    fun placeDirectCall(phoneNumber: String, fallbackNumber: String = "8176899218") {
        val targetNumber = if (phoneNumber.isNotBlank()) phoneNumber else fallbackNumber
        val cleanNumber = targetNumber.replace("[^0-9+]".toRegex(), "")

        try {
            val callIntent = Intent(Intent.ACTION_CALL).apply {
                data = Uri.parse("tel:$cleanNumber")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(callIntent)
            Log.i(TAG, "Direct emergency call initiated to: $cleanNumber")
        } catch (e: Exception) {
            Log.e(TAG, "Failed direct call to $cleanNumber, falling back to DIAL: ${e.message}")
            try {
                val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                    data = Uri.parse("tel:$cleanNumber")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(dialIntent)
            } catch (fallbackEx: Exception) {
                Log.e(TAG, "Failed fallback dial intent: ${fallbackEx.message}")
            }
        }
    }
}

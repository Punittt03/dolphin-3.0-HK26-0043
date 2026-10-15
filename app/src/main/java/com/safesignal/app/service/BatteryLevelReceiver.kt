package com.safesignal.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.util.Log
import com.safesignal.app.SafeSignalApplication
import com.safesignal.app.data.preferences.UserPreferences
import com.safesignal.app.emergency.SmsHelper
import com.safesignal.app.location.LocationTracker
import com.safesignal.app.worker.RetrySmsWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BatteryLevelReceiver : BroadcastReceiver() {

    private val TAG = "BatteryLevelReceiver"
    private var lastSentTimestamp = 0L

    override fun onReceive(context: Context, intent: Intent) {
        val prefs = UserPreferences.getInstance(context)
        if (!prefs.isSafeModeEnabled() || !prefs.isLowBatteryAlertEnabled()) {
            return
        }

        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val batteryPct = if (level >= 0 && scale > 0) (level * 100) / scale else -1

        // Trigger if battery is <= 15% and at least 30 minutes since last alert
        val now = System.currentTimeMillis()
        if (batteryPct in 1..15 && (now - lastSentTimestamp > 1800_000L)) {
            lastSentTimestamp = now
            Log.w(TAG, "Critical battery level reached: $batteryPct%. Sending proactive location alert...")

            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val tracker = LocationTracker(context)
                    val location = tracker.fetchFreshLocation()
                    val lat = location?.latitude ?: 0.0
                    val lon = location?.longitude ?: 0.0
                    val mapsLink = "https://maps.google.com/?q=$lat,$lon"

                    val contacts = SafeSignalApplication.instance.database.contactDao().getAllContactsList()
                    val primaryContacts = contacts.filter { it.isPrimary }.ifEmpty { contacts }

                    val smsHelper = SmsHelper(context)
                    val message = "LOW BATTERY ALERT: ${prefs.getUserName()}'s battery is at $batteryPct%. " +
                            "Last recorded location before power cutoff: $mapsLink"

                    for (contact in primaryContacts) {
                        smsHelper.sendSms(
                            recipientNumber = contact.phoneNumber,
                            message = message,
                            onFailure = {
                                RetrySmsWorker.enqueue(context, contact.phoneNumber, message)
                            }
                        )
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed sending low battery emergency SMS: ${e.message}")
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}


package com.safesignal.app.emergency

import android.content.Context
import android.location.Location
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import androidx.lifecycle.LifecycleOwner
import com.google.firebase.database.FirebaseDatabase
import com.safesignal.app.SafeSignalApplication
import com.safesignal.app.camera.EvidenceVideoRecorder
import com.safesignal.app.data.model.AlertRecord
import com.safesignal.app.data.model.AlertStatus
import com.safesignal.app.data.model.PoliceStation
import com.safesignal.app.data.model.TriggerType
import com.safesignal.app.data.preferences.UserPreferences
import com.safesignal.app.location.HaversineUtil
import com.safesignal.app.location.LocationTracker
import com.safesignal.app.worker.RetrySmsWorker
import com.safesignal.app.worker.UploadEvidenceWorker
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

sealed class EmergencyUiState {
    object Idle : EmergencyUiState()
    data class Countdown(val secondsRemaining: Int, val triggerType: TriggerType) : EmergencyUiState()
    data class ActiveAlert(val alertId: String, val policeStation: PoliceStation?, val location: Location?) : EmergencyUiState()
}

class EmergencyOrchestrator(
    private val context: Context,
    private val locationTracker: LocationTracker,
    private var lifecycleOwner: LifecycleOwner? = null
) {

    private val TAG = "EmergencyOrchestrator"
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val prefs = UserPreferences.getInstance(context)
    private val appDatabase = SafeSignalApplication.instance.database
    private val smsHelper = SmsHelper(context)
    private val callHelper = CallHelper(context)

    private val _uiState = MutableStateFlow<EmergencyUiState>(EmergencyUiState.Idle)
    val uiState: StateFlow<EmergencyUiState> = _uiState.asStateFlow()

    private var countdownJob: Job? = null
    private var liveStreamJob: Job? = null
    private var activeAlertId: String? = null
    private var evidenceRecorder: EvidenceVideoRecorder? = null

    companion object {
        @Volatile
        private var INSTANCE: EmergencyOrchestrator? = null

        fun getInstance(context: Context, locationTracker: LocationTracker? = null): EmergencyOrchestrator {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: EmergencyOrchestrator(
                    context.applicationContext,
                    locationTracker ?: LocationTracker(context.applicationContext)
                ).also { INSTANCE = it }
            }
        }
    }

    init {
        lifecycleOwner?.let { attachLifecycleOwner(it) }
    }

    fun attachLifecycleOwner(owner: LifecycleOwner) {
        this.lifecycleOwner = owner
        try {
            evidenceRecorder = EvidenceVideoRecorder(context, owner) { chunkFile, chunkIndex ->
                activeAlertId?.let { id ->
                    Log.i(TAG, "Queueing evidence chunk #$chunkIndex upload for alert $id")
                    UploadEvidenceWorker.enqueue(context, id, chunkIndex, chunkFile)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing EvidenceVideoRecorder: ${e.message}")
        }
    }

    fun triggerSos(triggerType: TriggerType) {
        if (_uiState.value is EmergencyUiState.Countdown || _uiState.value is EmergencyUiState.ActiveAlert) {
            Log.w(TAG, "SOS already in progress, ignoring duplicate trigger.")
            return
        }

        // SHIELD ENFORCEMENT: Each hazard type has its own independent shield check.
        // Fire Alert → needs Fire Shield ON | Accident → needs Accident Shield ON
        // Other sensor triggers (shake, voice, button) → need main Safe Mode ON
        when (triggerType) {
            TriggerType.FIRE_ALERT -> {
                if (!prefs.isFireShieldActive()) {
                    Log.w(TAG, "Fire Shield is OFF. FIRE_ALERT blocked.")
                    return
                }
            }
            TriggerType.ACCIDENT_CRASH -> {
                if (!prefs.isAccidentShieldActive()) {
                    Log.w(TAG, "Accident Shield is OFF. ACCIDENT_CRASH blocked.")
                    return
                }
            }
            TriggerType.BUTTON -> { /* Manual SOS button — always allowed */ }
            else -> {
                // Shake, Voice, Low Battery, BLE Relay etc. → gated on main Safe Mode
                if (!prefs.isSafeModeEnabled()) {
                    Log.w(TAG, "Safe Mode is OFF. Trigger $triggerType blocked.")
                    return
                }
            }
        }

        val totalSeconds = prefs.getCountdownSeconds()
        Log.w(TAG, "Starting SOS Countdown ($totalSeconds s) from $triggerType")

        countdownJob?.cancel()
        countdownJob = scope.launch {
            for (sec in totalSeconds downTo 1) {
                _uiState.value = EmergencyUiState.Countdown(sec, triggerType)
                vibrateTick()
                delay(1000L)
            }
            // Countdown finished without cancellation -> Fire full SOS
            executeConfirmedEmergency(triggerType)
        }
    }

    fun cancelSos() {
        if (_uiState.value is EmergencyUiState.Countdown) {
            Log.i(TAG, "User cancelled SOS countdown.")
            countdownJob?.cancel()
            vibrateCancel()
            _uiState.value = EmergencyUiState.Idle
        }
    }

    fun resolveActiveAlert() {
        val currentAlertId = activeAlertId ?: return
        scope.launch(Dispatchers.IO) {
            try {
                // Update status in Firebase
                val db = FirebaseDatabase.getInstance().reference
                db.child("active_alerts").child(currentAlertId).child("status").setValue("RESOLVED")

                // Update status in Room
                val alert = appDatabase.alertDao().getAlertById(currentAlertId)
                if (alert != null) {
                    appDatabase.alertDao().updateAlert(alert.copy(status = AlertStatus.RESOLVED))
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error resolving alert in cloud: ${e.message}")
            }
        }

        evidenceRecorder?.stopRecording()
        liveStreamJob?.cancel()
        activeAlertId = null
        _uiState.value = EmergencyUiState.Idle
        Log.i(TAG, "Active alert $currentAlertId marked as RESOLVED.")
    }

    private fun executeConfirmedEmergency(triggerType: TriggerType) {
        val alertId = UUID.randomUUID().toString().substring(0, 8).uppercase()
        activeAlertId = alertId
        Log.e(TAG, "🚨 EXECUTING CONFIRMED EMERGENCY SOS: ID=$alertId ($triggerType)")

        scope.launch(Dispatchers.IO) {
            // 1. Fetch current GPS location (or offline cached point)
            val location = locationTracker.fetchFreshLocation()
            val lat = location?.latitude ?: 0.0
            val lon = location?.longitude ?: 0.0
            val accuracy = location?.accuracy ?: 0f

            // 2. Offline lookup for nearest police station (Room + Haversine)
            val allStations = appDatabase.policeStationDao().getAllStations()
            val nearestPair = HaversineUtil.findNearestPoliceStation(lat, lon, allStations)
            val nearestStation = nearestPair?.first
            val distanceKm = nearestPair?.second ?: 0.0

            withContext(Dispatchers.Main) {
                _uiState.value = EmergencyUiState.ActiveAlert(alertId, nearestStation, location)
            }

            // 3. Prepare Links
            val typeParam = when (triggerType) {
                TriggerType.FIRE_ALERT -> "fire"
                TriggerType.ACCIDENT_CRASH -> "accident"
                TriggerType.ROUTE_DEVIATION -> "route_deviation"
                TriggerType.UNUSUAL_STOP -> "unusual_stop"
                TriggerType.OFFLINE_BLE_RELAY -> "ble_relay"
                else -> "sos"
            }
            val googleMapsLink = "https://maps.google.com/?q=$lat,$lon"
            val webTrackingUrl = "https://safesignal-app.web.app/track.html?alertId=$alertId&type=$typeParam"

            val userName = prefs.getUserName()
            val sosSmsBody = when (triggerType) {
                TriggerType.FIRE_ALERT -> "🔥 FIRE EMERGENCY: $userName reported a FIRE hazard! Immediate Fire Brigade assistance required! Location: $googleMapsLink | Live Tracking: $webTrackingUrl | Alert ID: $alertId"
                TriggerType.ACCIDENT_CRASH -> "🚗 CRITICAL ACCIDENT: Severe crash/collision detected for $userName! Immediate Medical & Ambulance response needed! Location: $googleMapsLink | Live Tracking: $webTrackingUrl | Alert ID: $alertId"
                TriggerType.ROUTE_DEVIATION -> "🚨 SAFE WALK ROUTE DEVIATION: $userName deviated significantly (>500m) from their expected route! Driver took wrong/suspicious turn. Location: $googleMapsLink | Live Tracking: $webTrackingUrl | Alert ID: $alertId"
                TriggerType.UNUSUAL_STOP -> "⚠️ [SAFE WALK NOTICE] $userName's vehicle has stopped/paused in transit for over 3 minutes. (Sent to trusted family only — Police NOT called). Please check in! Location: $googleMapsLink | Live Tracking: $webTrackingUrl | Alert ID: $alertId"
                TriggerType.OFFLINE_BLE_RELAY -> "🚨 OFFLINE SOS (BLE MESH): Trapped distress signal for $userName relayed by nearby phone! Location: $googleMapsLink | Live Tracking: $webTrackingUrl | Alert ID: $alertId"
                else -> "EMERGENCY SOS: $userName needs immediate help! Location: $googleMapsLink | Live Tracking: $webTrackingUrl | Alert ID: $alertId"
            }

            // 4. Send SMS to all trusted contacts & police (Priority 1: works on weakest network)
            val contacts = appDatabase.contactDao().getAllContactsList()
            var smsCount = 0

            for (contact in contacts) {
                smsHelper.sendSms(
                    recipientNumber = contact.phoneNumber,
                    message = sosSmsBody,
                    onSuccess = { smsCount++ },
                    onFailure = {
                        // Network weak/failed -> Enqueue for automatic background retry
                        RetrySmsWorker.enqueue(context, contact.phoneNumber, sosSmsBody)
                    }
                )
            }

            // Determine target helpline to call based on trigger type
            val emergencyPhone = when (triggerType) {
                TriggerType.FIRE_ALERT -> prefs.getFireHelpline().ifBlank { "101" }
                TriggerType.ACCIDENT_CRASH -> prefs.getAmbulanceHelpline().ifBlank { "108" }
                TriggerType.UNUSUAL_STOP -> "" // Destination in-transit stop: Notify trusted contacts only, DO NOT alert/call police
                else -> {
                    val configuredPhone = prefs.getDefaultPolicePhone()
                    if (configuredPhone.isNotBlank()) configuredPhone else (nearestStation?.phoneNumber ?: "8176899218")
                }
            }

            if (emergencyPhone.isNotBlank()) {
                val serviceLabel = when (triggerType) {
                    TriggerType.FIRE_ALERT -> "FIRE BRIGADE ALERT"
                    TriggerType.ACCIDENT_CRASH -> "ROAD TRAUMA / AMBULANCE ALERT"
                    else -> "POLICE EMERGENCY ALERT"
                }
                val helplineSms = "$serviceLabel: Citizen $userName in distress! Location: $googleMapsLink | Track: $webTrackingUrl"
                smsHelper.sendSms(
                    recipientNumber = emergencyPhone,
                    message = helplineSms,
                    onFailure = {
                        RetrySmsWorker.enqueue(context, emergencyPhone, helplineSms)
                    }
                )
            }

            // 5. Place direct phone call to appropriate emergency helpline (Fire 101, Ambulance 108, or Police)
            if (emergencyPhone.isNotBlank()) {
                withContext(Dispatchers.Main) {
                    callHelper.placeDirectCall(emergencyPhone, fallbackNumber = "8176899218")
                }
            }

            // 6. Push initial alert info to Firebase Realtime Database
            val alertData = hashMapOf(
                "alertId" to alertId,
                "userName" to userName,
                "timestamp" to System.currentTimeMillis(),
                "latitude" to lat,
                "longitude" to lon,
                "accuracy" to accuracy,
                "status" to "ACTIVE",
                "alertType" to when (triggerType) {
                    TriggerType.FIRE_ALERT -> "FIRE"
                    TriggerType.ACCIDENT_CRASH -> "ACCIDENT"
                    TriggerType.ROUTE_DEVIATION -> "ROUTE_DEVIATION"
                    TriggerType.UNUSUAL_STOP -> "UNUSUAL_STOP"
                    TriggerType.OFFLINE_BLE_RELAY -> "BLE_RELAY"
                    else -> "SOS"
                },
                "nearestPoliceStation" to (nearestStation?.name ?: "Demo Security Control"),
                "emergencyPhone" to emergencyPhone,
                "policePhone" to emergencyPhone,
                "distanceToPoliceKm" to distanceKm,
                "webTrackingUrl" to webTrackingUrl
            )

            try {
                val dbRef = FirebaseDatabase.getInstance().reference
                dbRef.child("active_alerts").child(alertId).setValue(alertData)
                // Trigger email dispatcher node for Firebase Cloud Functions
                dbRef.child("email_triggers").child(alertId).setValue(
                    mapOf(
                        "alertId" to alertId,
                        "userName" to userName,
                        "locationLink" to googleMapsLink,
                        "webTrackingUrl" to webTrackingUrl,
                        "familyEmails" to contacts.map { it.email }.filter { it.isNotBlank() }
                    )
                )
            } catch (e: Exception) {
                Log.e(TAG, "Failed pushing initial alert to Firebase: ${e.message}")
            }

            // 7. Save Alert Record to local Room DB
            val alertRecord = AlertRecord(
                alertId = alertId,
                timestamp = System.currentTimeMillis(),
                triggerType = triggerType,
                latitude = lat,
                longitude = lon,
                accuracy = accuracy,
                status = AlertStatus.ACTIVE_STREAMING,
                smsSentCount = smsCount,
                callPlacedTo = emergencyPhone,
                liveTrackingUrl = webTrackingUrl,
                nearestPoliceStationName = when (triggerType) {
                    TriggerType.FIRE_ALERT -> "Fire Brigade Station ($emergencyPhone)"
                    TriggerType.ACCIDENT_CRASH -> "Trauma Ambulance ($emergencyPhone)"
                    TriggerType.ROUTE_DEVIATION -> "Safe Walk Route Monitor"
                    TriggerType.UNUSUAL_STOP -> "Trusted Contacts Only (Police Not Notified)"
                    TriggerType.OFFLINE_BLE_RELAY -> "BLE Mesh Neighbor Node"
                    else -> nearestStation?.name ?: "Demo Security Station"
                }
            )
            appDatabase.alertDao().insertAlert(alertRecord)

            // 8. Start CameraX Video + Audio chunk recording
            withContext(Dispatchers.Main) {
                evidenceRecorder?.startRecording(alertId)
            }

            // 9. Start continuous live location streaming to Firebase
            startLiveLocationStreaming(alertId)

            // 10. Broadcast via Bluetooth Low Energy Mesh Relay (offline failsafe)
            if (prefs.isBleMeshEnabled()) {
                try {
                    val blePacket = com.safesignal.app.mesh.BleSosPacket(
                        alertId = alertId,
                        userName = userName,
                        latitude = lat,
                        longitude = lon,
                        timestamp = System.currentTimeMillis(),
                        triggerType = triggerType.name,
                        emergencyPhone = emergencyPhone,
                        note = when (triggerType) {
                            TriggerType.ROUTE_DEVIATION -> "Safe Walk Route Deviation"
                            TriggerType.UNUSUAL_STOP -> "Safe Walk Unusual Stop"
                            else -> "Emergency Distress Signal"
                        }
                    )
                    com.safesignal.app.mesh.BleMeshRelayManager.getInstance(context).broadcastSosPacket(blePacket)
                } catch (e: Exception) {
                    Log.e(TAG, "BLE Mesh broadcast warning: ${e.message}")
                }
            }
        }
    }

    private fun startLiveLocationStreaming(alertId: String) {
        liveStreamJob?.cancel()
        liveStreamJob = scope.launch(Dispatchers.IO) {
            try {
                val db = FirebaseDatabase.getInstance().reference.child("active_alerts").child(alertId).child("live_points")
                locationTracker.currentLocation.collect { location ->
                    location?.let { loc ->
                        try {
                            val point = mapOf(
                                "timestamp" to System.currentTimeMillis(),
                                "latitude" to loc.latitude,
                                "longitude" to loc.longitude,
                                "accuracy" to loc.accuracy,
                                "speed" to loc.speed
                            )
                            db.push().setValue(point)
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed pushing location point: ${e.message}")
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Firebase live stream init warning: ${e.message}")
            }
        }
    }

    private fun vibrateTick() {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(200)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Vibration failed: ${e.message}")
        }
    }

    private fun vibrateCancel() {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 100, 80, 100), -1))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Vibration failed: ${e.message}")
        }
    }
}

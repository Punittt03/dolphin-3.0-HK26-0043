package com.safesignal.app.data.preferences

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class UserPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("safesignal_prefs", Context.MODE_PRIVATE)

    private val _safeModeState = MutableStateFlow(isSafeModeEnabled())
    val safeModeState: StateFlow<Boolean> = _safeModeState.asStateFlow()

    private val _fireShieldState = MutableStateFlow(isFireShieldActive())
    val fireShieldState: StateFlow<Boolean> = _fireShieldState.asStateFlow()

    private val _accidentShieldState = MutableStateFlow(isAccidentShieldActive())
    val accidentShieldState: StateFlow<Boolean> = _accidentShieldState.asStateFlow()

    companion object {
        private const val KEY_SAFE_MODE = "key_safe_mode"
        private const val KEY_TRIGGER_PHRASE = "key_trigger_phrase"
        private const val KEY_CANCEL_PHRASE = "key_cancel_phrase"
        private const val KEY_SHAKE_ENABLED = "key_shake_enabled"
        private const val KEY_VOICE_ENABLED = "key_voice_enabled"
        private const val KEY_LOW_BATTERY_ALERT = "key_low_battery_alert"
        private const val KEY_COUNTDOWN_SECONDS = "key_countdown_seconds"
        private const val KEY_USER_NAME = "key_user_name"
        private const val KEY_DEFAULT_POLICE_PHONE = "key_default_police_phone"
        private const val KEY_DEFAULT_FIRE_PHONE = "key_default_fire_phone"
        private const val KEY_DEFAULT_AMBULANCE_PHONE = "key_default_ambulance_phone"
        private const val KEY_SHAKE_THRESHOLD = "key_shake_threshold"
        private const val KEY_CRASH_DETECTION_ENABLED = "key_crash_detection_enabled"
        private const val KEY_CRASH_SENSITIVITY = "key_crash_sensitivity"
        private const val KEY_FIRE_ALERT_ENABLED = "key_fire_alert_enabled"
        private const val KEY_VOICE_LANGUAGE = "key_voice_language"
        private const val KEY_ROUTE_DEVIATION_THRESHOLD = "key_route_deviation_threshold"
        private const val KEY_UNUSUAL_STOP_MINUTES = "key_unusual_stop_minutes"
        private const val KEY_BLE_MESH_ENABLED = "key_ble_mesh_enabled"
        private const val KEY_SAFE_WALK_ACTIVE = "key_safe_walk_active"
        private const val KEY_FIRE_SHIELD_ACTIVE = "key_fire_shield_active"
        private const val KEY_ACCIDENT_SHIELD_ACTIVE = "key_accident_shield_active"

        @Volatile
        private var INSTANCE: UserPreferences? = null

        fun getInstance(context: Context): UserPreferences {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: UserPreferences(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    fun isSafeModeEnabled(): Boolean = prefs.getBoolean(KEY_SAFE_MODE, false)

    fun setSafeModeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SAFE_MODE, enabled).apply()
        _safeModeState.value = enabled
    }

    fun getTriggerPhrase(): String = prefs.getString(KEY_TRIGGER_PHRASE, "help help") ?: "help help"

    fun setTriggerPhrase(phrase: String) {
        prefs.edit().putString(KEY_TRIGGER_PHRASE, phrase.trim().lowercase()).apply()
    }

    fun getCancelPhrase(): String = prefs.getString(KEY_CANCEL_PHRASE, "i am safe") ?: "i am safe"

    fun setCancelPhrase(phrase: String) {
        prefs.edit().putString(KEY_CANCEL_PHRASE, phrase.trim().lowercase()).apply()
    }

    fun isShakeDetectionEnabled(): Boolean = prefs.getBoolean(KEY_SHAKE_ENABLED, true)

    fun setShakeDetectionEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SHAKE_ENABLED, enabled).apply()
    }

    fun isVoiceDetectionEnabled(): Boolean = prefs.getBoolean(KEY_VOICE_ENABLED, true)

    fun setVoiceDetectionEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_VOICE_ENABLED, enabled).apply()
    }

    fun isLowBatteryAlertEnabled(): Boolean = prefs.getBoolean(KEY_LOW_BATTERY_ALERT, true)

    fun setLowBatteryAlertEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LOW_BATTERY_ALERT, enabled).apply()
    }

    fun getCountdownSeconds(): Int = prefs.getInt(KEY_COUNTDOWN_SECONDS, 5)

    fun setCountdownSeconds(seconds: Int) {
        prefs.edit().putInt(KEY_COUNTDOWN_SECONDS, seconds).apply()
    }

    fun getUserName(): String = prefs.getString(KEY_USER_NAME, "User") ?: "User"

    fun setUserName(name: String) {
        prefs.edit().putString(KEY_USER_NAME, name).apply()
    }

    fun getDefaultPolicePhone(): String = prefs.getString(KEY_DEFAULT_POLICE_PHONE, "8176899218") ?: "8176899218"

    fun setDefaultPolicePhone(phone: String) {
        prefs.edit().putString(KEY_DEFAULT_POLICE_PHONE, phone.trim()).apply()
    }

    fun getFireHelpline(): String = prefs.getString(KEY_DEFAULT_FIRE_PHONE, "101") ?: "101"

    fun setFireHelpline(phone: String) {
        prefs.edit().putString(KEY_DEFAULT_FIRE_PHONE, phone.trim()).apply()
    }

    fun getAmbulanceHelpline(): String = prefs.getString(KEY_DEFAULT_AMBULANCE_PHONE, "108") ?: "108"

    fun setAmbulanceHelpline(phone: String) {
        prefs.edit().putString(KEY_DEFAULT_AMBULANCE_PHONE, phone.trim()).apply()
    }

    fun isCrashDetectionEnabled(): Boolean = prefs.getBoolean(KEY_CRASH_DETECTION_ENABLED, true)

    fun setCrashDetectionEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_CRASH_DETECTION_ENABLED, enabled).apply()
    }

    fun getCrashSensitivity(): Float = prefs.getFloat(KEY_CRASH_SENSITIVITY, 24.0f)

    fun setCrashSensitivity(sensitivity: Float) {
        prefs.edit().putFloat(KEY_CRASH_SENSITIVITY, sensitivity).apply()
    }

    fun isFireAlertEnabled(): Boolean = prefs.getBoolean(KEY_FIRE_ALERT_ENABLED, true)

    fun setFireAlertEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_FIRE_ALERT_ENABLED, enabled).apply()
    }

    fun getShakeThreshold(): Float = prefs.getFloat(KEY_SHAKE_THRESHOLD, 8.5f)

    fun setShakeThreshold(threshold: Float) {
        prefs.edit().putFloat(KEY_SHAKE_THRESHOLD, threshold).apply()
    }

    fun getVoiceLanguage(): String = prefs.getString(KEY_VOICE_LANGUAGE, "ALL") ?: "ALL"

    fun setVoiceLanguage(languageCode: String) {
        prefs.edit().putString(KEY_VOICE_LANGUAGE, languageCode).apply()
    }

    fun getRouteDeviationThreshold(): Float = prefs.getFloat(KEY_ROUTE_DEVIATION_THRESHOLD, 500f)

    fun setRouteDeviationThreshold(thresholdMeters: Float) {
        prefs.edit().putFloat(KEY_ROUTE_DEVIATION_THRESHOLD, thresholdMeters).apply()
    }

    fun getUnusualStopMinutes(): Int = prefs.getInt(KEY_UNUSUAL_STOP_MINUTES, 3)

    fun setUnusualStopMinutes(minutes: Int) {
        prefs.edit().putInt(KEY_UNUSUAL_STOP_MINUTES, minutes).apply()
    }

    fun isBleMeshEnabled(): Boolean = prefs.getBoolean(KEY_BLE_MESH_ENABLED, true)

    fun setBleMeshEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BLE_MESH_ENABLED, enabled).apply()
    }

    fun isSafeWalkActive(): Boolean = prefs.getBoolean(KEY_SAFE_WALK_ACTIVE, false)

    fun setSafeWalkActive(active: Boolean) {
        prefs.edit().putBoolean(KEY_SAFE_WALK_ACTIVE, active).apply()
    }

    // ── Fire Shield (independent from Safe Mode & Accident Shield) ──────────
    fun isFireShieldActive(): Boolean = prefs.getBoolean(KEY_FIRE_SHIELD_ACTIVE, false)

    /** Turning Fire ON → Accident automatically turns OFF (mutual exclusion). */
    fun setFireShieldActive(active: Boolean) {
        prefs.edit()
            .putBoolean(KEY_FIRE_SHIELD_ACTIVE, active)
            .apply { if (active) putBoolean(KEY_ACCIDENT_SHIELD_ACTIVE, false) }
            .apply()
        _fireShieldState.value = active
        if (active) _accidentShieldState.value = false
    }

    // ── Accident Shield (independent from Safe Mode & Fire Shield) ──────────
    fun isAccidentShieldActive(): Boolean = prefs.getBoolean(KEY_ACCIDENT_SHIELD_ACTIVE, false)

    /** Turning Accident ON → Fire automatically turns OFF (mutual exclusion). */
    fun setAccidentShieldActive(active: Boolean) {
        prefs.edit()
            .putBoolean(KEY_ACCIDENT_SHIELD_ACTIVE, active)
            .apply { if (active) putBoolean(KEY_FIRE_SHIELD_ACTIVE, false) }
            .apply()
        _accidentShieldState.value = active
        if (active) _fireShieldState.value = false
    }

    fun getMeshNodeId(): String {
        var id = prefs.getString("key_mesh_node_id", null)
        if (id.isNullOrBlank()) {
            val randomSuffix = (1000..9999).random()
            id = "SafeNode-$randomSuffix"
            prefs.edit().putString("key_mesh_node_id", id).apply()
        }
        return id
    }
}

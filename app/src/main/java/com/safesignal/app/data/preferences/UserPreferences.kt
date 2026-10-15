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
        private const val KEY_SHAKE_THRESHOLD = "key_shake_threshold"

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

    fun getShakeThreshold(): Float = prefs.getFloat(KEY_SHAKE_THRESHOLD, 8.5f)

    fun setShakeThreshold(threshold: Float) {
        prefs.edit().putFloat(KEY_SHAKE_THRESHOLD, threshold).apply()
    }
}

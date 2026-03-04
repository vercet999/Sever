package com.thevercet.sever.data.repository

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _resetHour = MutableStateFlow(prefs.getInt(KEY_RESET_HOUR, 0))
    val resetHour = _resetHour.asStateFlow()

    private val _resetMinute = MutableStateFlow(prefs.getInt(KEY_RESET_MINUTE, 0))
    val resetMinute = _resetMinute.asStateFlow()

    private val _biometricLock = MutableStateFlow(prefs.getBoolean(KEY_BIOMETRIC_LOCK, false))
    val biometricLock = _biometricLock.asStateFlow()

    private val _passcode = MutableStateFlow(prefs.getString(KEY_PASSCODE, null))
    val passcode = _passcode.asStateFlow()

    private val _passcodeResetStart = MutableStateFlow(prefs.getLong(KEY_PASSCODE_RESET_START, 0L))
    val passcodeResetStart = _passcodeResetStart.asStateFlow()

    private val preferenceChangeListener = SharedPreferences.OnSharedPreferenceChangeListener { sharedPreferences, key ->
        when (key) {
            KEY_RESET_HOUR -> _resetHour.value = sharedPreferences.getInt(key, 0)
            KEY_RESET_MINUTE -> _resetMinute.value = sharedPreferences.getInt(key, 0)
            KEY_BIOMETRIC_LOCK -> _biometricLock.value = sharedPreferences.getBoolean(key, false)
            KEY_PASSCODE -> _passcode.value = sharedPreferences.getString(key, null)
            KEY_PASSCODE_RESET_START -> _passcodeResetStart.value = sharedPreferences.getLong(key, 0L)
        }
    }

    init {
        prefs.registerOnSharedPreferenceChangeListener(preferenceChangeListener)
    }

    fun setResetTime(hour: Int, minute: Int) {
        prefs.edit()
            .putInt(KEY_RESET_HOUR, hour)
            .putInt(KEY_RESET_MINUTE, minute)
            .apply()
    }

    fun setBiometricLock(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BIOMETRIC_LOCK, enabled).apply()
    }

    fun setPasscode(code: String?) {
        prefs.edit().putString(KEY_PASSCODE, code).apply()
    }

    fun setLastActiveTime(timestamp: Long) {
        prefs.edit().putLong(KEY_LAST_ACTIVE_TIME, timestamp).apply()
    }

    fun getLastActiveTime(): Long {
        return prefs.getLong(KEY_LAST_ACTIVE_TIME, 0L)
    }

    fun startPasscodeResetCountdown() {
        prefs.edit().putLong(KEY_PASSCODE_RESET_START, System.currentTimeMillis()).apply()
    }

    fun clearPasscodeResetCountdown() {
        prefs.edit().remove(KEY_PASSCODE_RESET_START).apply()
    }

    companion object {
        private const val PREFS_NAME = "sever_settings"
        private const val KEY_RESET_HOUR = "reset_hour"
        private const val KEY_RESET_MINUTE = "reset_minute"
        private const val KEY_BIOMETRIC_LOCK = "biometric_lock"
        private const val KEY_PASSCODE = "passcode"
        private const val KEY_LAST_ACTIVE_TIME = "last_active_time"
        private const val KEY_PASSCODE_RESET_START = "passcode_reset_start"
        const val PASSCODE_RESET_DURATION_MS = 12 * 60 * 60 * 1000L // 12 hours
    }
}
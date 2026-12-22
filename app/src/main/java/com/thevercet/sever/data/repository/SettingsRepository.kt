package com.thevercet.sever.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.thevercet.sever.domain.model.JudgementMode
import com.thevercet.sever.ui.theme.AccentPreset
import com.thevercet.sever.ui.theme.FontScalePreset
import com.thevercet.sever.ui.theme.ThemeMode
import com.thevercet.sever.util.PasscodeHasher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository(
    private val prefs: SharedPreferences
) {
    private val _resetHour = MutableStateFlow(prefs.getInt(KEY_RESET_HOUR, 0))
    val resetHour = _resetHour.asStateFlow()

    private val _resetMinute = MutableStateFlow(prefs.getInt(KEY_RESET_MINUTE, 0))
    val resetMinute = _resetMinute.asStateFlow()

    private val _biometricLock = MutableStateFlow(prefs.getBoolean(KEY_BIOMETRIC_LOCK, false))
    val biometricLock = _biometricLock.asStateFlow()

    private val _passcodeHash = MutableStateFlow(readPasscodeHash())
    val passcodeHash = _passcodeHash.asStateFlow()

    private val _passcodeResetStart = MutableStateFlow(prefs.getLong(KEY_PASSCODE_RESET_START, 0L))
    val passcodeResetStart = _passcodeResetStart.asStateFlow()

    private val _judgementMode = MutableStateFlow(readJudgementMode())
    val judgementMode = _judgementMode.asStateFlow()

    private val _showFailureOnWidgets = MutableStateFlow(prefs.getBoolean(KEY_SHOW_FAILURE_ON_WIDGETS, true))
    val showFailureOnWidgets = _showFailureOnWidgets.asStateFlow()

    private val _showFailureNotifications = MutableStateFlow(prefs.getBoolean(KEY_SHOW_FAILURE_NOTIFICATIONS, true))
    val showFailureNotifications = _showFailureNotifications.asStateFlow()

    private val _realityChecks = MutableStateFlow(prefs.getBoolean(KEY_REALITY_CHECKS, true))
    val realityChecks = _realityChecks.asStateFlow()

    private val _usageWarnings = MutableStateFlow(prefs.getBoolean(KEY_USAGE_WARNINGS, true))
    val usageWarnings = _usageWarnings.asStateFlow()

    private val _yearCountdownEnabled = MutableStateFlow(prefs.getBoolean(KEY_YEAR_COUNTDOWN_ENABLED, false))
    val yearCountdownEnabled = _yearCountdownEnabled.asStateFlow()

    private val _defaultDailyCapMinutes = MutableStateFlow(prefs.getInt(KEY_DEFAULT_DAILY_CAP_MINUTES, DEFAULT_DAILY_CAP_MINUTES))
    val defaultDailyCapMinutes = _defaultDailyCapMinutes.asStateFlow()

    private val _disciplineScore = MutableStateFlow(prefs.getInt(KEY_DISCIPLINE_SCORE, DEFAULT_DISCIPLINE_SCORE))
    val disciplineScore = _disciplineScore.asStateFlow()

    private val _overrideBlockedUntil = MutableStateFlow(prefs.getLong(KEY_OVERRIDE_BLOCKED_UNTIL, 0L))
    val overrideBlockedUntil = _overrideBlockedUntil.asStateFlow()

    private val _lockdownUntil = MutableStateFlow(prefs.getLong(KEY_LOCKDOWN_UNTIL, 0L))
    val lockdownUntil = _lockdownUntil.asStateFlow()

    private val _pendingScreenTimePenaltyMinutes = MutableStateFlow(prefs.getInt(KEY_PENDING_SCREEN_TIME_PENALTY_MINUTES, 0))
    val pendingScreenTimePenaltyMinutes = _pendingScreenTimePenaltyMinutes.asStateFlow()

    private val _lastJudgeEvent = MutableStateFlow(readLastJudgeEvent())
    val lastJudgeEvent = _lastJudgeEvent.asStateFlow()

    private val _lastJudgeCycle = MutableStateFlow(prefs.getLong(KEY_LAST_JUDGE_CYCLE, 0L))
    val lastJudgeCycle = _lastJudgeCycle.asStateFlow()

    private val _themeMode = MutableStateFlow(ThemeMode.fromName(prefs.getString(KEY_THEME_MODE, null)))
    val themeMode = _themeMode.asStateFlow()

    private val _accentPreset = MutableStateFlow(AccentPreset.fromName(prefs.getString(KEY_ACCENT_PRESET, null)))
    val accentPreset = _accentPreset.asStateFlow()

    private val _fontScalePreset = MutableStateFlow(FontScalePreset.fromName(prefs.getString(KEY_FONT_SCALE_PRESET, null)))
    val fontScalePreset = _fontScalePreset.asStateFlow()

    private val preferenceChangeListener = SharedPreferences.OnSharedPreferenceChangeListener { sharedPreferences, key ->
        when (key) {
            KEY_RESET_HOUR -> _resetHour.value = sharedPreferences.getInt(key, 0)
            KEY_RESET_MINUTE -> _resetMinute.value = sharedPreferences.getInt(key, 0)
            KEY_BIOMETRIC_LOCK -> _biometricLock.value = sharedPreferences.getBoolean(key, false)
            KEY_PASSCODE -> _passcodeHash.value = sharedPreferences.getString(key, null)
            KEY_PASSCODE_RESET_START -> _passcodeResetStart.value = sharedPreferences.getLong(key, 0L)
            KEY_JUDGEMENT_MODE -> _judgementMode.value = readJudgementMode()
            KEY_SHOW_FAILURE_ON_WIDGETS -> _showFailureOnWidgets.value = sharedPreferences.getBoolean(key, true)
            KEY_SHOW_FAILURE_NOTIFICATIONS -> _showFailureNotifications.value = sharedPreferences.getBoolean(key, true)
            KEY_REALITY_CHECKS -> _realityChecks.value = sharedPreferences.getBoolean(key, true)
            KEY_USAGE_WARNINGS -> _usageWarnings.value = sharedPreferences.getBoolean(key, true)
            KEY_YEAR_COUNTDOWN_ENABLED -> _yearCountdownEnabled.value = sharedPreferences.getBoolean(key, false)
            KEY_DEFAULT_DAILY_CAP_MINUTES -> _defaultDailyCapMinutes.value =
                sharedPreferences.getInt(key, DEFAULT_DAILY_CAP_MINUTES)
            KEY_DISCIPLINE_SCORE -> _disciplineScore.value =
                sharedPreferences.getInt(key, DEFAULT_DISCIPLINE_SCORE)
            KEY_OVERRIDE_BLOCKED_UNTIL -> _overrideBlockedUntil.value =
                sharedPreferences.getLong(key, 0L)
            KEY_LOCKDOWN_UNTIL -> _lockdownUntil.value =
                sharedPreferences.getLong(key, 0L)
            KEY_PENDING_SCREEN_TIME_PENALTY_MINUTES -> _pendingScreenTimePenaltyMinutes.value =
                sharedPreferences.getInt(key, 0)
            KEY_LAST_JUDGE_EVENT -> _lastJudgeEvent.value = readLastJudgeEvent()
            KEY_LAST_JUDGE_CYCLE -> _lastJudgeCycle.value = sharedPreferences.getLong(key, 0L)
            KEY_THEME_MODE -> _themeMode.value = ThemeMode.fromName(sharedPreferences.getString(key, null))
            KEY_ACCENT_PRESET -> _accentPreset.value = AccentPreset.fromName(sharedPreferences.getString(key, null))
            KEY_FONT_SCALE_PRESET -> _fontScalePreset.value = FontScalePreset.fromName(sharedPreferences.getString(key, null))
        }
    }

    init {
        prefs.registerOnSharedPreferenceChangeListener(preferenceChangeListener)
    }

    private fun readLastJudgeEvent(): String? = prefs.getString(KEY_LAST_JUDGE_EVENT, null)

    private fun readJudgementMode(): JudgementMode {
        val stored = prefs.getString(KEY_JUDGEMENT_MODE, JudgementMode.RUTHLESS.name)
        return JudgementMode.entries.firstOrNull { it.name == stored } ?: JudgementMode.RUTHLESS
    }

    /**
     * Reads the stored passcode hash. Legacy plaintext passcodes are migrated in place
     * so existing installs keep working without ever keeping the raw PIN on disk.
     */
    private fun readPasscodeHash(): String? {
        val stored = prefs.getString(KEY_PASSCODE, null)
        if (stored.isNullOrEmpty()) return null
        if (PasscodeHasher.isHashed(stored)) return stored
        val hashed = PasscodeHasher.hash(stored)
        prefs.edit().putString(KEY_PASSCODE, hashed).apply()
        return hashed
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
        if (code.isNullOrEmpty()) {
            _passcodeHash.value = null
            prefs.edit().remove(KEY_PASSCODE).apply()
        } else {
            val hashed = PasscodeHasher.hash(code)
            _passcodeHash.value = hashed
            prefs.edit().putString(KEY_PASSCODE, hashed).apply()
        }
    }

    fun hasPasscode(): Boolean = !_passcodeHash.value.isNullOrEmpty()

    fun verifyPasscode(input: String): Boolean = PasscodeHasher.verify(input, _passcodeHash.value)

    fun setJudgementMode(mode: JudgementMode) {
        prefs.edit().putString(KEY_JUDGEMENT_MODE, mode.name).apply()
    }

    fun setShowFailureOnWidgets(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_FAILURE_ON_WIDGETS, enabled).apply()
    }

    fun setShowFailureNotifications(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_FAILURE_NOTIFICATIONS, enabled).apply()
    }

    fun setRealityChecks(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_REALITY_CHECKS, enabled).apply()
    }

    fun setUsageWarnings(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_USAGE_WARNINGS, enabled).apply()
    }

    fun setYearCountdownEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_YEAR_COUNTDOWN_ENABLED, enabled).apply()
    }

    fun setDefaultDailyCapMinutes(minutes: Int) {
        val safeMinutes = minutes.coerceIn(1, 1440)
        prefs.edit().putInt(KEY_DEFAULT_DAILY_CAP_MINUTES, safeMinutes).apply()
    }

    fun adjustDisciplineScore(delta: Int): Int {
        val updated = (_disciplineScore.value + delta).coerceIn(0, 100)
        prefs.edit().putInt(KEY_DISCIPLINE_SCORE, updated).apply()
        return updated
    }

    fun setDisciplineScore(score: Int) {
        prefs.edit().putInt(KEY_DISCIPLINE_SCORE, score.coerceIn(0, 100)).apply()
    }

    fun blockOverridesUntil(timestamp: Long) {
        val until = maxOf(_overrideBlockedUntil.value, timestamp)
        prefs.edit().putLong(KEY_OVERRIDE_BLOCKED_UNTIL, until).apply()
    }

    fun isOverrideBlocked(now: Long = System.currentTimeMillis()): Boolean {
        return _overrideBlockedUntil.value > now
    }

    fun setLockdownUntil(timestamp: Long) {
        val until = maxOf(_lockdownUntil.value, timestamp)
        prefs.edit().putLong(KEY_LOCKDOWN_UNTIL, until).apply()
    }

    fun isLockdownActive(now: Long = System.currentTimeMillis()): Boolean {
        return _lockdownUntil.value > now
    }

    fun addPendingScreenTimePenalty(minutes: Int) {
        if (minutes <= 0) return
        val updated = (_pendingScreenTimePenaltyMinutes.value + minutes).coerceIn(0, 1440)
        prefs.edit().putInt(KEY_PENDING_SCREEN_TIME_PENALTY_MINUTES, updated).apply()
    }

    fun consumePendingScreenTimePenalty(): Int {
        val minutes = _pendingScreenTimePenaltyMinutes.value
        if (minutes > 0) {
            prefs.edit().putInt(KEY_PENDING_SCREEN_TIME_PENALTY_MINUTES, 0).apply()
        }
        return minutes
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

    fun recordJudgeEvent(signal: String, cycleDay: Long) {
        prefs.edit()
            .putString(KEY_LAST_JUDGE_EVENT, signal)
            .putLong(KEY_LAST_JUDGE_CYCLE, cycleDay)
            .apply()
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    fun setAccentPreset(preset: AccentPreset) {
        prefs.edit().putString(KEY_ACCENT_PRESET, preset.name).apply()
    }

    fun setFontScalePreset(preset: FontScalePreset) {
        prefs.edit().putString(KEY_FONT_SCALE_PRESET, preset.name).apply()
    }

    fun clearPasscodeResetCountdown() {
        prefs.edit().remove(KEY_PASSCODE_RESET_START).apply()
    }

    companion object {
        const val PREFS_NAME = "sever_settings"
        fun create(context: Context): SettingsRepository =
            SettingsRepository(context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE))
        private const val KEY_RESET_HOUR = "reset_hour"
        private const val KEY_RESET_MINUTE = "reset_minute"
        private const val KEY_BIOMETRIC_LOCK = "biometric_lock"
        private const val KEY_PASSCODE = "passcode"
        private const val KEY_LAST_ACTIVE_TIME = "last_active_time"
        private const val KEY_PASSCODE_RESET_START = "passcode_reset_start"
        private const val KEY_JUDGEMENT_MODE = "judgement_mode"
        private const val KEY_SHOW_FAILURE_ON_WIDGETS = "show_failure_on_widgets"
        private const val KEY_SHOW_FAILURE_NOTIFICATIONS = "show_failure_notifications"
        private const val KEY_REALITY_CHECKS = "reality_checks"
        private const val KEY_USAGE_WARNINGS = "usage_warnings"
        private const val KEY_YEAR_COUNTDOWN_ENABLED = "year_countdown_enabled"
        private const val KEY_DEFAULT_DAILY_CAP_MINUTES = "default_daily_cap_minutes"
        private const val KEY_DISCIPLINE_SCORE = "discipline_score"
        private const val KEY_OVERRIDE_BLOCKED_UNTIL = "override_blocked_until"
        private const val KEY_LOCKDOWN_UNTIL = "lockdown_until"
        private const val KEY_PENDING_SCREEN_TIME_PENALTY_MINUTES = "pending_screen_time_penalty_minutes"
        private const val KEY_LAST_JUDGE_EVENT = "last_judge_event"
        private const val KEY_LAST_JUDGE_CYCLE = "last_judge_cycle"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_ACCENT_PRESET = "accent_preset"
        private const val KEY_FONT_SCALE_PRESET = "font_scale_preset"
        const val DEFAULT_DAILY_CAP_MINUTES = 15
        const val DEFAULT_DISCIPLINE_SCORE = 50
        const val PASSCODE_RESET_DURATION_MS = 12 * 60 * 60 * 1000L // 12 hours
    }
}

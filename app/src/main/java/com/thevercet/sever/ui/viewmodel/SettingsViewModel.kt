package com.thevercet.sever.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.biometric.BiometricManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thevercet.sever.data.repository.MonitoredAppRepository
import com.thevercet.sever.data.repository.SettingsRepository
import com.thevercet.sever.domain.model.JudgementMode
import com.thevercet.sever.reality.data.RealityCheckInterval
import com.thevercet.sever.reality.data.RealityCheckSettings
import com.thevercet.sever.reality.engine.RealityCheckEventHandler
import com.thevercet.sever.ui.theme.AccentPreset
import com.thevercet.sever.ui.theme.FontScalePreset
import com.thevercet.sever.ui.theme.ThemeMode
import com.thevercet.sever.widget.WidgetUpdateScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val resetHour: Int = 0,
    val resetMinute: Int = 0,
    val judgementMode: JudgementMode = JudgementMode.RUTHLESS,
    val showFailureOnWidgets: Boolean = true,
    val showFailureNotifications: Boolean = true,
    val biometricLock: Boolean = false,
    val realityChecks: Boolean = true,
    val usageWarnings: Boolean = true,
    val yearCountdownEnabled: Boolean = false,
    val defaultDailyCapMinutes: Int = SettingsRepository.DEFAULT_DAILY_CAP_MINUTES,
    val realityCheckSettings: RealityCheckSettings = RealityCheckSettings(),
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentPreset: AccentPreset = AccentPreset.TEAL,
    val fontScalePreset: FontScalePreset = FontScalePreset.DEFAULT
)

private data class AppearanceSettings(
    val themeMode: ThemeMode,
    val accentPreset: AccentPreset,
    val fontScalePreset: FontScalePreset
)

private data class CoreSettings(
    val resetHour: Int,
    val resetMinute: Int,
    val biometricLock: Boolean,
    val judgementMode: JudgementMode,
    val showFailureOnWidgets: Boolean
)

private data class SignalSettings(
    val showFailureNotifications: Boolean,
    val realityChecks: Boolean,
    val usageWarnings: Boolean,
    val yearCountdownEnabled: Boolean,
    val defaultDailyCapMinutes: Int
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val monitoredAppRepository: MonitoredAppRepository,
    private val realityCheckEventHandler: RealityCheckEventHandler,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val coreSettings = combine(
        settingsRepository.resetHour,
        settingsRepository.resetMinute,
        settingsRepository.biometricLock,
        settingsRepository.judgementMode,
        settingsRepository.showFailureOnWidgets
    ) { resetHour, resetMinute, biometricLock, judgementMode, showFailureOnWidgets ->
        CoreSettings(resetHour, resetMinute, biometricLock, judgementMode, showFailureOnWidgets)
    }

    private val signalSettings = combine(
        settingsRepository.showFailureNotifications,
        settingsRepository.realityChecks,
        settingsRepository.usageWarnings,
        settingsRepository.yearCountdownEnabled,
        settingsRepository.defaultDailyCapMinutes
    ) { showFailureNotifications, realityChecks, usageWarnings, yearCountdownEnabled, defaultDailyCapMinutes ->
        SignalSettings(
            showFailureNotifications = showFailureNotifications,
            realityChecks = realityChecks,
            usageWarnings = usageWarnings,
            yearCountdownEnabled = yearCountdownEnabled,
            defaultDailyCapMinutes = defaultDailyCapMinutes
        )
    }

    private val appearanceSettings = combine(
        settingsRepository.themeMode,
        settingsRepository.accentPreset,
        settingsRepository.fontScalePreset
    ) { themeMode, accentPreset, fontScalePreset ->
        AppearanceSettings(themeMode, accentPreset, fontScalePreset)
    }

    val uiState: StateFlow<SettingsUiState> = combine(
        coreSettings,
        signalSettings,
        realityCheckEventHandler.observeSettings(),
        appearanceSettings
    ) { core, signals, rcSettings, appearance ->
        SettingsUiState(
            resetHour = core.resetHour,
            resetMinute = core.resetMinute,
            judgementMode = core.judgementMode,
            showFailureOnWidgets = core.showFailureOnWidgets,
            showFailureNotifications = signals.showFailureNotifications,
            biometricLock = core.biometricLock,
            realityChecks = signals.realityChecks,
            usageWarnings = signals.usageWarnings,
            yearCountdownEnabled = signals.yearCountdownEnabled,
            defaultDailyCapMinutes = signals.defaultDailyCapMinutes,
            realityCheckSettings = rcSettings.copy(enabled = signals.realityChecks),
            themeMode = appearance.themeMode,
            accentPreset = appearance.accentPreset,
            fontScalePreset = appearance.fontScalePreset
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState()
    )

    private val _showPasscodeDialog = MutableStateFlow(false)
    val showPasscodeDialog = _showPasscodeDialog.asStateFlow()

    private val _passcodeVerificationMode = MutableStateFlow(false)
    val passcodeVerificationMode = _passcodeVerificationMode.asStateFlow()

    private val _launchBiometricEnrollment = MutableSharedFlow<Intent>()
    val launchBiometricEnrollment = _launchBiometricEnrollment.asSharedFlow()

    private val _requestBiometricVerification = MutableSharedFlow<Unit>()
    val requestBiometricVerification = _requestBiometricVerification.asSharedFlow()

    fun setResetTime(hour: Int, minute: Int) {
        settingsRepository.setResetTime(hour, minute)
    }

    fun setJudgementMode(mode: JudgementMode) {
        settingsRepository.setJudgementMode(mode)
    }

    fun setThemeMode(mode: ThemeMode) {
        settingsRepository.setThemeMode(mode)
    }

    fun setAccentPreset(preset: AccentPreset) {
        settingsRepository.setAccentPreset(preset)
    }

    fun setFontScalePreset(preset: FontScalePreset) {
        settingsRepository.setFontScalePreset(preset)
        WidgetUpdateScheduler.refreshNow(context)
    }

    fun setShowFailureOnWidgets(enabled: Boolean) {
        settingsRepository.setShowFailureOnWidgets(enabled)
    }

    fun setShowFailureNotifications(enabled: Boolean) {
        settingsRepository.setShowFailureNotifications(enabled)
    }

    fun setRealityChecks(enabled: Boolean) {
        settingsRepository.setRealityChecks(enabled)
        updateRealityCheckSettings { it.copy(enabled = enabled) }
    }

    fun setRealityCheckInterval(interval: RealityCheckInterval) {
        updateRealityCheckSettings { it.copy(interval = interval) }
    }

    fun setRealityCheckCustomIntervalMinutes(minutes: Int) {
        updateRealityCheckSettings {
            it.copy(
                interval = RealityCheckInterval.CUSTOM,
                customIntervalMinutes = minutes.coerceIn(15, 24 * 60)
            )
        }
    }

    fun setRealityCheckTrigger(
        timeBased: Boolean? = null,
        usageBased: Boolean? = null,
        directiveBased: Boolean? = null,
        systemBased: Boolean? = null
    ) {
        updateRealityCheckSettings { current ->
            current.copy(
                timeBasedEnabled = timeBased ?: current.timeBasedEnabled,
                usageBasedEnabled = usageBased ?: current.usageBasedEnabled,
                directiveBasedEnabled = directiveBased ?: current.directiveBasedEnabled,
                systemBasedEnabled = systemBased ?: current.systemBasedEnabled
            )
        }
    }

    fun setRealityCheckDelivery(
        notifications: Boolean? = null,
        inApp: Boolean? = null
    ) {
        updateRealityCheckSettings { current ->
            current.copy(
                notificationsEnabled = notifications ?: current.notificationsEnabled,
                inAppEnabled = inApp ?: current.inAppEnabled
            )
        }
    }

    fun setRealityCheckQuietPeriod(
        enabled: Boolean? = null,
        startMinutes: Int? = null,
        endMinutes: Int? = null
    ) {
        updateRealityCheckSettings { current ->
            current.copy(
                quietPeriodEnabled = enabled ?: current.quietPeriodEnabled,
                quietPeriodStartMinutes = startMinutes?.coerceIn(0, 1439) ?: current.quietPeriodStartMinutes,
                quietPeriodEndMinutes = endMinutes?.coerceIn(0, 1439) ?: current.quietPeriodEndMinutes
            )
        }
    }

    fun setRealityCheckUsageThreshold(minutes: Int) {
        updateRealityCheckSettings { it.copy(aggregateUsageThresholdMinutes = minutes.coerceIn(15, 360)) }
    }

    private fun updateRealityCheckSettings(transform: (RealityCheckSettings) -> RealityCheckSettings) {
        viewModelScope.launch {
            runCatching {
                val current = realityCheckEventHandler.getSettings()
                realityCheckEventHandler.updateSettings(
                    transform(current).copy(updatedAt = System.currentTimeMillis())
                )
            }
        }
    }

    fun setUsageWarnings(enabled: Boolean) {
        settingsRepository.setUsageWarnings(enabled)
    }

    fun setYearCountdownEnabled(enabled: Boolean) {
        settingsRepository.setYearCountdownEnabled(enabled)
    }

    fun setDefaultDailyCapMinutes(minutes: Int) {
        val safeMinutes = minutes.coerceIn(1, 1440)
        settingsRepository.setDefaultDailyCapMinutes(safeMinutes)
        viewModelScope.launch {
            monitoredAppRepository.setAllDailyLimits(safeMinutes * 60_000L)
            WidgetUpdateScheduler.refreshNow(context)
        }
    }

    fun onBiometricLockToggled(enabled: Boolean) {
        if (enabled) {
            _passcodeVerificationMode.value = false

            val biometricManager = BiometricManager.from(context)
            val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG

            val authStatus = biometricManager.canAuthenticate(authenticators)

            if (authStatus == BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED) {
                val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    Intent(Settings.ACTION_BIOMETRIC_ENROLL).apply {
                        putExtra(Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED, authenticators)
                    }
                } else {
                    Intent(Settings.ACTION_SECURITY_SETTINGS)
                }
                viewModelScope.launch { _launchBiometricEnrollment.emit(intent) }
            } else if (authStatus == BiometricManager.BIOMETRIC_SUCCESS) {
                viewModelScope.launch { _requestBiometricVerification.emit(Unit) }
            } else {
                checkPasscodeAndEnable()
            }
        } else {
            if (settingsRepository.hasPasscode()) {
                _passcodeVerificationMode.value = true
                _showPasscodeDialog.value = true
            } else {
                // No passcode exists to verify; allow disabling the lock directly.
                settingsRepository.setBiometricLock(false)
            }
        }
    }

    fun onBiometricVerificationSucceeded() {
        checkPasscodeAndEnable()
    }

    private fun checkPasscodeAndEnable() {
        if (!settingsRepository.hasPasscode()) {
            _showPasscodeDialog.value = true
        } else {
            settingsRepository.setBiometricLock(true)
        }
    }

    /**
     * Re-checks biometric availability after the user returns from system enrollment.
     * If enrollment succeeded, ask for verification before enabling the lock.
     */
    fun onBiometricEnrollmentReturned() {
        val authStatus = BiometricManager.from(context)
            .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
        if (authStatus == BiometricManager.BIOMETRIC_SUCCESS) {
            viewModelScope.launch { _requestBiometricVerification.emit(Unit) }
        } else {
            settingsRepository.setBiometricLock(false)
        }
    }

    fun onBiometricVerificationFailed() {
        settingsRepository.setBiometricLock(false)
    }

    fun verifyPasscode(input: String): Boolean {
        return settingsRepository.verifyPasscode(input)
    }

    fun onPasscodeConfirmed(code: String) {
        if (_passcodeVerificationMode.value) {
            settingsRepository.setBiometricLock(false)
            _passcodeVerificationMode.value = false
        } else {
            settingsRepository.setPasscode(code)
            settingsRepository.setBiometricLock(true)
        }
        _showPasscodeDialog.value = false
    }

    fun dismissPasscodeDialog() {
        _showPasscodeDialog.value = false
        _passcodeVerificationMode.value = false
    }

    fun setBiometricLock(enabled: Boolean) {
        onBiometricLockToggled(enabled)
    }
}

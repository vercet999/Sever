package com.thevercet.sever.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.biometric.BiometricManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thevercet.sever.data.repository.SettingsRepository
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

enum class JudgementMode {
    STANDARD, RUTHLESS
}

data class SettingsUiState(
    val resetHour: Int = 0,
    val resetMinute: Int = 0,
    val judgementMode: JudgementMode = JudgementMode.RUTHLESS,
    val showFailureOnWidgets: Boolean = true,
    val showFailureNotifications: Boolean = true,
    val biometricLock: Boolean = false,
    val deviceAdminPrivileges: Boolean = false,
    val realityChecks: Boolean = true,
    val usageWarnings: Boolean = true
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.resetHour,
        settingsRepository.resetMinute,
        settingsRepository.biometricLock
    ) { resetHour, resetMinute, biometricLock ->
        SettingsUiState(
            resetHour = resetHour,
            resetMinute = resetMinute,
            biometricLock = biometricLock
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
        viewModelScope.launch {
            settingsRepository.setResetTime(hour, minute)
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
            _passcodeVerificationMode.value = true
            _showPasscodeDialog.value = true
        }
    }

    fun onBiometricVerificationSucceeded() {
        checkPasscodeAndEnable()
    }

    private fun checkPasscodeAndEnable() {
        if (settingsRepository.passcode.value.isNullOrEmpty()) {
            _showPasscodeDialog.value = true
        } else {
            settingsRepository.setBiometricLock(true)
        }
    }

    fun onBiometricVerificationFailed() {}

    fun verifyPasscode(input: String): Boolean {
        return input == settingsRepository.passcode.value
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
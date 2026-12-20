package com.thevercet.sever.ui.screens

import android.content.res.Configuration
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.thevercet.sever.data.repository.SettingsRepository
import com.thevercet.sever.ui.components.PasscodeDialog
import com.thevercet.sever.ui.theme.*
import com.thevercet.sever.util.PasscodeHasher
import kotlinx.coroutines.delay
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun LockScreen(
    onUnlockSuccess: () -> Unit,
    passcodeHash: String?,
    resetStartTime: Long = 0L,
    onStartReset: () -> Unit = {},
    onSetNewPasscode: (String) -> Unit = {}
) {
    val context = LocalContext.current
    var showPasscodeDialog by remember { mutableStateOf(false) }
    var showResetWarningDialog by remember { mutableStateOf(false) }
    var showNewPasscodeDialog by remember { mutableStateOf(false) }

    var remainingTimeMs by remember { mutableStateOf(0L) }
    val isResetActive = resetStartTime > 0
    val resetDurationMs = SettingsRepository.PASSCODE_RESET_DURATION_MS

    LaunchedEffect(resetStartTime) {
        if (isResetActive) {
            while (true) {
                val elapsed = System.currentTimeMillis() - resetStartTime
                remainingTimeMs = (resetDurationMs - elapsed).coerceAtLeast(0)
                delay(1000)
            }
        } else {
            remainingTimeMs = 0L
        }
    }

    fun showBiometricPrompt() {
        val activity = context as? FragmentActivity ?: return
        val executor = ContextCompat.getMainExecutor(context)
        
        val biometricPrompt = BiometricPrompt(activity, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onUnlockSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    if (passcodeHash != null) {
                        showPasscodeDialog = true
                    }
                }
            })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Sever Locked")
            .setSubtitle("Authenticate to access")
            .setNegativeButtonText("Use Passcode")
            .build()

        biometricPrompt.authenticate(promptInfo)
    }

    LaunchedEffect(Unit) {
        if (context is FragmentActivity && !isResetActive) {
            showBiometricPrompt()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SeverBackground),
        contentAlignment = Alignment.Center
    ) {
        if (isResetActive) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = "Reset Timer",
                    tint = SeverWarning,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                
                if (remainingTimeMs > 0) {
                    Text(
                        "SECURITY RESET IN PROGRESS",
                        fontFamily = JetbrainsMono,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    val hours = TimeUnit.MILLISECONDS.toHours(remainingTimeMs)
                    val minutes = TimeUnit.MILLISECONDS.toMinutes(remainingTimeMs) % 60
                    
                    Text(
                        text = String.format(Locale.getDefault(), "%02dh %02dm remaining", hours, minutes),
                        fontFamily = JetbrainsMono,
                        color = SeverWarning,
                        fontSize = 24.sp
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    Text(
                        "No override allowed. The app will remain locked until the timer expires.",
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text(
                        "RESET COMPLETE",
                        fontFamily = JetbrainsMono,
                        fontWeight = FontWeight.Bold,
                        color = SeverAccent,
                        fontSize = 20.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "You can now set a new passcode.",
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = { showNewPasscodeDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = SeverAccent)
                    ) {
                        Text("RESET PASSCODE")
                    }
                }
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Locked",
                    tint = SeverAccent,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    "SEVER IS LOCKED",
                    fontFamily = JetbrainsMono,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 20.sp
                )
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = { 
                        if (context is FragmentActivity) {
                            showBiometricPrompt() 
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SeverAccent)
                ) {
                    Icon(Icons.Default.Fingerprint, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("UNLOCK WITH BIOMETRICS")
                }
                Spacer(modifier = Modifier.height(16.dp))
                TextButton(onClick = { showPasscodeDialog = true }) {
                    Text("USE PASSCODE", color = Color.Gray)
                }
            }
        }
    }

    if (showPasscodeDialog && passcodeHash != null) {
        PasscodeDialog(
            isVerification = true,
            onDismissRequest = { showPasscodeDialog = false },
            onPasscodeConfirmed = { onUnlockSuccess() },
            validation = { PasscodeHasher.verify(it, passcodeHash) },
            onForgotPasscode = {
                showPasscodeDialog = false
                showResetWarningDialog = true
            }
        )
    }

    if (showNewPasscodeDialog) {
        PasscodeDialog(
            isVerification = false,
            onDismissRequest = { showNewPasscodeDialog = false },
            onPasscodeConfirmed = { code ->
                showNewPasscodeDialog = false
                onSetNewPasscode(code)
            }
        )
    }

    if (showResetWarningDialog) {
        AlertDialog(
            onDismissRequest = { showResetWarningDialog = false },
            containerColor = SeverDark,
            title = { Text("Reset Access?", color = SeverWarning, fontFamily = JetbrainsMono) },
            text = {
                Text(
                    "If you proceed, a 12-hour security countdown will begin.\n\n" +
                    "During this time, the app will be COMPLETELY LOCKED. " +
                    "You cannot cancel this action once started.",
                    color = Color.LightGray
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onStartReset()
                        showResetWarningDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SeverWarning)
                ) {
                    Text("START 12H RESET", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetWarningDialog = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        )
    }
}

@Preview(name = "Default Lock Screen", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun LockScreenPreview() {
    SeverTheme {
        val hash = remember { PasscodeHasher.hash("123456") }
        LockScreen(
            onUnlockSuccess = {},
            passcodeHash = hash
        )
    }
}

@Preview(name = "Reset In Progress", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun LockScreenResetInProgressPreview() {
    SeverTheme {
        val hash = remember { PasscodeHasher.hash("123456") }
        LockScreen(
            onUnlockSuccess = {},
            passcodeHash = hash,
            resetStartTime = System.currentTimeMillis() - 4 * 60 * 60 * 1000 // 4 hours ago
        )
    }
}

@Preview(name = "Reset Complete", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun LockScreenResetCompletePreview() {
    SeverTheme {
        val hash = remember { PasscodeHasher.hash("123456") }
        LockScreen(
            onUnlockSuccess = {},
            passcodeHash = hash,
            resetStartTime = System.currentTimeMillis() - 13 * 60 * 60 * 1000 // 13 hours ago
        )
    }
}

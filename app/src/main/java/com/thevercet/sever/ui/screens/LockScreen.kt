package com.thevercet.sever.ui.screens

import android.content.res.Configuration
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.thevercet.sever.data.repository.SettingsRepository
import com.thevercet.sever.ui.components.PasscodeDialog
import com.thevercet.sever.ui.theme.SeverAccent
import com.thevercet.sever.ui.theme.SeverAccentMuted
import com.thevercet.sever.ui.theme.SeverBackground
import com.thevercet.sever.ui.theme.SeverDark
import com.thevercet.sever.ui.theme.SeverSurface
import com.thevercet.sever.ui.theme.SeverTextPrimary
import com.thevercet.sever.ui.theme.SeverTextSecondary
import com.thevercet.sever.ui.theme.SeverTheme
import com.thevercet.sever.ui.theme.SeverWarning
import com.thevercet.sever.ui.theme.SeverWarningMuted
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

    var remainingTimeMs by remember { mutableLongStateOf(0L) }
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

        val biometricPrompt = BiometricPrompt(
            activity,
            executor,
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
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Sever locked")
            .setSubtitle("Authenticate to continue")
            .setNegativeButtonText("Use passcode")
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
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(SeverWarningMuted)
                        .border(1.dp, SeverWarning.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = "Reset timer",
                        tint = SeverWarning,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))

                if (remainingTimeMs > 0) {
                    Text(
                        text = "Security reset in progress",
                        style = MaterialTheme.typography.headlineSmall,
                        color = SeverTextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    val hours = TimeUnit.MILLISECONDS.toHours(remainingTimeMs)
                    val minutes = TimeUnit.MILLISECONDS.toMinutes(remainingTimeMs) % 60
                    Surface(
                        shape = CircleShape,
                        color = SeverSurface,
                        border = BorderStroke(1.dp, SeverWarning.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = String.format(Locale.getDefault(), "%02dh %02dm remaining", hours, minutes),
                            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                            color = SeverWarning,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Sever remains locked until the 12-hour cooldown finishes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SeverTextSecondary,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text(
                        text = "Reset ready",
                        style = MaterialTheme.typography.headlineSmall,
                        color = SeverTextPrimary
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { showNewPasscodeDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SeverAccent,
                            contentColor = SeverDark
                        ),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text("Set new passcode", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(SeverAccentMuted)
                        .border(1.dp, SeverAccent.copy(alpha = 0.3f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = SeverAccent,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Sever is locked",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SeverTextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Verify your identity to access controls",
                    style = MaterialTheme.typography.bodySmall,
                    color = SeverTextSecondary
                )
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = { if (context is FragmentActivity) showBiometricPrompt() },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SeverAccent,
                        contentColor = SeverDark
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Icon(Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Unlock with biometrics",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                TextButton(onClick = { showPasscodeDialog = true }) {
                    Text(
                        text = "Use passcode",
                        style = MaterialTheme.typography.labelLarge,
                        color = SeverTextSecondary
                    )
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
            containerColor = SeverSurface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Reset access?",
                    style = MaterialTheme.typography.titleMedium,
                    color = SeverWarning
                )
            },
            text = {
                Text(
                    text = "Starting a reset begins a 12-hour cooldown during which Sever stays locked. This cannot be cancelled once started.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SeverTextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onStartReset()
                        showResetWarningDialog = false
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SeverWarning,
                        contentColor = SeverDark
                    )
                ) {
                    Text("Start 12h reset", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetWarningDialog = false }) {
                    Text("Cancel", color = SeverTextSecondary)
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
        LockScreen(onUnlockSuccess = {}, passcodeHash = hash)
    }
}

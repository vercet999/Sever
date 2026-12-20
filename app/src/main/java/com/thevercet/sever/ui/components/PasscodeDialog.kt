package com.thevercet.sever.ui.components

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.thevercet.sever.ui.theme.SeverAccent
import com.thevercet.sever.ui.theme.SeverBorder
import com.thevercet.sever.ui.theme.SeverSurface
import com.thevercet.sever.ui.theme.SeverSurfaceElevated
import com.thevercet.sever.ui.theme.SeverTextPrimary
import com.thevercet.sever.ui.theme.SeverTextSecondary
import com.thevercet.sever.ui.theme.SeverTextTertiary
import com.thevercet.sever.ui.theme.SeverTheme
import com.thevercet.sever.ui.theme.SeverWarning
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PasscodeDialog(
    onDismissRequest: () -> Unit,
    onPasscodeConfirmed: (String) -> Unit,
    isVerification: Boolean = false,
    validation: ((String) -> Boolean)? = null,
    onForgotPasscode: (() -> Unit)? = null
) {
    var passcode by remember { mutableStateOf("") }
    var confirmPasscode by remember { mutableStateOf("") }
    var isConfirming by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }

    fun triggerError() {
        scope.launch {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vibratorManager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(50)
            }

            offsetX.animateTo(18f, tween(45))
            offsetX.animateTo(-18f, tween(45))
            offsetX.animateTo(14f, tween(45))
            offsetX.animateTo(0f, tween(45))

            delay(180)
            passcode = ""
            error = if (isVerification) "Incorrect passcode" else "Passcodes do not match"
        }
    }

    Dialog(onDismissRequest = onDismissRequest) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = SeverSurface,
            border = BorderStroke(1.dp, SeverBorder),
            modifier = Modifier
                .padding(8.dp)
                .graphicsLayer { translationX = offsetX.value }
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    text = when {
                        isVerification -> "Enter passcode"
                        isConfirming -> "Confirm passcode"
                        else -> "Set passcode"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = SeverTextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = when {
                        isVerification -> "Enter your 6-digit PIN"
                        isConfirming -> "Re-enter your 6-digit PIN"
                        else -> "Create a backup PIN"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = SeverTextSecondary
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(6) { index ->
                        val inputToCheck = if (isVerification) passcode else if (isConfirming) confirmPasscode else passcode
                        val filled = index < inputToCheck.length
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(if (filled) SeverAccent else SeverSurfaceElevated)
                                .border(1.dp, if (filled) SeverAccent else SeverBorder, CircleShape)
                        )
                    }
                }

                if (error != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(text = error!!, style = MaterialTheme.typography.labelSmall, color = SeverWarning)
                }

                Spacer(modifier = Modifier.height(24.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val rows = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf("", "0", "back")
                    )

                    for (row in rows) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (key in row) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1.55f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .then(
                                            if (key.isNotEmpty() && key != "back") {
                                                Modifier.background(SeverSurfaceElevated)
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .clickable(enabled = key.isNotEmpty()) {
                                            if (key == "back") {
                                                when {
                                                    isVerification -> if (passcode.isNotEmpty()) passcode = passcode.dropLast(1)
                                                    isConfirming -> if (confirmPasscode.isNotEmpty()) confirmPasscode = confirmPasscode.dropLast(1)
                                                    else -> if (passcode.isNotEmpty()) passcode = passcode.dropLast(1)
                                                }
                                                error = null
                                            } else if (isVerification) {
                                                if (passcode.length < 6) {
                                                    passcode += key
                                                    if (passcode.length == 6) {
                                                        if (validation == null || validation(passcode)) {
                                                            onPasscodeConfirmed(passcode)
                                                        } else {
                                                            triggerError()
                                                        }
                                                    }
                                                }
                                            } else if (isConfirming) {
                                                if (confirmPasscode.length < 6) {
                                                    confirmPasscode += key
                                                    if (confirmPasscode.length == 6) {
                                                        if (confirmPasscode == passcode) {
                                                            onPasscodeConfirmed(passcode)
                                                        } else {
                                                            confirmPasscode = ""
                                                            triggerError()
                                                        }
                                                    }
                                                }
                                            } else if (passcode.length < 6) {
                                                passcode += key
                                                if (passcode.length == 6) isConfirming = true
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (key == "back") {
                                        Icon(
                                            Icons.AutoMirrored.Filled.Backspace,
                                            contentDescription = "Backspace",
                                            tint = SeverTextSecondary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else if (key.isNotEmpty()) {
                                        Text(
                                            text = key,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontSize = 22.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = SeverTextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (!isVerification) {
                    Text(
                        text = "This passcode can only be reset after a 12-hour cooldown.",
                        style = MaterialTheme.typography.labelSmall,
                        color = SeverTextTertiary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                } else if (onForgotPasscode != null) {
                    TextButton(onClick = onForgotPasscode) {
                        Text(
                            text = "Forgot passcode?",
                            style = MaterialTheme.typography.labelMedium,
                            color = SeverWarning
                        )
                    }
                }

                TextButton(onClick = onDismissRequest) {
                    Text("Cancel", color = SeverTextSecondary)
                }
            }
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PasscodeDialogPreview() {
    SeverTheme {
        PasscodeDialog(onDismissRequest = {}, onPasscodeConfirmed = {})
    }
}

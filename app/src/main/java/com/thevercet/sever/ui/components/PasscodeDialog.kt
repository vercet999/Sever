package com.thevercet.sever.ui.components

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.thevercet.sever.ui.theme.*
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
            // Vibrate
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

            // Shake Animation
            offsetX.animateTo(
                targetValue = 20f,
                animationSpec = tween(durationMillis = 50)
            )
            offsetX.animateTo(
                targetValue = -20f,
                animationSpec = tween(durationMillis = 50)
            )
            offsetX.animateTo(
                targetValue = 20f,
                animationSpec = tween(durationMillis = 50)
            )
            offsetX.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 50)
            )
            
            delay(200) // Small delay to let user see the full input before clearing
            passcode = ""
            error = if (isVerification) "Incorrect passcode" else "Passcodes do not match"
        }
    }

    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SeverDark),
            modifier = Modifier
                .padding(16.dp)
                .graphicsLayer { translationX = offsetX.value }
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    text = if (isVerification) "ENTER PASSCODE" else if (isConfirming) "CONFIRM PASSCODE" else "SET PASSCODE",
                    fontFamily = JetbrainsMono,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 18.sp
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = if (isVerification) "Enter your 6-digit PIN" else if (isConfirming) "Re-enter your 6-digit PIN" else "Create a backup PIN",
                    color = Color.Gray,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Dots display
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(6) { index ->
                        val inputToCheck = if (isVerification) passcode else if (isConfirming) confirmPasscode else passcode
                        val filled = index < inputToCheck.length
                        
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(if (filled) SeverAccent else SeverSurface)
                                .border(1.dp, if (filled) SeverAccent else Color.Gray, CircleShape)
                        )
                    }
                }

                if (error != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = error!!, color = SeverWarning, fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Numpad
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    val rows = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf("", "0", "back")
                    )

                    for (row in rows) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (key in row) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1.5f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(enabled = key.isNotEmpty()) {
                                            if (key == "back") {
                                                if (isVerification) {
                                                    if (passcode.isNotEmpty()) passcode = passcode.dropLast(1)
                                                } else {
                                                    if (isConfirming) {
                                                        if (confirmPasscode.isNotEmpty()) confirmPasscode = confirmPasscode.dropLast(1)
                                                    } else {
                                                        if (passcode.isNotEmpty()) passcode = passcode.dropLast(1)
                                                    }
                                                }
                                                error = null
                                            } else if (key.isNotEmpty()) {
                                                if (isVerification) {
                                                    if (passcode.length < 6) {
                                                        passcode += key
                                                        if (passcode.length == 6) {
                                                            if (validation != null) {
                                                                if (validation(passcode)) {
                                                                    onPasscodeConfirmed(passcode)
                                                                } else {
                                                                    triggerError()
                                                                }
                                                            } else {
                                                                onPasscodeConfirmed(passcode)
                                                            }
                                                        }
                                                    }
                                                } else {
                                                    // Creation Mode
                                                    if (isConfirming) {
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
                                                    } else {
                                                        if (passcode.length < 6) {
                                                            passcode += key
                                                            if (passcode.length == 6) {
                                                                isConfirming = true
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (key == "back") {
                                        Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Backspace", tint = Color.Gray)
                                    } else if (key.isNotEmpty()) {
                                        Text(key, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                if (!isVerification) {
                    Text(
                        text = "WARNING: This passcode can only be reset after a 12-hour security countdown.",
                        color = SeverWarning,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                } else if (onForgotPasscode != null) {
                    TextButton(onClick = onForgotPasscode) {
                        Text("Forgot Passcode? Reset Access", color = SeverWarning, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                TextButton(onClick = onDismissRequest) {
                    Text("CANCEL", color = Color.Gray)
                }
            }
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PasscodeDialogPreview() {
    SeverTheme {
        PasscodeDialog(
            onDismissRequest = {},
            onPasscodeConfirmed = {}
        )
    }
}
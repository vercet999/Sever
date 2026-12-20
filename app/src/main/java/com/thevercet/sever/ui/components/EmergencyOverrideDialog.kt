package com.thevercet.sever.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.thevercet.sever.ui.theme.SeverDark
import com.thevercet.sever.ui.theme.SeverSurface
import com.thevercet.sever.ui.theme.SeverTheme
import com.thevercet.sever.ui.theme.SeverWarning
import com.thevercet.sever.ui.viewmodel.AppState
import com.thevercet.sever.ui.viewmodel.MonitoredApp

@Composable
fun EmergencyOverrideDialog(
    severedApps: List<MonitoredApp>,
    onDismiss: () -> Unit,
    onConfirm: (Set<MonitoredApp>) -> Unit,
    overrideBlocked: Boolean = false
) {
    var selectedApps by remember { mutableStateOf<Set<MonitoredApp>>(emptySet()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SeverDark)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Warning",
                    tint = SeverWarning,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "EMERGENCY OVERRIDE",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Select apps to temporarily grant a 5-minute override.",
                    color = Color.LightGray,
                    textAlign = TextAlign.Center,
                    fontSize = 14.sp
                )
                if (overrideBlocked) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Emergency override is disabled by a directive consequence.",
                        color = SeverWarning,
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    severedApps.forEach { app ->
                        val isSelected = selectedApps.contains(app)
                        AppOverrideItem(
                            app = app,
                            isSelected = isSelected,
                            onToggle = {
                                if (!overrideBlocked) {
                                    selectedApps = if (isSelected) {
                                        selectedApps - app
                                    } else {
                                        selectedApps + app
                                    }
                                }
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { onConfirm(selectedApps) },
                    enabled = !overrideBlocked,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SeverWarning,
                        disabledContainerColor = SeverWarning.copy(alpha = 0.3f),
                        disabledContentColor = Color.Gray
                    )
                ) {
                    Text(
                        "GRANT 5 MINUTE OVERRIDE",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                TextButton(onClick = onDismiss) {
                    Text("CANCEL", color = Color.Gray)
                }
                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = SeverSurface)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            buildAnnotatedString {
                                append("This action is limited to ")
                                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                                    append("one-time use per day")
                                }
                                append(". Selected apps will be ")
                                withStyle(
                                    style = SpanStyle(
                                        fontWeight = FontWeight.Bold,
                                        color = SeverWarning
                                    )
                                ) {
                                    append("permanently severed")
                                }
                                append(" again after the 5-minute window expires.")
                            },
                            color = Color.LightGray,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AppOverrideItem(
    app: MonitoredApp,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = SeverSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = app.icon,
                contentDescription = "App Icon",
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(app.name.uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                Text("SEVERED", color = SeverWarning, fontSize = 10.sp)
            }
            Switch(
                checked = isSelected,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = SeverWarning,
                    uncheckedThumbColor = Color.LightGray,
                    uncheckedTrackColor = SeverSurface
                )
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121212)
@Composable
fun PreviewEmergencyOverrideDialog() {
    SeverTheme {
        EmergencyOverrideDialog(
            severedApps = listOf(
                MonitoredApp(
                    "YOUTUBE",
                    "com.youtube.android",
                    null,
                    "00:00 SEVERED",
                    1f,
                    AppState.SEVERED
                ),
                MonitoredApp(
                    "TIKTOK",
                    "com.tiktok.android",
                    null,
                    "00:00 SEVERED",
                    1f,
                    AppState.SEVERED
                ),
                MonitoredApp(
                    "INSTAGRAM",
                    "com.instagram.android",
                    null,
                    "00:00 SEVERED",
                    1f,
                    AppState.SEVERED
                )
            ),
            onDismiss = {},
            onConfirm = {}
        )
    }
}
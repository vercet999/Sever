package com.thevercet.sever.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.thevercet.sever.ui.theme.SeverBorder
import com.thevercet.sever.ui.theme.SeverDark
import com.thevercet.sever.ui.theme.SeverSurface
import com.thevercet.sever.ui.theme.SeverSurfaceElevated
import com.thevercet.sever.ui.theme.SeverTextPrimary
import com.thevercet.sever.ui.theme.SeverTextSecondary
import com.thevercet.sever.ui.theme.SeverTextTertiary
import com.thevercet.sever.ui.theme.SeverTheme
import com.thevercet.sever.ui.theme.SeverWarning
import com.thevercet.sever.ui.theme.SeverWarningMuted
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
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = SeverSurface,
            border = BorderStroke(1.dp, SeverBorder)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(SeverWarningMuted),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Warning",
                        tint = SeverWarning,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Emergency override",
                    style = MaterialTheme.typography.titleLarge,
                    color = SeverTextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Grant a one-time 5-minute window for selected apps.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SeverTextSecondary,
                    textAlign = TextAlign.Center
                )
                if (overrideBlocked) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SeverWarningMuted,
                        border = BorderStroke(1.dp, SeverWarning.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = "Overrides are currently blocked by a directive consequence.",
                            style = MaterialTheme.typography.labelSmall,
                            color = SeverWarning,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (severedApps.isEmpty()) {
                        Text(
                            text = "No apps are currently eligible for override.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SeverTextTertiary,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        severedApps.forEach { app ->
                            val isSelected = app in selectedApps
                            AppOverrideItem(
                                app = app,
                                isSelected = isSelected,
                                onToggle = {
                                    if (!overrideBlocked) {
                                        selectedApps = if (isSelected) selectedApps - app else selectedApps + app
                                    }
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { onConfirm(selectedApps) },
                    enabled = !overrideBlocked && selectedApps.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SeverWarning,
                        contentColor = SeverDark,
                        disabledContainerColor = SeverSurfaceElevated,
                        disabledContentColor = SeverTextTertiary
                    )
                ) {
                    Text(
                        text = "Grant 5-minute override",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = SeverTextSecondary)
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
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SeverSurfaceElevated,
        border = BorderStroke(1.dp, if (isSelected) SeverWarning.copy(alpha = 0.45f) else SeverBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = app.icon,
                contentDescription = "App Icon",
                modifier = Modifier.size(30.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(app.name, style = MaterialTheme.typography.titleSmall, color = SeverTextPrimary)
                Text("Severed", style = MaterialTheme.typography.labelSmall, color = SeverWarning)
            }
            Switch(
                checked = isSelected,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = SeverDark,
                    checkedTrackColor = SeverWarning,
                    uncheckedThumbColor = SeverTextSecondary,
                    uncheckedTrackColor = SeverSurface,
                    uncheckedBorderColor = SeverBorder
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewEmergencyOverrideDialog() {
    SeverTheme {
        EmergencyOverrideDialog(
            severedApps = listOf(
                MonitoredApp("YouTube", "com.youtube.android", null, "00:00 SEVERED", 1f, AppState.SEVERED),
                MonitoredApp("Instagram", "com.instagram.android", null, "00:00 SEVERED", 1f, AppState.SEVERED)
            ),
            onDismiss = {},
            onConfirm = {}
        )
    }
}

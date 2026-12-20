package com.thevercet.sever.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import com.thevercet.sever.domain.model.JudgementMode
import com.thevercet.sever.ui.components.CustomTimePickerDialog
import com.thevercet.sever.ui.components.DailyLimitDialog
import com.thevercet.sever.ui.components.PasscodeDialog
import com.thevercet.sever.ui.components.SeverIconBadge
import com.thevercet.sever.ui.components.SeverSectionLabel
import com.thevercet.sever.ui.theme.SeverAccent
import com.thevercet.sever.ui.theme.SeverAccentMuted
import com.thevercet.sever.ui.theme.SeverBackground
import com.thevercet.sever.ui.theme.SeverBorder
import com.thevercet.sever.ui.theme.SeverBorderSubtle
import com.thevercet.sever.ui.theme.SeverDark
import com.thevercet.sever.ui.theme.SeverSurface
import com.thevercet.sever.ui.theme.SeverSurfaceElevated
import com.thevercet.sever.ui.theme.SeverTextPrimary
import com.thevercet.sever.ui.theme.SeverTextSecondary
import com.thevercet.sever.ui.theme.SeverTextTertiary
import com.thevercet.sever.ui.theme.SeverTheme
import com.thevercet.sever.ui.viewmodel.SettingsUiState
import com.thevercet.sever.ui.viewmodel.SettingsViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateToMonitoredApps: () -> Unit,
    onNavigateToSeverances: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val showPasscodeDialog by viewModel.showPasscodeDialog.collectAsState()
    val isVerification by viewModel.passcodeVerificationMode.collectAsState()
    var showTimePicker by remember { mutableStateOf(false) }
    var showDailyCapDialog by remember { mutableStateOf(false) }
    var pendingEnableAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val context = LocalContext.current

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            pendingEnableAction?.invoke()
        }
        pendingEnableAction = null
    }

    fun hasNotificationPermission(ctx: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                ctx,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun runWithNotificationPermission(action: () -> Unit) {
        if (hasNotificationPermission(context)) {
            action()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pendingEnableAction = action
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            action()
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.onBiometricEnrollmentReturned()
    }

    LaunchedEffect(Unit) {
        viewModel.launchBiometricEnrollment.collect { intent ->
            try {
                launcher.launch(intent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.requestBiometricVerification.collect {
            val activity = context as? FragmentActivity
            if (activity != null) {
                val executor = ContextCompat.getMainExecutor(context)
                val prompt = BiometricPrompt(activity, executor, object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        super.onAuthenticationSucceeded(result)
                        viewModel.onBiometricVerificationSucceeded()
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        super.onAuthenticationError(errorCode, errString)
                        viewModel.onBiometricVerificationFailed()
                    }
                })

                val promptInfo = BiometricPrompt.PromptInfo.Builder()
                    .setTitle("Verify identity")
                    .setSubtitle("Confirm to enable biometric lock")
                    .setNegativeButtonText("Cancel")
                    .build()

                prompt.authenticate(promptInfo)
            } else {
                viewModel.onBiometricVerificationSucceeded()
            }
        }
    }

    if (showTimePicker) {
        CustomTimePickerDialog(
            onDismissRequest = { showTimePicker = false },
            onConfirm = { hour, minute ->
                viewModel.setResetTime(hour, minute)
                showTimePicker = false
            },
            initialHour = uiState.resetHour,
            initialMinute = uiState.resetMinute
        )
    }

    if (showDailyCapDialog) {
        DailyLimitDialog(
            title = "Daily usage cap",
            currentLimitMinutes = uiState.defaultDailyCapMinutes,
            description = "Applied to all monitored apps and used as the default for new ones.",
            onDismiss = { showDailyCapDialog = false },
            onConfirm = { minutes ->
                viewModel.setDefaultDailyCapMinutes(minutes)
                showDailyCapDialog = false
            }
        )
    }

    if (showPasscodeDialog) {
        PasscodeDialog(
            onDismissRequest = viewModel::dismissPasscodeDialog,
            onPasscodeConfirmed = viewModel::onPasscodeConfirmed,
            isVerification = isVerification,
            validation = if (isVerification) viewModel::verifyPasscode else null
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SeverTextPrimary
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SeverBackground)
            )
        },
        containerColor = SeverBackground
    ) { paddingValues ->
        SettingsScreenContent(
            uiState = uiState,
            paddingValues = paddingValues,
            onCycleResetClick = { showTimePicker = true },
            onDailyCapClick = { showDailyCapDialog = true },
            onJudgementModeChange = viewModel::setJudgementMode,
            onShowFailureOnWidgetsChange = viewModel::setShowFailureOnWidgets,
            onShowFailureNotificationsChange = { enabled ->
                if (enabled) runWithNotificationPermission { viewModel.setShowFailureNotifications(true) }
                else viewModel.setShowFailureNotifications(false)
            },
            onBiometricLockChange = viewModel::onBiometricLockToggled,
            onMonitoredAppsClick = onNavigateToMonitoredApps,
            onSeverancesClick = onNavigateToSeverances,
            onRealityChecksChange = { enabled ->
                if (enabled) runWithNotificationPermission { viewModel.setRealityChecks(true) }
                else viewModel.setRealityChecks(false)
            },
            onUsageWarningsChange = { enabled ->
                if (enabled) runWithNotificationPermission { viewModel.setUsageWarnings(true) }
                else viewModel.setUsageWarnings(false)
            },
            isNotificationEnabled = uiState.yearCountdownEnabled,
            onNotificationToggle = { enabled ->
                if (enabled) runWithNotificationPermission { viewModel.setYearCountdownEnabled(true) }
                else viewModel.setYearCountdownEnabled(false)
            }
        )
    }
}

@Composable
fun SettingsScreenContent(
    uiState: SettingsUiState,
    paddingValues: PaddingValues,
    onCycleResetClick: () -> Unit,
    onDailyCapClick: () -> Unit,
    onJudgementModeChange: (JudgementMode) -> Unit,
    onShowFailureOnWidgetsChange: (Boolean) -> Unit,
    onShowFailureNotificationsChange: (Boolean) -> Unit,
    onBiometricLockChange: (Boolean) -> Unit,
    onMonitoredAppsClick: () -> Unit,
    onSeverancesClick: () -> Unit,
    onRealityChecksChange: (Boolean) -> Unit,
    onUsageWarningsChange: (Boolean) -> Unit,
    isNotificationEnabled: Boolean,
    onNotificationToggle: (Boolean) -> Unit
) {
    val hour = if (uiState.resetHour == 0) 12 else if (uiState.resetHour > 12) uiState.resetHour - 12 else uiState.resetHour
    val amPm = if (uiState.resetHour < 12) "AM" else "PM"
    val formattedTime = String.format(Locale.getDefault(), "%02d:%02d %s", hour, uiState.resetMinute, amPm)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column {
                SeverSectionLabel(text = "Controls", modifier = Modifier.padding(start = 4.dp, bottom = 10.dp))
                SettingsGroupCard {
                    SettingsRowItem(
                        icon = Icons.Default.Timer,
                        title = "Daily usage cap",
                        value = formatLimitMinutes(uiState.defaultDailyCapMinutes),
                        onClick = onDailyCapClick
                    )
                    SettingsDivider()
                    SettingsRowItem(
                        icon = Icons.Default.History,
                        title = "Cycle reset time",
                        value = formattedTime,
                        onClick = onCycleResetClick
                    )
                    SettingsDivider()
                    SettingsRowItem(
                        icon = Icons.Default.Apps,
                        title = "Monitored apps",
                        showChevron = true,
                        onClick = onMonitoredAppsClick
                    )
                    SettingsDivider()
                    SettingsRowItem(
                        icon = Icons.Default.LinkOff,
                        title = "Site severances",
                        showChevron = true,
                        onClick = onSeverancesClick
                    )
                }
            }
        }

        item {
            Column {
                SeverSectionLabel(text = "Directives", modifier = Modifier.padding(start = 4.dp, bottom = 10.dp))
                SettingsGroupCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Judgement mode",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = SeverTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Changes message tone only. Penalties remain identical.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SeverTextTertiary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        JudgementModeSegment(
                            selected = uiState.judgementMode,
                            onSelect = onJudgementModeChange
                        )
                    }
                    SettingsDivider()
                    SettingsSwitchItem(
                        title = "Show failures on widgets",
                        checked = uiState.showFailureOnWidgets,
                        onCheckedChange = onShowFailureOnWidgetsChange
                    )
                    SettingsDivider()
                    SettingsSwitchItem(
                        title = "Failure notifications",
                        checked = uiState.showFailureNotifications,
                        onCheckedChange = onShowFailureNotificationsChange
                    )
                }
            }
        }

        item {
            Column {
                SeverSectionLabel(text = "Security", modifier = Modifier.padding(start = 4.dp, bottom = 10.dp))
                SettingsGroupCard {
                    SettingsSwitchItem(
                        title = "Biometric lock",
                        checked = uiState.biometricLock,
                        onCheckedChange = onBiometricLockChange
                    )
                }
            }
        }

        item {
            Column {
                SeverSectionLabel(text = "Alerts", modifier = Modifier.padding(start = 4.dp, bottom = 10.dp))
                SettingsGroupCard {
                    SettingsSwitchItem(
                        title = "Reality checks",
                        checked = uiState.realityChecks,
                        onCheckedChange = onRealityChecksChange
                    )
                    SettingsDivider()
                    SettingsSwitchItem(
                        title = "Usage warnings",
                        checked = uiState.usageWarnings,
                        onCheckedChange = onUsageWarningsChange
                    )
                    SettingsDivider()
                    SettingsSwitchItem(
                        title = "Year countdown notification",
                        checked = isNotificationEnabled,
                        onCheckedChange = onNotificationToggle
                    )
                }
            }
        }

        item {
            Text(
                text = "Sever v1.0.0",
                style = MaterialTheme.typography.labelSmall,
                color = SeverTextTertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
        }

        item { Spacer(modifier = Modifier.height(96.dp)) }
    }
}

@Composable
private fun SettingsGroupCard(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SeverSurface,
        border = BorderStroke(1.dp, SeverBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column { content() }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        color = SeverBorderSubtle,
        thickness = 1.dp,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    title: String,
    value: String? = null,
    showChevron: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SeverIconBadge(
            icon = icon,
            tint = SeverAccent,
            containerColor = SeverAccentMuted,
            size = 36.dp,
            iconSize = 18.dp,
            cornerRadius = 10.dp
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = SeverTextPrimary,
            modifier = Modifier.weight(1f)
        )
        if (value != null) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                color = SeverTextSecondary
            )
        }
        if (showChevron) {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = SeverTextTertiary
            )
        }
    }
}

@Composable
private fun SettingsSwitchItem(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = SeverTextPrimary,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = SeverDark,
                checkedTrackColor = SeverAccent,
                uncheckedThumbColor = SeverTextSecondary,
                uncheckedTrackColor = SeverSurfaceElevated,
                uncheckedBorderColor = SeverBorder
            )
        )
    }
}

@Composable
private fun JudgementModeSegment(
    selected: JudgementMode,
    onSelect: (JudgementMode) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SeverBackground)
            .padding(4.dp)
    ) {
        JudgementMode.entries.forEach { mode ->
            val isSelected = selected == mode
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (isSelected) SeverAccentMuted else Color.Transparent)
                    .clickable { onSelect(mode) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = mode.name.lowercase().replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = if (isSelected) SeverAccent else SeverTextSecondary
                )
            }
        }
    }
}

private fun formatLimitMinutes(minutes: Int): String {
    return when {
        minutes < 60 -> "${minutes}m"
        minutes % 60 == 0 -> "${minutes / 60}h"
        else -> "${minutes / 60}h ${minutes % 60}m"
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun SettingsScreenPreview() {
    SeverTheme {
        SettingsScreenContent(
            uiState = SettingsUiState(resetHour = 4, resetMinute = 0),
            paddingValues = PaddingValues(0.dp),
            onCycleResetClick = {},
            onDailyCapClick = {},
            onJudgementModeChange = {},
            onShowFailureOnWidgetsChange = {},
            onShowFailureNotificationsChange = {},
            onBiometricLockChange = {},
            onMonitoredAppsClick = {},
            onSeverancesClick = {},
            onRealityChecksChange = {},
            onUsageWarningsChange = {},
            isNotificationEnabled = false,
            onNotificationToggle = {}
        )
    }
}

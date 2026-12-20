package com.thevercet.sever.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import com.thevercet.sever.domain.model.JudgementMode
import com.thevercet.sever.ui.components.CustomTimePickerDialog
import com.thevercet.sever.ui.components.DailyLimitDialog
import com.thevercet.sever.ui.components.PasscodeDialog
import com.thevercet.sever.ui.theme.*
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
    val isInPreview = LocalInspectionMode.current

    val context = LocalContext.current

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            pendingEnableAction?.invoke()
        }
        pendingEnableAction = null
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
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

                    override fun onAuthenticationFailed() {
                        super.onAuthenticationFailed()
                    }
                })

                val promptInfo = BiometricPrompt.PromptInfo.Builder()
                    .setTitle("Verify Identity")
                    .setSubtitle("Confirm to enable Biometric Lock")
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
            onConfirm = {
                    hour, minute -> viewModel.setResetTime(hour, minute)
                showTimePicker = false
            },
            initialHour = uiState.resetHour,
            initialMinute = uiState.resetMinute
        )
    }

    if (showDailyCapDialog) {
        DailyLimitDialog(
            title = "DAILY USAGE CAP",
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
            Column {
                TopAppBar(
                    title = { Text("SYSTEM CONFIGURATION", fontFamily = JetbrainsMono) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = SeverBackground,
                        titleContentColor = Color.White
                    )
                )
                HorizontalDivider(color = SeverSurface, thickness = 1.dp)
            }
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
                if (enabled) {
                    runWithNotificationPermission { viewModel.setShowFailureNotifications(true) }
                } else {
                    viewModel.setShowFailureNotifications(false)
                }
            },
            onBiometricLockChange = viewModel::onBiometricLockToggled,
            onMonitoredAppsClick = onNavigateToMonitoredApps,
            onSeverancesClick = onNavigateToSeverances,
            onRealityChecksChange = { enabled ->
                if (enabled) {
                    runWithNotificationPermission { viewModel.setRealityChecks(true) }
                } else {
                    viewModel.setRealityChecks(false)
                }
            },
            onUsageWarningsChange = { enabled ->
                if (enabled) {
                    runWithNotificationPermission { viewModel.setUsageWarnings(true) }
                } else {
                    viewModel.setUsageWarnings(false)
                }
            },
            isNotificationEnabled = uiState.yearCountdownEnabled,
            onNotificationToggle = { enabled ->
                if (enabled) {
                    runWithNotificationPermission { viewModel.setYearCountdownEnabled(true) }
                } else {
                    viewModel.setYearCountdownEnabled(false)
                }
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
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SettingsSectionHeader("// 01", "PROTOCOLS")
            Spacer(modifier = Modifier.height(4.dp))
        }
        item {
            SettingsProtocolItem(
                icon = Icons.Default.Timer,
                title = "DAILY USAGE CAP",
                value = formatLimitMinutes(uiState.defaultDailyCapMinutes),
                onClick = onDailyCapClick
            )
            HorizontalDivider(color = SeverBackground)
            val hour = if (uiState.resetHour == 0) 12 else if (uiState.resetHour > 12) uiState.resetHour - 12 else uiState.resetHour
            val amPm = if (uiState.resetHour < 12) "AM" else "PM"
            val formattedTime = String.format(Locale.getDefault(), "%02d:%02d %s", hour, uiState.resetMinute, amPm)
            SettingsProtocolItem(
                icon = Icons.Default.History,
                title = "CYCLE RESET POINT",
                value = formattedTime,
                onClick = onCycleResetClick
            )
            HorizontalDivider(color = SeverBackground)
            SettingsProtocolItem(
                icon = Icons.Default.Apps,
                title = "MONITORED APPS",
                value = "›",
                onClick = onMonitoredAppsClick
            )
            HorizontalDivider(color = SeverBackground)
            SettingsProtocolItem(
                icon = Icons.Default.LinkOff,
                title = "SITE SEVERANCES",
                value = "›",
                onClick = onSeverancesClick
            )
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }

        item {
            SettingsSectionHeader("// 02", "DIRECTIVES")
            Spacer(modifier = Modifier.height(4.dp))
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = SeverSurface), shape = RoundedCornerShape(0.dp)) {
                Column(Modifier.padding(vertical = 8.dp)) {
                    SettingsSegmentedButtonItem(
                        title = "JUDGEMENT MODE",
                        selected = uiState.judgementMode,
                        onSelect = onJudgementModeChange
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "WARNING: This affects system messaging only. It does not change outcomes.",
                        color = SeverWarning,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(start = 16.dp, bottom = 16.dp),

                        )
                    HorizontalDivider(color = SeverBackground)
                    SettingsSwitchItem(
                        title = "SHOW FAILURE ON WIDGETS",
                        checked = uiState.showFailureOnWidgets,
                        onCheckedChange = onShowFailureOnWidgetsChange
                    )
                    HorizontalDivider(color = SeverBackground)
                    SettingsSwitchItem(
                        title = "SHOW FAILURE NOTIFICATIONS",
                        checked = uiState.showFailureNotifications,
                        onCheckedChange = onShowFailureNotificationsChange
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }

        item {
            SettingsSectionHeader("// 03", "ARMOUR")
            Spacer(modifier = Modifier.height(4.dp))
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = SeverSurface), shape = RoundedCornerShape(12.dp)) {
                Column(Modifier.padding(vertical = 8.dp)) {
                    SettingsSwitchItem(
                        title = "BIOMETRIC LOCK",
                        checked = uiState.biometricLock,
                        onCheckedChange = onBiometricLockChange
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }

        item {
            SettingsSectionHeader("// 04", "SIGNALS")
            Spacer(modifier = Modifier.height(4.dp))
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = SeverSurface), shape = RoundedCornerShape(12.dp)) {
                Column(Modifier.padding(vertical = 8.dp)) {
                    SettingsSwitchItem(
                        title = "REALITY CHECKS",
                        checked = uiState.realityChecks,
                        onCheckedChange = onRealityChecksChange
                    )
                    HorizontalDivider(color = SeverBackground)
                    SettingsSwitchItem(
                        title = "USAGE WARNINGS",
                        checked = uiState.usageWarnings,
                        onCheckedChange = onUsageWarningsChange
                    )
                    HorizontalDivider(color = SeverBackground)
                    NotificationToggleItem(isEnabled = isNotificationEnabled, onToggle = onNotificationToggle)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(120.dp)) }

        item {
            Text(
                "BUILD V1.0.0 // SEVER PROTOCOL",
                color = Color.Gray,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}


@Composable
private fun NotificationToggleItem(isEnabled: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("YEAR COUNTDOWN", color = Color.White, fontSize = 14.sp, fontFamily = JetbrainsMono)
        }
        Switch(
            checked = isEnabled,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = SeverWarning,
                uncheckedThumbColor = Color.LightGray,
                uncheckedTrackColor = SeverBackground
            )
        )
    }
}

@Composable
private fun SettingsSectionHeader(number: String, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Spacer(modifier = Modifier.width(12.dp))
        Text(number, color = SeverWarning, fontFamily = JetbrainsMono, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.width(8.dp))
        Text(title, color = Color.White, fontFamily = JetbrainsMono, fontSize = 14.sp)
    }
}

@Composable
private fun SettingsProtocolItem(
    title: String,
    value: String,
    onClick: () -> Unit,
    icon: ImageVector
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = SeverSurface),
        shape = RoundedCornerShape(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = Color.White)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(title, color = Color.White, fontSize = 14.sp, fontFamily = JetbrainsMono)
            Spacer(modifier = Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(value, color = Color.Gray, fontSize = 14.sp, fontFamily = JetbrainsMono)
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

@Composable
private fun SettingsSwitchItem(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, color = Color.White, fontSize = 14.sp, fontFamily = JetbrainsMono)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = SeverWarning,
                uncheckedThumbColor = Color.LightGray,
                uncheckedTrackColor = SeverBackground
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSegmentedButtonItem(
    title: String,
    selected: JudgementMode,
    onSelect: (JudgementMode) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(title, color = Color.White, fontSize = 14.sp, fontFamily = JetbrainsMono)
        Spacer(modifier = Modifier.height(8.dp))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            JudgementMode.values().forEach { mode ->
                SegmentedButton(
                    shape = RoundedCornerShape(10),
                    onClick = { onSelect(mode) },
                    selected = selected == mode,
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = SeverWarning,
                        activeContentColor = Color.White,
                        inactiveContainerColor = SeverBackground,
                        inactiveContentColor = Color.White,
                        activeBorderColor = SeverWarning
                    )
                ) {
                    Text(mode.name, fontFamily = JetbrainsMono)
                }
            }
        }
    }
}


@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun SettingsScreenPreview() {
    SeverTheme {
        val previewState = SettingsUiState(
            resetHour = 0,
            resetMinute = 0
        )
        SettingsScreenContent(
            uiState = previewState,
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

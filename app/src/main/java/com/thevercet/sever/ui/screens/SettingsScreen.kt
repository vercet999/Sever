package com.thevercet.sever.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.widget.Toast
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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Timer
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import com.thevercet.sever.reality.data.RealityCheckInterval
import com.thevercet.sever.ui.components.CustomTimePickerDialog
import com.thevercet.sever.ui.components.DailyLimitDialog
import com.thevercet.sever.ui.components.PasscodeDialog
import com.thevercet.sever.ui.components.SeverIconBadge
import com.thevercet.sever.ui.components.SeverSectionLabel
import com.thevercet.sever.ui.theme.AccentPreset
import com.thevercet.sever.ui.theme.FontScalePreset
import com.thevercet.sever.ui.theme.LocalSeverIsDark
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
import com.thevercet.sever.ui.theme.ThemeMode
import com.thevercet.sever.ui.viewmodel.SettingsUiState
import com.thevercet.sever.ui.viewmodel.SettingsViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateToMonitoredApps: () -> Unit,
    onNavigateToSeverances: () -> Unit,
    onNavigateToRealityArchive: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val showPasscodeDialog by viewModel.showPasscodeDialog.collectAsState()
    val isVerification by viewModel.passcodeVerificationMode.collectAsState()
    var showTimePicker by remember { mutableStateOf(false) }
    var showQuietStartPicker by remember { mutableStateOf(false) }
    var showQuietEndPicker by remember { mutableStateOf(false) }
    var showDailyCapDialog by remember { mutableStateOf(false) }
    var pendingEnableAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var pendingDeniedAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val context = LocalContext.current

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            pendingEnableAction?.invoke()
        } else {
            val fallback = pendingDeniedAction
            if (fallback != null) {
                fallback()
            } else {
                Toast.makeText(
                    context,
                    "Notification permission required to enable this alert",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        pendingEnableAction = null
        pendingDeniedAction = null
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

    fun runWithNotificationPermission(
        onDenied: (() -> Unit)? = null,
        action: () -> Unit
    ) {
        if (hasNotificationPermission(context)) {
            action()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pendingEnableAction = action
            pendingDeniedAction = onDenied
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

    if (showQuietStartPicker) {
        val currentStart = uiState.realityCheckSettings.quietPeriodStartMinutes
        CustomTimePickerDialog(
            onDismissRequest = { showQuietStartPicker = false },
            onConfirm = { hour, minute ->
                viewModel.setRealityCheckQuietPeriod(startMinutes = hour * 60 + minute)
                showQuietStartPicker = false
            },
            initialHour = currentStart / 60,
            initialMinute = currentStart % 60
        )
    }

    if (showQuietEndPicker) {
        val currentEnd = uiState.realityCheckSettings.quietPeriodEndMinutes
        CustomTimePickerDialog(
            onDismissRequest = { showQuietEndPicker = false },
            onConfirm = { hour, minute ->
                viewModel.setRealityCheckQuietPeriod(endMinutes = hour * 60 + minute)
                showQuietEndPicker = false
            },
            initialHour = currentEnd / 60,
            initialMinute = currentEnd % 60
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
            onThemeModeChange = viewModel::setThemeMode,
            onAccentPresetChange = viewModel::setAccentPreset,
            onFontScalePresetChange = viewModel::setFontScalePreset,
            onShowFailureOnWidgetsChange = viewModel::setShowFailureOnWidgets,
            onShowFailureNotificationsChange = { enabled ->
                if (enabled) runWithNotificationPermission { viewModel.setShowFailureNotifications(true) }
                else viewModel.setShowFailureNotifications(false)
            },
            onBiometricLockChange = viewModel::onBiometricLockToggled,
            onMonitoredAppsClick = onNavigateToMonitoredApps,
            onSeverancesClick = onNavigateToSeverances,
            onRealityArchiveClick = onNavigateToRealityArchive,
            onRealityChecksChange = { enabled ->
                if (enabled) {
                    runWithNotificationPermission(
                        onDenied = {
                            viewModel.setRealityChecks(true)
                            viewModel.setRealityCheckDelivery(notifications = false, inApp = true)
                            Toast.makeText(
                                context,
                                "Reality checks enabled (in-app only; notifications denied)",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    ) {
                        viewModel.setRealityChecks(true)
                    }
                } else {
                    viewModel.setRealityChecks(false)
                }
            },
            onRealityIntervalChange = viewModel::setRealityCheckInterval,
            onRealityCustomIntervalChange = viewModel::setRealityCheckCustomIntervalMinutes,
            onRealityTriggerChange = viewModel::setRealityCheckTrigger,
            onRealityDeliveryChange = { notifications, inApp ->
                if (notifications == true) {
                    runWithNotificationPermission {
                        viewModel.setRealityCheckDelivery(notifications = true, inApp = inApp)
                    }
                } else {
                    viewModel.setRealityCheckDelivery(notifications = notifications, inApp = inApp)
                }
            },
            onRealityQuietToggle = { enabled -> viewModel.setRealityCheckQuietPeriod(enabled = enabled) },
            onRealityQuietStartClick = { showQuietStartPicker = true },
            onRealityQuietEndClick = { showQuietEndPicker = true },
            onRealityUsageThresholdChange = viewModel::setRealityCheckUsageThreshold,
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
    onThemeModeChange: (ThemeMode) -> Unit = {},
    onAccentPresetChange: (AccentPreset) -> Unit = {},
    onFontScalePresetChange: (FontScalePreset) -> Unit = {},
    onShowFailureOnWidgetsChange: (Boolean) -> Unit,
    onShowFailureNotificationsChange: (Boolean) -> Unit,
    onBiometricLockChange: (Boolean) -> Unit,
    onMonitoredAppsClick: () -> Unit,
    onSeverancesClick: () -> Unit,
    onRealityArchiveClick: () -> Unit = {},
    onRealityChecksChange: (Boolean) -> Unit,
    onRealityIntervalChange: (RealityCheckInterval) -> Unit = {},
    onRealityCustomIntervalChange: (Int) -> Unit = {},
    onRealityTriggerChange: (Boolean?, Boolean?, Boolean?, Boolean?) -> Unit = { _, _, _, _ -> },
    onRealityDeliveryChange: (Boolean?, Boolean?) -> Unit = { _, _ -> },
    onRealityQuietToggle: (Boolean) -> Unit = {},
    onRealityQuietStartClick: () -> Unit = {},
    onRealityQuietEndClick: () -> Unit = {},
    onRealityUsageThresholdChange: (Int) -> Unit = {},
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
                SeverSectionLabel(text = "Appearance", modifier = Modifier.padding(start = 4.dp, bottom = 10.dp))
                SettingsGroupCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Theme",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = SeverTextPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        SegmentedOptionRow(
                            options = ThemeMode.entries,
                            selected = uiState.themeMode,
                            labelOf = { it.label },
                            onSelect = onThemeModeChange
                        )
                    }
                    SettingsDivider()
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Accent color",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                color = SeverTextPrimary
                            )
                            Text(
                                text = uiState.accentPreset.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = SeverAccent
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        AccentColorSwatchRow(
                            selected = uiState.accentPreset,
                            onSelect = onAccentPresetChange
                        )
                    }
                    SettingsDivider()
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Font size",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                color = SeverTextPrimary
                            )
                            Text(
                                text = "${(uiState.fontScalePreset.scale * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                color = SeverTextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        SegmentedOptionRow(
                            options = FontScalePreset.entries,
                            selected = uiState.fontScalePreset,
                            labelOf = { it.label },
                            onSelect = onFontScalePresetChange
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Aa — Time is not replaceable.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SeverTextTertiary
                        )
                    }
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
                    AnimatedVisibility(visible = uiState.realityChecks) {
                        RealityCheckConfigDisclosure(
                            settings = uiState.realityCheckSettings,
                            onIntervalChange = onRealityIntervalChange,
                            onCustomIntervalChange = onRealityCustomIntervalChange,
                            onTriggerChange = onRealityTriggerChange,
                            onDeliveryChange = onRealityDeliveryChange,
                            onQuietToggle = onRealityQuietToggle,
                            onQuietStartClick = onRealityQuietStartClick,
                            onQuietEndClick = onRealityQuietEndClick,
                            onUsageThresholdChange = onRealityUsageThresholdChange
                        )
                    }
                    SettingsDivider()
                    SettingsRowItem(
                        icon = Icons.Default.History,
                        title = "Reality archive",
                        showChevron = true,
                        onClick = onRealityArchiveClick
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

@Composable
private fun RealityCheckConfigDisclosure(
    settings: com.thevercet.sever.reality.data.RealityCheckSettings,
    onIntervalChange: (RealityCheckInterval) -> Unit,
    onCustomIntervalChange: (Int) -> Unit,
    onTriggerChange: (Boolean?, Boolean?, Boolean?, Boolean?) -> Unit,
    onDeliveryChange: (Boolean?, Boolean?) -> Unit,
    onQuietToggle: (Boolean) -> Unit,
    onQuietStartClick: () -> Unit,
    onQuietEndClick: () -> Unit,
    onUsageThresholdChange: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val intervalSummary = if (settings.interval == RealityCheckInterval.CUSTOM) {
        "${settings.customIntervalMinutes}m"
    } else {
        settings.interval.label
    }

    Column {
        SettingsDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Configure checks",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = SeverTextSecondary
                )
                Text(
                    text = "Every $intervalSummary · ${if (settings.quietPeriodEnabled) "Quiet hours on" else "No quiet hours"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = SeverTextTertiary
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                tint = SeverTextTertiary
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SeverBackground.copy(alpha = 0.5f))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Interval",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = SeverTextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RealityCheckInterval.entries.forEach { option ->
                        val selected = settings.interval == option
                        val label = when (option) {
                            RealityCheckInterval.TWO_HOURS -> "2h"
                            RealityCheckInterval.THREE_HOURS -> "3h"
                            RealityCheckInterval.FOUR_HOURS -> "4h"
                            RealityCheckInterval.CUSTOM -> "Custom"
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) SeverAccentMuted else SeverSurfaceElevated)
                                .clickable { onIntervalChange(option) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (selected) SeverAccent else SeverTextSecondary
                            )
                        }
                    }
                }

                if (settings.interval == RealityCheckInterval.CUSTOM) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Custom interval",
                            style = MaterialTheme.typography.bodySmall,
                            color = SeverTextSecondary
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CompactStepperButton("−") {
                                onCustomIntervalChange((settings.customIntervalMinutes - 15).coerceAtLeast(15))
                            }
                            Text(
                                text = "${settings.customIntervalMinutes}m",
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                color = SeverTextPrimary
                            )
                            CompactStepperButton("+") {
                                onCustomIntervalChange((settings.customIntervalMinutes + 15).coerceAtMost(360))
                            }
                        }
                    }
                }

                SettingsDivider()

                Text(
                    text = "Triggers",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = SeverTextSecondary
                )
                CompactSwitchRow("Time-based", settings.timeBasedEnabled) {
                    onTriggerChange(it, null, null, null)
                }
                CompactSwitchRow("Usage-based", settings.usageBasedEnabled) {
                    onTriggerChange(null, it, null, null)
                }
                CompactSwitchRow("Directive-based", settings.directiveBasedEnabled) {
                    onTriggerChange(null, null, it, null)
                }
                CompactSwitchRow("System enforcement", settings.systemBasedEnabled) {
                    onTriggerChange(null, null, null, it)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Aggregate usage threshold",
                        style = MaterialTheme.typography.bodySmall,
                        color = SeverTextSecondary
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CompactStepperButton("−") {
                            onUsageThresholdChange((settings.aggregateUsageThresholdMinutes - 15).coerceAtLeast(15))
                        }
                        Text(
                            text = "${settings.aggregateUsageThresholdMinutes}m",
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            color = SeverTextPrimary
                        )
                        CompactStepperButton("+") {
                            onUsageThresholdChange((settings.aggregateUsageThresholdMinutes + 15).coerceAtMost(360))
                        }
                    }
                }

                SettingsDivider()

                Text(
                    text = "Delivery",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = SeverTextSecondary
                )
                CompactSwitchRow("Notifications", settings.notificationsEnabled) {
                    onDeliveryChange(it, null)
                }
                CompactSwitchRow("In-app overlay", settings.inAppEnabled) {
                    onDeliveryChange(null, it)
                }

                SettingsDivider()

                CompactSwitchRow("Quiet period", settings.quietPeriodEnabled, onQuietToggle)
                if (settings.quietPeriodEnabled) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuietTimePill(
                            label = "Start",
                            minutes = settings.quietPeriodStartMinutes,
                            onClick = onQuietStartClick,
                            modifier = Modifier.weight(1f)
                        )
                        QuietTimePill(
                            label = "End",
                            minutes = settings.quietPeriodEndMinutes,
                            onClick = onQuietEndClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = SeverTextPrimary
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
private fun CompactStepperButton(
    symbol: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = SeverSurfaceElevated,
        border = BorderStroke(1.dp, SeverBorder),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = symbol,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = SeverAccent,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun QuietTimePill(
    label: String,
    minutes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val h24 = (minutes / 60).coerceIn(0, 23)
    val m = (minutes % 60).coerceIn(0, 59)
    val h12 = if (h24 == 0) 12 else if (h24 > 12) h24 - 12 else h24
    val amPm = if (h24 < 12) "AM" else "PM"
    val text = String.format(Locale.getDefault(), "%02d:%02d %s", h12, m, amPm)
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = SeverSurfaceElevated,
        border = BorderStroke(1.dp, SeverBorder),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SeverTextTertiary
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum"
                ),
                color = SeverTextPrimary
            )
        }
    }
}

@Composable
private fun <T> SegmentedOptionRow(
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SeverBackground)
            .padding(4.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (isSelected) SeverAccentMuted else Color.Transparent)
                    .clickable { onSelect(option) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = labelOf(option),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = if (isSelected) SeverAccent else SeverTextSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun AccentColorSwatchRow(
    selected: AccentPreset,
    onSelect: (AccentPreset) -> Unit
) {
    val isDark = LocalSeverIsDark.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AccentPreset.entries.forEach { preset ->
            val isSelected = preset == selected
            val swatchColor = if (isDark) preset.darkColor else preset.lightColor
            val checkColor = if (isDark) preset.onAccentDark else preset.onAccentLight

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelect(preset) }
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(swatchColor)
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) SeverTextPrimary else SeverBorder,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "${preset.label} selected",
                            tint = checkColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = preset.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    ),
                    color = if (isSelected) SeverTextPrimary else SeverTextTertiary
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

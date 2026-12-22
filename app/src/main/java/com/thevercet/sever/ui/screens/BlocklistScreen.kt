package com.thevercet.sever.ui.screens

import android.app.Activity
import android.net.VpnService
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.thevercet.sever.data.local.SiteSeverance
import com.thevercet.sever.service.SeverVpnService
import com.thevercet.sever.ui.components.SeverIconBadge
import com.thevercet.sever.ui.components.SeverSectionLabel
import com.thevercet.sever.ui.components.SeverStatusPill
import com.thevercet.sever.ui.theme.SeverAccent
import com.thevercet.sever.ui.theme.SeverAccentMuted
import com.thevercet.sever.ui.theme.SeverBackground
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
import com.thevercet.sever.ui.viewmodel.SeveranceViewModel
import com.thevercet.sever.util.DomainUtils
import kotlinx.coroutines.delay

@Composable
fun BlocklistScreen(
    viewModel: SeveranceViewModel = hiltViewModel()
) {
    val severances by viewModel.severances.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val vpnActive by SeverVpnService.isActive.collectAsStateWithLifecycle()
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var pendingDomain by remember { mutableStateOf<String?>(null) }
    var pendingDays by remember { mutableIntStateOf(15) }

    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1_000)
        }
    }

    LaunchedEffect(severances) {
        val hasActive = severances.any { it.expiresAt > System.currentTimeMillis() }
        if (hasActive && !SeverVpnService.isActive.value && VpnService.prepare(context) == null) {
            SeverVpnService.start(context)
        }
    }

    val vpnPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val domain = pendingDomain
        val days = pendingDays
        pendingDomain = null
        if (result.resultCode == Activity.RESULT_OK) {
            errorMessage = null
            if (domain != null) {
                viewModel.sever(domain, days) {
                    SeverVpnService.start(context)
                }
            } else {
                SeverVpnService.start(context)
            }
        } else {
            errorMessage = "VPN permission is required to activate domain blocking."
        }
    }

    fun requestSeverance(domain: String, days: Int) {
        errorMessage = null
        val prepareIntent = VpnService.prepare(context)
        if (prepareIntent != null) {
            pendingDomain = domain
            pendingDays = days
            vpnPermissionLauncher.launch(prepareIntent)
        } else {
            viewModel.sever(domain, days) {
                SeverVpnService.start(context)
            }
        }
    }

    fun activateVpn() {
        errorMessage = null
        val prepareIntent = VpnService.prepare(context)
        if (prepareIntent != null) {
            pendingDomain = null
            vpnPermissionLauncher.launch(prepareIntent)
        } else {
            SeverVpnService.start(context)
        }
    }

    BlocklistContent(
        severances = severances,
        now = now,
        vpnActive = vpnActive,
        errorMessage = errorMessage,
        onDismissError = { errorMessage = null },
        onRequestSeverance = { domain, days -> requestSeverance(domain, days) },
        onActivateVpn = { activateVpn() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlocklistContent(
    severances: List<SiteSeverance>,
    now: Long,
    vpnActive: Boolean,
    errorMessage: String? = null,
    onDismissError: () -> Unit = {},
    onRequestSeverance: (String, Int) -> Unit,
    onActivateVpn: () -> Unit = {}
) {
    var domainInput by remember { mutableStateOf("") }
    var selectedDuration by remember { mutableStateOf("15D") }
    var customEndDateMillis by remember { mutableStateOf<Long?>(null) }
    var showCustomDatePicker by remember { mutableStateOf(false) }
    var showConfirmationDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var pendingNormalizedDomain by remember { mutableStateOf<String?>(null) }

    val durations = listOf("1D", "7D", "15D", "30D", "Custom")
    val customDays = remember(customEndDateMillis, now) {
        val target = customEndDateMillis ?: return@remember null
        val diffMs = (target - now).coerceAtLeast(1L)
        ((diffMs + 86_399_999L) / 86_400_000L).toInt().coerceAtLeast(1)
    }
    val customDateLabel = remember(customEndDateMillis) {
        val target = customEndDateMillis ?: return@remember null
        java.text.SimpleDateFormat("MMM d, yyyy", java.util.Locale.getDefault()).format(java.util.Date(target))
    }
    val activeSeverances = remember(severances, now) {
        severances.filter { it.expiresAt > now }
    }
    val displayError = validationError ?: errorMessage

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = SeverSurface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Site severance",
                    style = MaterialTheme.typography.titleMedium,
                    color = SeverTextPrimary
                )
            },
            text = {
                Text(
                    "Blocks a domain and its subdomains locally via Android's VPN service. Sever does not route your traffic to a remote server.\n\n" +
                        "• Enter a domain like instagram.com — full URLs are normalized automatically.\n" +
                        "• Choose a lock duration and confirm. Android may ask you to allow a VPN connection.\n" +
                        "• Severances persist across restarts. You can remove one early from Settings → Site severances.\n" +
                        "• Apps using private DNS, DoH/DoT, or hardcoded IPs may bypass DNS filtering.",
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                    color = SeverTextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text("Got it", color = SeverAccent, style = MaterialTheme.typography.labelLarge)
                }
            }
        )
    }

    if (showCustomDatePicker) {
        val startOfTomorrowUtc = remember(now) {
            val utcCal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
                timeInMillis = now
                set(java.util.Calendar.HOUR_OF_DAY, 0)
                set(java.util.Calendar.MINUTE, 0)
                set(java.util.Calendar.SECOND, 0)
                set(java.util.Calendar.MILLISECOND, 0)
                add(java.util.Calendar.DAY_OF_YEAR, 1)
            }
            utcCal.timeInMillis
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = customEndDateMillis ?: (startOfTomorrowUtc + 14L * 86_400_000L),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis >= startOfTomorrowUtc
            }
        )
        DatePickerDialog(
            onDismissRequest = { showCustomDatePicker = false },
            colors = DatePickerDefaults.colors(containerColor = SeverSurface),
            confirmButton = {
                TextButton(
                    onClick = {
                        val pickedUtc = datePickerState.selectedDateMillis
                        if (pickedUtc != null && pickedUtc >= startOfTomorrowUtc) {
                            // Anchor expiry to end-of-day in local time for the chosen calendar date.
                            val utcPicked = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = pickedUtc
                            }
                            val localEnd = java.util.Calendar.getInstance().apply {
                                set(
                                    utcPicked.get(java.util.Calendar.YEAR),
                                    utcPicked.get(java.util.Calendar.MONTH),
                                    utcPicked.get(java.util.Calendar.DAY_OF_MONTH),
                                    23, 59, 59
                                )
                                set(java.util.Calendar.MILLISECOND, 999)
                            }.timeInMillis
                            customEndDateMillis = localEnd
                            selectedDuration = "Custom"
                        }
                        showCustomDatePicker = false
                    }
                ) {
                    Text("Set date", color = SeverAccent, style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomDatePicker = false }) {
                    Text("Cancel", color = SeverTextSecondary, style = MaterialTheme.typography.labelLarge)
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = SeverSurface,
                    titleContentColor = SeverTextSecondary,
                    headlineContentColor = SeverTextPrimary,
                    weekdayContentColor = SeverTextTertiary,
                    subheadContentColor = SeverTextSecondary,
                    dayContentColor = SeverTextPrimary,
                    disabledDayContentColor = SeverTextTertiary.copy(alpha = 0.4f),
                    selectedDayContainerColor = SeverAccent,
                    selectedDayContentColor = SeverDark,
                    todayContentColor = SeverAccent,
                    todayDateBorderColor = SeverAccent
                )
            )
        }
    }

    if (showConfirmationDialog) {
        val domain = pendingNormalizedDomain.orEmpty()
        val days = if (selectedDuration == "Custom") {
            customDays ?: 15
        } else {
            selectedDuration.removeSuffix("D").toIntOrNull() ?: 15
        }
        val durationLabel = if (selectedDuration == "Custom" && customDateLabel != null) {
            "$customDateLabel ($days days)"
        } else {
            selectedDuration
        }
        ConfirmationDialog(
            domain = domain,
            durationLabel = durationLabel,
            onDismissRequest = { showConfirmationDialog = false },
            onConfirm = {
                showConfirmationDialog = false
                onDismissError()
                onRequestSeverance(domain, days)
                domainInput = ""
                pendingNormalizedDomain = null
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Blocklist",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SeverTextPrimary
                    )
                },
                actions = {
                    IconButton(onClick = { showHelpDialog = true }) {
                        Icon(
                            Icons.AutoMirrored.Outlined.HelpOutline,
                            contentDescription = "Help",
                            tint = SeverTextSecondary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SeverBackground)
            )
        },
        containerColor = SeverBackground
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Column {
                    SeverSectionLabel(text = "Target domain")
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = domainInput,
                        onValueChange = {
                            domainInput = it
                            validationError = null
                            onDismissError()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                text = "e.g. instagram.com",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SeverTextTertiary
                            )
                        },
                        trailingIcon = {
                            Icon(Icons.Default.Link, contentDescription = null, tint = SeverTextTertiary)
                        },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = SeverTextPrimary),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SeverSurface,
                            unfocusedContainerColor = SeverSurface,
                            focusedBorderColor = SeverAccent.copy(alpha = 0.6f),
                            unfocusedBorderColor = SeverBorder,
                            cursorColor = SeverAccent,
                            focusedTextColor = SeverTextPrimary,
                            unfocusedTextColor = SeverTextPrimary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = displayError ?: "Subdomains are blocked automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (displayError != null) SeverWarning else SeverTextTertiary
                    )
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SeverSurface,
                    border = BorderStroke(1.dp, SeverBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Timer,
                                contentDescription = null,
                                tint = SeverAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Lock duration",
                                style = MaterialTheme.typography.titleSmall,
                                color = SeverTextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SeverBackground)
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            durations.forEach { duration ->
                                val selected = selectedDuration == duration
                                Box(
                                    modifier = Modifier
                                        .weight(if (duration == "Custom") 1.35f else 1f)
                                        .height(38.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (selected) SeverAccentMuted else Color.Transparent)
                                        .clickable {
                                            if (duration == "Custom") {
                                                showCustomDatePicker = true
                                            } else {
                                                selectedDuration = duration
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = duration,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = if (selected) SeverAccent else SeverTextSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        if (selectedDuration == "Custom" && customDateLabel != null && customDays != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SeverAccentMuted)
                                    .clickable { showCustomDatePicker = true }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarToday,
                                        contentDescription = null,
                                        tint = SeverAccent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Until $customDateLabel · $customDays ${if (customDays == 1) "day" else "days"}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = SeverAccent
                                    )
                                }
                                Text(
                                    text = "Change",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SeverTextSecondary
                                )
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        val normalized = DomainUtils.normalize(domainInput)
                        if (normalized == null) {
                            validationError = "Enter a valid domain like instagram.com"
                        } else {
                            validationError = null
                            pendingNormalizedDomain = normalized
                            showConfirmationDialog = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SeverAccent,
                        contentColor = SeverDark,
                        disabledContainerColor = SeverSurfaceElevated,
                        disabledContentColor = SeverTextTertiary
                    ),
                    enabled = domainInput.isNotBlank()
                ) {
                    Icon(Icons.Default.LinkOff, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sever domain",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }

            if (activeSeverances.isNotEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (vpnActive) SeverSurface else SeverWarningMuted,
                        border = BorderStroke(
                            1.dp,
                            if (vpnActive) SeverAccent.copy(alpha = 0.25f) else SeverWarning.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            SeverStatusPill(
                                label = if (vpnActive) "DNS filter active" else "DNS filter inactive",
                                dotColor = if (vpnActive) SeverAccent else SeverWarning,
                                containerColor = if (vpnActive) SeverAccentMuted else SeverWarningMuted
                            )
                            if (!vpnActive) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Saved domains won't be blocked until the local VPN filter is running.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SeverTextSecondary
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = onActivateVpn,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SeverWarning,
                                        contentColor = SeverDark
                                    )
                                ) {
                                    Text(
                                        text = "Activate filter",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SeverSectionLabel(text = "Active severances")
                    Text(
                        text = "${activeSeverances.size}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = SeverTextTertiary
                    )
                }
            }

            if (activeSeverances.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SeverSurface,
                        border = BorderStroke(1.dp, SeverBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No domains are currently blocked.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SeverTextTertiary,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                items(activeSeverances, key = { it.id }) { severance ->
                    ActiveSeveranceItem(severance = severance, now = now)
                }
            }

            item { Spacer(modifier = Modifier.height(104.dp)) }
        }
    }
}

@Composable
private fun ConfirmationDialog(
    domain: String,
    durationLabel: String,
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        containerColor = SeverSurface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "Block $domain?",
                style = MaterialTheme.typography.titleMedium,
                color = SeverTextPrimary
            )
        },
        text = {
            Text(
                text = "Sever's local DNS filter will block $domain and its subdomains for $durationLabel. You can remove it early from Settings → Site severances.",
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                color = SeverTextSecondary
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SeverAccent,
                    contentColor = SeverDark
                )
            ) {
                Text("Confirm", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel", color = SeverTextSecondary)
            }
        }
    )
}

@Composable
fun ActiveSeveranceItem(severance: SiteSeverance, now: Long) {
    val totalDuration = (severance.expiresAt - severance.createdAt).coerceAtLeast(1L)
    val elapsed = (now - severance.createdAt).coerceIn(0L, totalDuration)
    val progress = (elapsed.toFloat() / totalDuration.toFloat()).coerceIn(0f, 1f)
    val remaining = (severance.expiresAt - now).coerceAtLeast(0L)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SeverSurface,
        border = BorderStroke(1.dp, SeverBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SeverIconBadge(
                icon = Icons.Outlined.Language,
                tint = SeverAccent,
                containerColor = SeverAccentMuted,
                size = 40.dp,
                iconSize = 18.dp
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = severance.domain,
                    style = MaterialTheme.typography.titleSmall,
                    color = SeverTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(7.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape),
                    color = SeverAccent,
                    trackColor = SeverSurfaceElevated
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatRemaining(remaining),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFeatureSettings = "tnum",
                        fontWeight = FontWeight.Bold
                    ),
                    color = SeverTextPrimary
                )
                Text(
                    text = "left",
                    style = MaterialTheme.typography.labelSmall,
                    color = SeverTextTertiary
                )
            }
        }
    }
}

private fun formatRemaining(remainingMs: Long): String {
    val totalSeconds = (remainingMs / 1000L).coerceAtLeast(0L)
    val days = totalSeconds / 86_400L
    val hours = (totalSeconds % 86_400L) / 3_600L
    val minutes = (totalSeconds % 3_600L) / 60L
    val seconds = totalSeconds % 60L
    return when {
        days > 0 -> "${days}d ${hours.toString().padStart(2, '0')}h"
        hours > 0 -> "${hours}h ${minutes.toString().padStart(2, '0')}m"
        else -> "${minutes}m ${seconds.toString().padStart(2, '0')}s"
    }
}

@Preview
@Composable
fun BlocklistScreenPreview() {
    val now = System.currentTimeMillis()
    SeverTheme {
        BlocklistContent(
            severances = listOf(
                SiteSeverance(
                    id = 1,
                    domain = "instagram.com",
                    createdAt = now,
                    duration = 90L * 24 * 60 * 60 * 1000,
                    expiresAt = now + 90L * 24 * 60 * 60 * 1000
                )
            ),
            now = now,
            vpnActive = true,
            onRequestSeverance = { _, _ -> }
        )
    }
}

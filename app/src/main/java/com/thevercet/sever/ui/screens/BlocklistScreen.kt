package com.thevercet.sever.ui.screens

import android.app.Activity
import android.net.VpnService
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.thevercet.sever.data.local.SiteSeverance
import com.thevercet.sever.service.SeverVpnService
import com.thevercet.sever.ui.theme.*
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
    var pendingDays by remember { mutableIntStateOf(90) }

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
    var selectedDuration by remember { mutableStateOf("90D") }
    var showConfirmationDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var pendingNormalizedDomain by remember { mutableStateOf<String?>(null) }

    val durations = listOf("1D", "7D", "15D", "30D", "60D", "90D")
    val activeSeverances = remember(severances, now) {
        severances.filter { it.expiresAt > now }
    }
    val displayError = validationError ?: errorMessage

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = SeverSurface,
            title = {
                Text(
                    "SITE SEVERANCE",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontFamily = JetbrainsMono
                )
            },
            text = {
                Text(
                    "Site severance blocks a domain and its subdomains by running a local DNS filter through Android's VPN service. The filter runs on this device; Sever does not route your traffic to a remote server.\n\n" +
                        "• Enter a domain like instagram.com. Full URLs are normalized automatically.\n" +
                        "• Choose a lock duration and confirm. Android may ask you to allow a VPN connection.\n" +
                        "• Severances are saved and survive app restarts. While any severance is active, the filter keeps running; if Android disconnects it, reactivate it from this screen.\n" +
                        "• Severances stay active until their countdown expires, but you can remove one early from Settings → Site Severances. Adding the same domain again extends its timer.\n" +
                        "• Blocking is DNS-based. Apps using private DNS, DNS-over-HTTPS/TLS, or hardcoded IP addresses may bypass it, and disabling the VPN disables blocking.",
                    color = Color.Gray,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text("GOT IT", color = SeverAccent, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showConfirmationDialog) {
        val domain = pendingNormalizedDomain.orEmpty()
        val days = selectedDuration.removeSuffix("D").toIntOrNull() ?: 1
        ConfirmationDialog(
            domain = domain,
            durationLabel = selectedDuration,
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
                        "SITE SEVERANCE",
                        fontFamily = JetbrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        letterSpacing = 2.sp
                    )
                },
                actions = {
                    IconButton(onClick = { showHelpDialog = true }) {
                        Icon(Icons.AutoMirrored.Outlined.HelpOutline, contentDescription = "Help", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = SeverBackground,
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = SeverBackground
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            // Target Domain Section
            item {
                Column {
                    Text(
                        "TARGET DOMAIN",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetbrainsMono
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = domainInput,
                        onValueChange = {
                            domainInput = it
                            validationError = null
                            onDismissError()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SeverSurface, RoundedCornerShape(8.dp)),
                        placeholder = {
                            Text(
                                "Enter Domain (e.g. Instagram.com)",
                                color = Color.Gray,
                                fontSize = 14.sp
                            )
                        },
                        trailingIcon = {
                            Icon(Icons.Default.Link, contentDescription = null, tint = Color.Gray)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SeverAccent.copy(alpha = 0.5f),
                            unfocusedBorderColor = Color.Transparent,
                            cursorColor = SeverAccent
                        ),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (displayError != null) {
                        Text(
                            displayError,
                            color = SeverWarning,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            "Enter a domain like instagram.com. Subdomains are blocked too.",
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Lock Duration Section
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SeverSurface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Outlined.Timer,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "LOCK DURATION",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                fontFamily = JetbrainsMono
                            )
                        }
                        Text(
                            "Select the timeframe for this severance protocol.",
                            color = SeverAccent,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            durations.forEach { duration ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selectedDuration == duration) SeverAccent else Color.Transparent)
                                        .clickable { selectedDuration = duration },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = duration,
                                        color = if (selectedDuration == duration) Color.Black else Color.Gray,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Sever Button
            item {
                Button(
                    onClick = {
                        val normalized = DomainUtils.normalize(domainInput)
                        if (normalized == null) {
                            validationError = "That does not look like a valid domain. Try instagram.com"
                        } else {
                            validationError = null
                            pendingNormalizedDomain = normalized
                            showConfirmationDialog = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SeverAccent,
                        contentColor = Color.Black
                    ),
                    enabled = domainInput.isNotBlank()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LinkOff, contentDescription = null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "SEVER CONNECTION",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            fontFamily = JetbrainsMono
                        )
                    }
                }
            }

            // VPN filter status
            if (activeSeverances.isNotEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SeverSurface),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (vpnActive) SeverAccent.copy(alpha = 0.4f) else SeverWarning.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(
                                            if (vpnActive) SeverAccent else SeverWarning,
                                            CircleShape
                                        )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    if (vpnActive) "DNS FILTER ACTIVE" else "DNS FILTER INACTIVE",
                                    color = if (vpnActive) SeverAccent else SeverWarning,
                                    fontFamily = JetbrainsMono,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                            if (!vpnActive) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "Severances are saved, but domains are not being blocked until the VPN filter is active.",
                                    color = Color.Gray,
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = onActivateVpn,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SeverWarning,
                                        contentColor = Color.Black
                                    )
                                ) {
                                    Text(
                                        "ACTIVATE FILTER",
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = JetbrainsMono,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Active Severances Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "ACTIVE SEVERANCES",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        fontFamily = JetbrainsMono
                    )
                    Surface(
                        color = SeverAccent.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, SeverAccent)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.6.dp)
                                    .background(SeverAccent, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "${activeSeverances.size} ACTIVE",
                                color = SeverAccent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Active Severances List
            if (activeSeverances.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No active site severances",
                            color = Color.Gray,
                            fontFamily = JetbrainsMono,
                            fontSize = 12.sp
                        )
                    }
                }
            } else {
                items(activeSeverances, key = { it.id }) { severance ->
                    ActiveSeveranceItem(severance = severance, now = now)
                }
            }

            item { Spacer(modifier = Modifier.height(140.dp)) }
        }
    }
}

@Composable
fun ConfirmationDialog(
    domain: String,
    durationLabel: String,
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        containerColor = SeverSurface,
        title = {
            Text(
                "Confirm Domain Severance",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontFamily = JetbrainsMono
            )
        },
        text = {
            Text(
                "Sever's local DNS filter will block $domain and its subdomains for $durationLabel. The severance stays active across restarts until the timer expires. You can remove it early from Settings → Site Severances. Adding the same domain again extends the timer.\n\n" +
                    "Android may ask you to allow a VPN connection to run the local filter.",
                color = Color.Gray,
                fontSize = 14.sp
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SeverAccent,
                    contentColor = Color.Black
                )
            ) {
                Text("Confirm Severance")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel", color = Color.White)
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

    Card(
        colors = CardDefaults.cardColors(containerColor = SeverSurface),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                    .border(1.dp, Color.Gray.copy(alpha = 0.2f), RoundedCornerShape(4.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Language, contentDescription = null, tint = Color.Gray)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = severance.domain,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape),
                    color = SeverAccent,
                    trackColor = Color.DarkGray
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatRemaining(remaining),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    fontFamily = JetbrainsMono
                )
                Text(
                    text = "Remaining",
                    color = Color.Gray,
                    fontSize = 10.sp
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

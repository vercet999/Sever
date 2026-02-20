package com.thevercet.sever.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.thevercet.sever.R
import com.thevercet.sever.domain.model.AppInfo
import com.thevercet.sever.ui.theme.*
import com.thevercet.sever.ui.viewmodel.AppState
import com.thevercet.sever.ui.viewmodel.MonitorScreenState
import com.thevercet.sever.ui.viewmodel.MonitorViewModel
import com.thevercet.sever.ui.viewmodel.MonitoredApp

@Composable
fun MonitorScreen(
    viewModel: MonitorViewModel = hiltViewModel(),
    onNavigateToSettings: () -> Unit,
    onNavigateToWidgets: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var showAppDrawer by remember { mutableStateOf(false) }
    var showEmergencyOverrideDialog by remember { mutableStateOf(false) }

    MonitorScreenContent(
        state = state,
        showAppDrawer = showAppDrawer,
        onShowAppDrawerChange = { showAppDrawer = it },
        onConfirmAppSelection = { selectedApps ->
            viewModel.addMonitoredApps(selectedApps)
            showAppDrawer = false
        },
        showEmergencyOverrideDialog = showEmergencyOverrideDialog,
        onShowEmergencyOverrideDialogChange = { showEmergencyOverrideDialog = it },
        onConfirmOverride = { selectedApps ->
            selectedApps.forEach { app ->
                viewModel.grantExtraTime(app.packageName)
            }
            showEmergencyOverrideDialog = false
        },
        onNavigateToSettings = onNavigateToSettings,
        onNavigateToWidgets = onNavigateToWidgets
    )
}

@Composable
fun MonitorScreenContent(
    state: MonitorScreenState,
    showAppDrawer: Boolean,
    onShowAppDrawerChange: (Boolean) -> Unit,
    onConfirmAppSelection: (Set<AppInfo>) -> Unit,
    showEmergencyOverrideDialog: Boolean,
    onShowEmergencyOverrideDialogChange: (Boolean) -> Unit,
    onConfirmOverride: (Set<MonitoredApp>) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToWidgets: () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .blur(if (showAppDrawer || showEmergencyOverrideDialog) 8.dp else 0.dp),
            topBar = { SeverTopAppBar() },
            bottomBar = { SeverBottomNavBar(onNavigateToSettings = onNavigateToSettings, onNavigateToWidgets = onNavigateToWidgets) },
            containerColor = SeverBackground
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item { Spacer(modifier = Modifier.height(24.dp)) }
                item { YearProgress(daysRemaining = state.daysRemaining) }
                item { Spacer(modifier = Modifier.height(32.dp)) }
                item {
                    DailyAllocationRing(
                        totalAllocation = state.totalAllocation,
                        onAddAppClick = { onShowAppDrawerChange(true) }
                    )
                }
                item { Spacer(modifier = Modifier.height(32.dp)) }

                if (state.monitoredApps.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No apps being monitored yet", color = Color.Gray)
                        }
                    }
                } else {
                    item { ActiveLimitsSection(onOverrideClick = {
                        onShowEmergencyOverrideDialogChange(
                            true
                        )
                    })
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                    items(state.monitoredApps) { app ->
                        AppStatusItem(app = app)
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }

        AnimatedVisibility(
            visible = showAppDrawer,
            enter = fadeIn(animationSpec = tween(300)),
            exit = fadeOut(animationSpec = tween(300))
        ) {
            AppDrawer(
                onDismiss = { onShowAppDrawerChange(false) },
                onConfirm = onConfirmAppSelection
            )
        }

        AnimatedVisibility(
            visible = showEmergencyOverrideDialog,
            enter = fadeIn(animationSpec = tween(300)),
            exit = fadeOut(animationSpec = tween(300))
        ) {
            val severedApps = state.monitoredApps.filter { it.state == AppState.SEVERED }
            EmergencyOverrideDialog(
                severedApps = severedApps,
                onDismiss = { onShowEmergencyOverrideDialogChange(false) },
                onConfirm = onConfirmOverride
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeverTopAppBar() {
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.sever_bold),
                    contentDescription = "Sever Logo",
                    colorFilter = ColorFilter.tint(SeverAccent),
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text("SEVER", color = Color.White, fontSize = 16.sp)
            }
        },
        actions = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(SeverAccent, CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("ACTIVE MONITOR", fontSize = 12.sp, color = SeverAccent)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = SeverBackground)
    )
}

@Composable
fun YearProgress(daysRemaining: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("YEAR PROGRESS", fontSize = 16.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "D-",
                fontSize = 60.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = JetbrainsMono,
                color = SeverAccent
            )
            Text(
                text = daysRemaining.toString(),
                fontSize = 60.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = JetbrainsMono,
                color = Color.White
            )
        }
    }
}

@Composable
fun DailyAllocationRing(totalAllocation: String, onAddAppClick: () -> Unit) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(250.dp)) {
        CircularProgressIndicator(
            progress = 0.25f,
            modifier = Modifier.fillMaxSize(),
            color = SeverAccent,
            strokeWidth = 4.dp,
            trackColor = SeverSurface
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = totalAllocation,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = JetbrainsMono,
                color = Color.White
            )
            Text("ALLOCATION", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onAddAppClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = SeverSurface)
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add App",
                    tint = Color.White
                )
                Text("ADD APP", modifier = Modifier.padding(start = 4.dp), color = Color.White)
            }
        }
    }
}

@Composable
fun ActiveLimitsSection(onOverrideClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("ACTIVE LIMITS", fontWeight = FontWeight.Bold, color = Color.White)
        OutlinedButton(
            onClick = onOverrideClick,
            border = BorderStroke(1.dp, SeverWarning),
            shape = RoundedCornerShape(4.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = SeverWarning)
        ) {
            Icon(
                Icons.Filled.Warning,
                contentDescription = "Warning",
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("OVERRIDE", fontSize = 12.sp)
        }
    }
}

@Composable
fun AppStatusItem(app: MonitoredApp) {
    val timerColor = if (app.state == AppState.SEVERED) SeverWarning else Color.White
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SeverSurface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = app.icon,
                contentDescription = "App Icon",
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(app.name,
                    fontWeight = FontWeight.Bold,
                    color = if (app.state == AppState.ACTIVE) Color.White else SeverWarning,)
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = app.progress,
                    color = if (app.state == AppState.ACTIVE) SeverAccent else SeverWarning,
                    trackColor = Color.DarkGray,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = app.remainingTime.substringBefore(" "),
                    fontFamily = JetbrainsMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = timerColor
                )
                Text(
                    text = if (app.state == AppState.SEVERED) "SEVERED" else "LEFT",
                    fontSize = 10.sp,
                    color = timerColor
                )
            }
        }
    }
}


@Composable
fun SeverBottomNavBar(onNavigateToSettings: () -> Unit, onNavigateToWidgets: () -> Unit) {
    BottomAppBar(
        containerColor = SeverSurface.copy(alpha = 0.8f),
        contentPadding = PaddingValues(horizontal = 8.dp),
        modifier = Modifier.clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateToWidgets) {
                Icon(
                    Icons.Filled.Widgets,
                    contentDescription = "Widgets",
                    tint = Color.Gray
                )
            }
            IconButton(onClick = { /*TODO*/ }) {
                Icon(
                    Icons.AutoMirrored.Filled.ListAlt,
                    contentDescription = "Directives",
                    tint = Color.Gray
                )
            }
            Button(
                onClick = { /*TODO*/ },
                modifier = Modifier
                    .width(130.dp)
                    .height(50.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SeverAccent,
                    contentColor = Color.Black
                )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.sever_bold),
                    contentDescription = "Sever Action",
                    colorFilter = ColorFilter.tint(Color.Black),
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("SEVER", fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = { /*TODO*/ }) {
                Icon(
                    Icons.Filled.LinkOff,
                    contentDescription = "Blocklist",
                    tint = Color.Gray
                )
            }
            IconButton(onClick = onNavigateToSettings) {
                Icon(
                    Icons.Filled.Settings,
                    contentDescription = "Settings",
                    tint = Color.Gray
                )
            }
        }
    }
}

@Composable
fun EmergencyOverrideDialog(
    severedApps: List<MonitoredApp>,
    onDismiss: () -> Unit,
    onConfirm: (Set<MonitoredApp>) -> Unit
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
                Spacer(modifier = Modifier.height(24.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    severedApps.forEach { app ->
                        val isSelected = selectedApps.contains(app)
                        AppOverrideItem(
                            app = app,
                            isSelected = isSelected,
                            onToggle = {
                                selectedApps = if (isSelected) {
                                    selectedApps - app
                                } else {
                                    selectedApps + app
                                }
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { onConfirm(selectedApps) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SeverWarning)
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

@Preview(showBackground = true, name = "Empty State")
@Composable
fun PreviewMonitorScreenEmpty() {
    SeverTheme {
        MonitorScreenContent(
            state = MonitorScreenState(
                daysRemaining = 365,
                totalAllocation = "15:00",
                monitoredApps = emptyList()
            ),
            showAppDrawer = false,
            onShowAppDrawerChange = {},
            onConfirmAppSelection = {},
            showEmergencyOverrideDialog = false,
            onShowEmergencyOverrideDialogChange = {},
            onConfirmOverride = {},
            onNavigateToSettings = {},
            onNavigateToWidgets = {}
        )
    }
}

@Preview(showBackground = true, name = "With Monitored Apps")
@Composable
fun PreviewMonitorScreenWithApps() {
    SeverTheme {
        MonitorScreenContent(
            state = MonitorScreenState(
                daysRemaining = 321,
                totalAllocation = "15:00",
                monitoredApps = listOf(
                    MonitoredApp(
                        "VISUAL STREAM",
                        "com.instagram.android",
                        null,
                        "08:23 LEFT",
                        0.6f,
                        AppState.ACTIVE
                    ),
                    MonitoredApp(
                        "MICRO-FEED",
                        "com.twitter.android",
                        null,
                        "00:00 SEVERED",
                        1f,
                        AppState.SEVERED
                    )
                )
            ),
            showAppDrawer = false,
            onShowAppDrawerChange = {},
            onConfirmAppSelection = {},
            showEmergencyOverrideDialog = false,
            onShowEmergencyOverrideDialogChange = {},
            onConfirmOverride = {},
            onNavigateToSettings = {},
            onNavigateToWidgets = {}
        )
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

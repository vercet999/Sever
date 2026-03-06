package com.thevercet.sever.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.thevercet.sever.R
import com.thevercet.sever.domain.model.AppInfo
import com.thevercet.sever.ui.components.EmergencyOverrideDialog
import com.thevercet.sever.ui.theme.JetbrainsMono
import com.thevercet.sever.ui.theme.SeverAccent
import com.thevercet.sever.ui.theme.SeverBackground
import com.thevercet.sever.ui.theme.SeverSurface
import com.thevercet.sever.ui.theme.SeverTheme
import com.thevercet.sever.ui.theme.SeverWarning
import com.thevercet.sever.ui.viewmodel.AppState
import com.thevercet.sever.ui.viewmodel.MonitorScreenState
import com.thevercet.sever.ui.viewmodel.MonitorViewModel
import com.thevercet.sever.ui.viewmodel.MonitoredApp
import java.util.Locale

@Composable
fun MonitorScreen(
    viewModel: MonitorViewModel = hiltViewModel(),
    onNavigateToSettings: () -> Unit,
    onNavigateToWidgets: () -> Unit,
    onNavigateToBlocklist: () -> Unit,
    onNavigateToDirectives: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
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
        onConfirmOverride = { appsToOverride ->
            appsToOverride.forEach { viewModel.grantExtraTime(it.packageName) }
            showEmergencyOverrideDialog = false
        }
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
    onConfirmOverride: (Set<MonitoredApp>) -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .blur(if (showAppDrawer || showEmergencyOverrideDialog) 8.dp else 0.dp),
            topBar = { SeverTopAppBar() },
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
                        totalUsage = state.totalUsage,
                        totalLimit = state.totalLimit,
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

                // Add padding at the bottom so content isn't covered by the floating island
                item { Spacer(modifier = Modifier.height(140.dp)) }
            }
        }

        AnimatedVisibility(
            visible = showAppDrawer,
            enter = fadeIn(animationSpec = tween(300)),
            exit = fadeOut(animationSpec = tween(300))
        ) {
            AppDrawer(
                onDismiss = { onShowAppDrawerChange(false) },
                onConfirm = onConfirmAppSelection,
                monitoredApps = state.monitoredApps.map { it.packageName }
            )
        }

        AnimatedVisibility(
            visible = showEmergencyOverrideDialog,
            enter = fadeIn(animationSpec = tween(300)),
            exit = fadeOut(animationSpec = tween(300))
        ) {
            val severedApps = state.monitoredApps.filter { it.state == AppState.SEVERED && !it.overrideUsed }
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
                text = daysRemaining.toString(),
                fontSize = 50.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = JetbrainsMono,
                color = Color.White
            )
        }
        Text(
            text = "DAYS REMAINING",
            fontSize = 14.sp,
            color = Color.DarkGray
        )
    }
}

@Composable
fun DailyAllocationRing(totalUsage: Long, totalLimit: Long, onAddAppClick: () -> Unit) {
    val progress = if (totalLimit > 0) (totalUsage.toFloat() / totalLimit.toFloat()).coerceIn(0f, 1f) else 0f
    val remainingTime = if (totalLimit > totalUsage) totalLimit - totalUsage else 0L

    fun formatTime(millis: Long): String {
        val totalSeconds = millis / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
    }

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(250.dp)) {
        CircularProgressIndicator(
            progress = progress,
            modifier = Modifier.fillMaxSize(),
            color = SeverAccent,
            strokeWidth = 4.dp,
            trackColor = SeverSurface
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = formatTime(remainingTime),
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = JetbrainsMono,
                color = Color.White
            )
            Text("REMAINING", fontSize = 12.sp, color = Color.Gray)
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
fun SeverBottomNavBar(
    onNavigateToSettings: () -> Unit,
    onNavigateToWidgets: () -> Unit,
    onNavigateToBlocklist: () -> Unit,
    onNavigateToDirectives: () -> Unit,
    onNavigateToMonitor: () -> Unit,
    currentRoute: String? = "monitor"
) {
    // Helper to check if a tab is selected based on route hierarchy
    fun isSelected(route: String): Boolean {
        val baseRoute = currentRoute?.substringBefore("/") ?: "monitor"
        return when (route) {
            "settings" -> baseRoute == "settings" || baseRoute == "monitored_apps"
            else -> baseRoute == route
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(horizontal = 10.dp),
        shape = CircleShape,
        color = SeverSurface.copy(alpha = 0.9f),
        tonalElevation = 8.dp,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavIconButton(
                icon = Icons.Filled.Widgets,
                label = "WIDGETS",
                isSelected = isSelected("widgets"),
                onClick = onNavigateToWidgets
            )
            NavIconButton(
                icon = Icons.AutoMirrored.Filled.ListAlt,
                label = "DIRECTIVES",
                isSelected = isSelected("directives"),
                onClick = onNavigateToDirectives
            )

            // Center Sever Button (Monitor)
            NavIconButton(
                icon = null,
                label = "SEVER",
                isSelected = isSelected("monitor"),
                onClick = onNavigateToMonitor,
                isCenter = true
            )

            NavIconButton(
                icon = Icons.Filled.LinkOff,
                label = "BLOCKLIST",
                isSelected = isSelected("blocklist"),
                onClick = onNavigateToBlocklist
            )
            NavIconButton(
                icon = Icons.Filled.Settings,
                label = "SETTINGS",
                isSelected = isSelected("settings"),
                onClick = onNavigateToSettings
            )
        }
    }
}

@Composable
fun NavIconButton(
    icon: ImageVector?,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    isCenter: Boolean = false
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) SeverAccent else Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "bg_color"
    )

    Box(
        modifier = Modifier
            .height(45.dp)
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable { onClick() }
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
            .padding(horizontal = if (isSelected) 16.dp else 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isCenter) {
                Image(
                    painter = painterResource(id = R.drawable.sever_bold),
                    contentDescription = label,
                    colorFilter = ColorFilter.tint(if (isSelected) Color.Black else Color.Gray),
                    modifier = Modifier.size(24.dp)
                )
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (isSelected) Color.Black else Color.Gray,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            AnimatedVisibility(
                visible = isSelected,
                enter = expandHorizontally(expandFrom = Alignment.Start) + fadeIn(),
                exit = shrinkHorizontally(shrinkTowards = Alignment.Start) + fadeOut()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = label,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
            }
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
            onConfirmOverride = {}
        )
    }
}

// Example of how to preview it solo
@Preview
@Composable
fun PreviewNavIslandSolo() {
    SeverTheme {
        SeverBottomNavBar(
            onNavigateToSettings = {},
            onNavigateToWidgets = {},
            onNavigateToBlocklist = {},
            onNavigateToDirectives = {},
            onNavigateToMonitor = {},
            currentRoute = "monitor"
        )
    }
}

package com.thevercet.sever.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.thevercet.sever.R
import com.thevercet.sever.domain.model.AppInfo
import com.thevercet.sever.ui.components.EmergencyOverrideDialog
import com.thevercet.sever.ui.components.SeverSectionLabel
import com.thevercet.sever.ui.components.SeverStatusPill
import com.thevercet.sever.ui.theme.SeverAccent
import com.thevercet.sever.ui.theme.SeverAccentMuted
import com.thevercet.sever.ui.theme.SeverBackground
import com.thevercet.sever.ui.theme.SeverBorder
import com.thevercet.sever.ui.theme.SeverSurface
import com.thevercet.sever.ui.theme.SeverSurfaceElevated
import com.thevercet.sever.ui.theme.SeverTextPrimary
import com.thevercet.sever.ui.theme.SeverTextSecondary
import com.thevercet.sever.ui.theme.SeverTextTertiary
import com.thevercet.sever.ui.theme.SeverTheme
import com.thevercet.sever.ui.theme.SeverWarning
import com.thevercet.sever.ui.theme.SeverWarningMuted
import com.thevercet.sever.ui.viewmodel.AppState
import com.thevercet.sever.ui.viewmodel.MonitorScreenState
import com.thevercet.sever.ui.viewmodel.MonitorViewModel
import com.thevercet.sever.ui.viewmodel.MonitoredApp
import java.util.Calendar
import java.util.Locale

@Composable
fun MonitorScreen(
    viewModel: MonitorViewModel = hiltViewModel(),
    @Suppress("UNUSED_PARAMETER") onNavigateToSettings: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onNavigateToWidgets: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onNavigateToBlocklist: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onNavigateToDirectives: () -> Unit,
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
    Box(
        Modifier
            .fillMaxSize()
            .background(SeverBackground)
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .blur(if (showAppDrawer || showEmergencyOverrideDialog) 10.dp else 0.dp),
            topBar = { SeverTopAppBar() },
            containerColor = SeverBackground
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item { YearProgress(daysRemaining = state.daysRemaining) }

                item {
                    DailyAllocationRing(
                        totalUsage = state.totalUsage,
                        totalLimit = state.totalLimit,
                        onAddAppClick = { onShowAppDrawerChange(true) }
                    )
                }

                if (state.monitoredApps.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = SeverSurface,
                            border = BorderStroke(1.dp, SeverBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp, horizontal = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "No apps monitored yet",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SeverTextPrimary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Add distracting apps to start enforcing daily screen-time limits.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SeverTextSecondary
                                )
                            }
                        }
                    }
                } else {
                    item {
                        ActiveLimitsSection(
                            appCount = state.monitoredApps.size,
                            onOverrideClick = { onShowEmergencyOverrideDialogChange(true) }
                        )
                    }
                    items(state.monitoredApps, key = { it.packageName }) { app ->
                        AppStatusItem(app = app)
                    }
                }

                item { Spacer(modifier = Modifier.height(104.dp)) }
            }
        }

        AnimatedVisibility(
            visible = showAppDrawer,
            enter = fadeIn(animationSpec = tween(220)),
            exit = fadeOut(animationSpec = tween(180))
        ) {
            AppDrawer(
                onDismiss = { onShowAppDrawerChange(false) },
                onConfirm = onConfirmAppSelection,
                monitoredApps = state.monitoredApps.map { it.packageName }
            )
        }

        AnimatedVisibility(
            visible = showEmergencyOverrideDialog,
            enter = fadeIn(animationSpec = tween(220)),
            exit = fadeOut(animationSpec = tween(180))
        ) {
            val severedApps = state.monitoredApps.filter { it.state == AppState.SEVERED && !it.overrideUsed }
            EmergencyOverrideDialog(
                severedApps = severedApps,
                overrideBlocked = state.overrideBlockedUntil > System.currentTimeMillis() ||
                    state.lockdownUntil > System.currentTimeMillis(),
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
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sever",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    ),
                    color = SeverTextPrimary
                )
            }
        },
        actions = {
            SeverStatusPill(
                label = "Active",
                dotColor = SeverAccent,
                containerColor = SeverAccentMuted,
                modifier = Modifier.padding(end = 16.dp)
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = SeverBackground)
    )
}

@Composable
fun YearProgress(daysRemaining: Int) {
    val totalDays = remember {
        val year = Calendar.getInstance().get(Calendar.YEAR)
        if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 366 else 365
    }
    val elapsedFraction = ((totalDays - daysRemaining).toFloat() / totalDays.toFloat()).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = elapsedFraction,
        animationSpec = tween(600),
        label = "year_progress"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SeverSurface,
        border = BorderStroke(1.dp, SeverBorder)
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    SeverSectionLabel(text = "Year remaining")
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${(elapsedFraction * 100).toInt()}% of year elapsed",
                        style = MaterialTheme.typography.bodySmall,
                        color = SeverTextTertiary
                    )
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = daysRemaining.toString(),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = SeverTextPrimary
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "days",
                        style = MaterialTheme.typography.bodySmall,
                        color = SeverTextSecondary,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { animatedFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape),
                color = SeverAccent,
                trackColor = SeverSurfaceElevated
            )
        }
    }
}

@Composable
fun DailyAllocationRing(totalUsage: Long, totalLimit: Long, onAddAppClick: () -> Unit) {
    val rawProgress = if (totalLimit > 0) (totalUsage.toFloat() / totalLimit.toFloat()).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = spring(stiffness = Spring.StiffnessVeryLow),
        label = "ring_progress"
    )
    val remainingTime = if (totalLimit > totalUsage) totalLimit - totalUsage else 0L
    val ringColor = if (rawProgress >= 0.9f) SeverWarning else SeverAccent
    val trackColor = SeverSurfaceElevated

    fun formatTime(millis: Long): String {
        val totalSeconds = millis / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(236.dp)
            .padding(vertical = 4.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 10.dp.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)

            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (animatedProgress > 0f) {
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = formatTime(remainingTime),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFeatureSettings = "tnum",
                    fontSize = 44.sp
                ),
                color = SeverTextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (totalLimit > 0) "Remaining today" else "No active limits",
                style = MaterialTheme.typography.bodySmall,
                color = SeverTextSecondary
            )
            Spacer(modifier = Modifier.height(16.dp))
            FilledTonalButton(
                onClick = onAddAppClick,
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = SeverSurfaceElevated,
                    contentColor = SeverTextPrimary
                ),
                border = BorderStroke(1.dp, SeverBorder)
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add app",
                    modifier = Modifier.size(16.dp),
                    tint = SeverAccent
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Add app",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp)
                )
            }
        }
    }
}

@Composable
fun ActiveLimitsSection(
    appCount: Int = 0,
    onOverrideClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SeverSectionLabel(text = "Active limits")
            if (appCount > 0) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = SeverSurfaceElevated,
                    border = BorderStroke(1.dp, SeverBorder)
                ) {
                    Text(
                        text = appCount.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = SeverTextSecondary,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }
        Surface(
            onClick = onOverrideClick,
            shape = CircleShape,
            color = SeverWarningMuted,
            border = BorderStroke(1.dp, SeverWarning.copy(alpha = 0.25f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = "Emergency override",
                    tint = SeverWarning,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Override",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = SeverWarning
                )
            }
        }
    }
}

@Composable
fun AppStatusItem(app: MonitoredApp) {
    val isSevered = app.state == AppState.SEVERED
    val statusColor = if (isSevered) SeverWarning else SeverAccent
    val timerColor = if (isSevered) SeverWarning else SeverTextPrimary

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SeverSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isSevered) SeverWarning.copy(alpha = 0.28f) else SeverBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SeverSurfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = app.icon,
                    contentDescription = "App Icon",
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = SeverTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(7.dp))
                LinearProgressIndicator(
                    progress = { app.progress.coerceIn(0f, 1f) },
                    color = statusColor,
                    trackColor = SeverSurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = app.remainingTime.substringBefore(" "),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFeatureSettings = "tnum",
                        fontWeight = FontWeight.Bold
                    ),
                    color = timerColor
                )
                Text(
                    text = if (isSevered) "Severed" else "left",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSevered) SeverWarning else SeverTextTertiary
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
    fun isSelected(route: String): Boolean {
        val baseRoute = currentRoute?.substringBefore("/") ?: "monitor"
        return when (route) {
            "directives" -> baseRoute == "directives" || baseRoute == "briefing_room" || baseRoute == "daily_report" || baseRoute == "new_order"
            "widgets" -> baseRoute == "widgets" || baseRoute == "widget_detail"
            "settings" -> baseRoute == "settings" || baseRoute == "monitored_apps" || baseRoute == "severances" || baseRoute == "reality_archive"
            else -> baseRoute == route
        }
    }

    val shadowAlpha = if (com.thevercet.sever.ui.theme.LocalSeverIsDark.current) 0.7f else 0.14f
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(
                elevation = if (com.thevercet.sever.ui.theme.LocalSeverIsDark.current) 24.dp else 12.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = shadowAlpha),
                spotColor = Color.Black.copy(alpha = shadowAlpha)
            )
            .clip(CircleShape)
            .background(SeverSurface.copy(alpha = 0.96f))
            .border(1.dp, SeverBorder, CircleShape)
            .height(60.dp)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavIconButton(
            icon = Icons.AutoMirrored.Filled.ListAlt,
            label = "Orders",
            isSelected = isSelected("directives"),
            onClick = onNavigateToDirectives
        )
        NavIconButton(
            icon = Icons.Filled.Widgets,
            label = "Widgets",
            isSelected = isSelected("widgets"),
            onClick = onNavigateToWidgets
        )
        NavIconButton(
            icon = null,
            label = "Monitor",
            isSelected = isSelected("monitor"),
            onClick = onNavigateToMonitor,
            isCenter = true
        )
        NavIconButton(
            icon = Icons.Filled.LinkOff,
            label = "Blocklist",
            isSelected = isSelected("blocklist"),
            onClick = onNavigateToBlocklist
        )
        NavIconButton(
            icon = Icons.Filled.Settings,
            label = "Settings",
            isSelected = isSelected("settings"),
            onClick = onNavigateToSettings
        )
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
        targetValue = if (isSelected) SeverAccentMuted else Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "nav_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) SeverAccent else SeverTextSecondary,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "nav_tint"
    )

    Box(
        modifier = Modifier
            .height(44.dp)
            .clip(CircleShape)
            .background(backgroundColor)
            .then(
                if (isSelected) {
                    Modifier.border(1.dp, SeverAccent.copy(alpha = 0.25f), CircleShape)
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .padding(horizontal = if (isSelected) 14.dp else 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isCenter) {
                Image(
                    painter = painterResource(id = R.drawable.sever_bold),
                    contentDescription = label,
                    colorFilter = ColorFilter.tint(contentColor),
                    modifier = Modifier.size(21.dp)
                )
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = contentColor,
                    modifier = Modifier.size(21.dp)
                )
            }

            AnimatedVisibility(
                visible = isSelected,
                enter = expandHorizontally(expandFrom = Alignment.Start) + fadeIn(),
                exit = shrinkHorizontally(shrinkTowards = Alignment.Start) + fadeOut()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = contentColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Monitor (Populated)")
@Composable
fun PreviewMonitorScreenPopulated() {
    SeverTheme {
        MonitorScreenContent(
            state = MonitorScreenState(
                daysRemaining = 214,
                totalUsage = 9 * 60_000L,
                totalLimit = 15 * 60_000L,
                monitoredApps = listOf(
                    MonitoredApp("Instagram", "com.instagram.android", null, "06:00 left", 0.6f, AppState.ACTIVE),
                    MonitoredApp("YouTube", "com.google.android.youtube", null, "00:00 SEVERED", 1f, AppState.SEVERED)
                )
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

@Preview(showBackground = true, name = "Monitor (Empty)")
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

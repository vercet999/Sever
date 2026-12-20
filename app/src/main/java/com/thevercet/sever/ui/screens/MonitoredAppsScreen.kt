package com.thevercet.sever.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.thevercet.sever.ui.components.DailyLimitDialog
import com.thevercet.sever.ui.theme.SeverAccent
import com.thevercet.sever.ui.theme.SeverBackground
import com.thevercet.sever.ui.theme.SeverBorder
import com.thevercet.sever.ui.theme.SeverSurface
import com.thevercet.sever.ui.theme.SeverSurfaceElevated
import com.thevercet.sever.ui.theme.SeverTextPrimary
import com.thevercet.sever.ui.theme.SeverTextSecondary
import com.thevercet.sever.ui.theme.SeverTextTertiary
import com.thevercet.sever.ui.theme.SeverTheme
import com.thevercet.sever.ui.viewmodel.AppState
import com.thevercet.sever.ui.viewmodel.MonitorViewModel
import com.thevercet.sever.ui.viewmodel.MonitoredApp

@Composable
fun MonitoredAppsScreen(
    onNavigateBack: () -> Unit,
    viewModel: MonitorViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var editingApp by remember { mutableStateOf<MonitoredApp?>(null) }

    editingApp?.let { app ->
        val currentMinutes = (app.dailyLimitMillis / 60_000L).toInt().coerceAtLeast(1)
        DailyLimitDialog(
            title = "Daily limit",
            currentLimitMinutes = currentMinutes,
            description = "Daily usage limit for ${app.name}.",
            onDismiss = { editingApp = null },
            onConfirm = { minutes ->
                viewModel.updateAppLimit(app.packageName, minutes)
                editingApp = null
            }
        )
    }

    MonitoredAppsScreenContent(
        monitoredApps = state.monitoredApps,
        onRemoveApp = { viewModel.removeMonitoredApp(it) },
        onEditLimit = { editingApp = it },
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonitoredAppsScreenContent(
    monitoredApps: List<MonitoredApp>,
    onRemoveApp: (String) -> Unit,
    onEditLimit: (MonitoredApp) -> Unit,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Monitored apps",
                        style = MaterialTheme.typography.titleLarge,
                        color = SeverTextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = SeverTextPrimary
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (monitoredApps.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillParentMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No apps are being monitored",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SeverTextTertiary
                        )
                    }
                }
            } else {
                items(monitoredApps, key = { it.packageName }) { app ->
                    MonitoredAppItem(
                        app = app,
                        onRemove = { onRemoveApp(app.packageName) },
                        onEditLimit = { onEditLimit(app) }
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(96.dp)) }
        }
    }
}

@Composable
fun MonitoredAppItem(
    app: MonitoredApp,
    onRemove: () -> Unit,
    onEditLimit: () -> Unit = {}
) {
    Surface(
        onClick = onEditLimit,
        shape = RoundedCornerShape(16.dp),
        color = SeverSurface,
        border = BorderStroke(1.dp, SeverBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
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
                    contentDescription = null,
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
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = SeverTextTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Limit ${formatLimitMinutes((app.dailyLimitMillis / 60_000L).toInt())}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFeatureSettings = "tnum",
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = SeverAccent
                )
            }
            IconButton(onClick = onEditLimit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit limit", tint = SeverTextSecondary)
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Close, contentDescription = "Remove", tint = SeverTextTertiary)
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

@Preview(showBackground = true, name = "Monitored Apps (Populated)")
@Composable
fun MonitoredAppsScreenPopulatedPreview() {
    SeverTheme {
        MonitoredAppsScreenContent(
            monitoredApps = listOf(
                MonitoredApp("Chrome", "com.android.chrome", null, "", 0f, AppState.ACTIVE),
                MonitoredApp("YouTube", "com.google.android.youtube", null, "", 0f, AppState.ACTIVE)
            ),
            onRemoveApp = {},
            onEditLimit = {},
            onNavigateBack = {}
        )
    }
}

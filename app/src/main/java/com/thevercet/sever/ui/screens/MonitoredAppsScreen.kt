package com.thevercet.sever.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.thevercet.sever.ui.theme.*
import com.thevercet.sever.ui.viewmodel.MonitorViewModel
import com.thevercet.sever.ui.viewmodel.MonitoredApp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonitoredAppsScreen(
    onNavigateBack: () -> Unit,
    viewModel: MonitorViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    MonitoredAppsScreenContent(
        monitoredApps = state.monitoredApps,
        onRemoveApp = { viewModel.removeMonitoredApp(it) },
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonitoredAppsScreenContent(
    monitoredApps: List<MonitoredApp>,
    onRemoveApp: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("MONITORED APPS", fontFamily = JetbrainsMono) },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = SeverBackground,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White
                    )
                )
                HorizontalDivider(color = SeverSurface, thickness = 1.dp)
            }
        },
        containerColor = SeverBackground
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (monitoredApps.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No apps are being monitored", color = Color.Gray, fontFamily = JetbrainsMono)
                    }
                }
            } else {
                items(monitoredApps) { app ->
                    MonitoredAppItem(
                        app = app,
                        onRemove = { onRemoveApp(app.packageName) }
                    )
                }
            }
        }
    }
}

@Composable
fun MonitoredAppItem(
    app: MonitoredApp,
    onRemove: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SeverSurface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = app.icon,
                contentDescription = null,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.name,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = JetbrainsMono
                )
                Text(
                    text = app.packageName,
                    color = Color.Gray,
                    fontSize = 12.sp,
                    fontFamily = JetbrainsMono
                )
            }
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove",
                    tint = Color.Gray.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Monitored Apps (Populated)")
@Composable
fun MonitoredAppsScreenPopulatedPreview() {
    SeverTheme {
        MonitoredAppsScreenContent(
            monitoredApps = listOf(
                MonitoredApp("Chrome", "com.android.chrome", null, "", 0f, com.thevercet.sever.ui.viewmodel.AppState.ACTIVE),
                MonitoredApp("YouTube", "com.google.android.youtube", null, "", 0f, com.thevercet.sever.ui.viewmodel.AppState.ACTIVE)
            ),
            onRemoveApp = {},
            onNavigateBack = {}
        )
    }
}

@Preview(showBackground = true, name = "Monitored Apps (Empty)")
@Composable
fun MonitoredAppsScreenEmptyPreview() {
    SeverTheme {
        MonitoredAppsScreenContent(
            monitoredApps = emptyList(),
            onRemoveApp = {},
            onNavigateBack = {}
        )
    }
}
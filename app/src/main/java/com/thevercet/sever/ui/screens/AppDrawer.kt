package com.thevercet.sever.ui.screens

import android.graphics.drawable.Drawable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.thevercet.sever.domain.model.AppInfo
import com.thevercet.sever.ui.theme.SeverAccent
import com.thevercet.sever.ui.theme.SeverBackground
import com.thevercet.sever.ui.theme.SeverSurface
import com.thevercet.sever.ui.viewmodel.AppDrawerViewModel

// This is the stateful version of the AppDrawer that is connected to the ViewModel.
// It's responsible for collecting the state from the ViewModel and passing it down to the stateless AppDrawerContent.
@Composable
fun AppDrawer(
    onDismiss: () -> Unit,
    onConfirm: (Set<AppInfo>) -> Unit,
    viewModel: AppDrawerViewModel = viewModel()
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val apps by viewModel.filteredApps.collectAsState()
    val selectedApps by viewModel.selectedApps.collectAsState()

    // We delegate the UI rendering to the stateless AppDrawerContent,
    // which makes it easy to preview and test.
    AppDrawerContent(
        onDismiss = onDismiss,
        onConfirm = { onConfirm(selectedApps) },
        searchQuery = searchQuery,
        apps = apps,
        selectedApps = selectedApps,
        onSearchQueryChanged = { viewModel.onSearchQueryChanged(it) },
        onAppToggled = { viewModel.onAppToggled(it) }
    )
}

// This is the stateless version of the AppDrawer. It's not aware of the ViewModel
// and receives all its data as parameters. This makes it easy to preview and reuse.
@Composable
fun AppDrawerContent(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    searchQuery: String,
    apps: List<AppInfo>,
    selectedApps: Set<AppInfo>,
    onSearchQueryChanged: (String) -> Unit,
    onAppToggled: (AppInfo) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .fillMaxHeight(0.8f),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = SeverBackground),
            border = BorderStroke(1.dp, SeverAccent)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxSize()
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("APP SELECTION PROTOCOL", fontWeight = FontWeight.Bold, color = Color.White)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChanged,
                    placeholder = { Text("SEARCH SYSTEM DIRECTORY...", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    trailingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = SeverSurface,
                        unfocusedContainerColor = SeverSurface,
                        focusedIndicatorColor = SeverAccent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )
                Spacer(modifier = Modifier.height(24.dp))

                // App List
                Text("AVAILABLE FOR PROTOCOL", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(apps) { app ->
                        AppDrawerListItem(
                            app = app,
                            isSelected = selectedApps.contains(app),
                            onAppToggled = { onAppToggled(app) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))

                // Confirm Button
                Button(
                    onClick = onConfirm,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SeverAccent,
                        contentColor = Color.Black
                    ),
                    enabled = selectedApps.isNotEmpty()
                ) {
                    Text("CONFIRM SEVERANCE", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}


@Composable
fun AppDrawerListItem(
    app: AppInfo,
    isSelected: Boolean,
    onAppToggled: () -> Unit
) {
    Card(
        onClick = onAppToggled,
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) SeverAccent.copy(alpha = 0.2f) else SeverSurface
        ),
        border = if (isSelected) BorderStroke(1.dp, SeverAccent) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(app.icon)
                    .crossfade(true)
                    .build(),
                contentDescription = "App Icon",
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(app.name, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                Text(app.category, color = Color.Gray, fontSize = 10.sp)
            }
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onAppToggled() },
                colors = CheckboxDefaults.colors(
                    checkedColor = SeverAccent,
                    uncheckedColor = Color.Gray
                )
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121212)
@Composable
fun AppDrawerPreview() {
    // In a preview, we can't get a real ViewModel.
    // Instead, we call the stateless AppDrawerContent and provide it with fake data.
    // This allows us to preview the UI without needing a real ViewModel instance.
    val apps = listOf(
        AppInfo(name = "App 1", icon = null, packageName = "com.example.app1", category = "Games"),
        AppInfo(name = "App 2", icon = null, packageName = "com.example.app2", category = "Productivity"),
        AppInfo(name = "App 3", icon = null, packageName = "com.example.app3", category = "Social")
    )
    val selectedApps = remember { mutableStateOf(setOf(apps[1])) }

    AppDrawerContent(
        onDismiss = {},
        onConfirm = {},
        searchQuery = "Search...",
        apps = apps,
        selectedApps = selectedApps.value,
        onSearchQueryChanged = {},
        onAppToggled = { app ->
            selectedApps.value = if (selectedApps.value.contains(app)) {
                selectedApps.value - app
            } else {
                selectedApps.value + app
            }
        }
    )
}
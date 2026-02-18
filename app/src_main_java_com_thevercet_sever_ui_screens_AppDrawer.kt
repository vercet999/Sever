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

@Composable
fun AppDrawer(
    onDismiss: () -> Unit,
    onConfirm: (Set<AppInfo>) -> Unit,
    viewModel: AppDrawerViewModel = viewModel()
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val apps by viewModel.filteredApps.collectAsState()
    val selectedApps by viewModel.selectedApps.collectAsState()

    AppDrawerContent(
        onDismiss = onDismiss,
        searchQuery = searchQuery,
        apps = apps,
        selectedApps = selectedApps,
        onAppToggled = { viewModel.onAppToggled(it) },
        onSearchQueryChanged = { viewModel.onSearchQueryChanged(it) },
        onConfirm = {
            onConfirm(selectedApps)
            onDismiss()
        }
    )
}

@Composable
fun AppDrawerContent(
    onDismiss: () -> Unit,
    searchQuery: String,
    apps: List<AppInfo>,
    selectedApps: Set<AppInfo>,
    onAppToggled: (AppInfo) -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onConfirm: () -> Unit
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
                            onAppToggled = onAppToggled
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onConfirm,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SeverAccent,
                        contentColor = Color.Black
                    )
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
    onAppToggled: (AppInfo) -> Unit
) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = SeverSurface),
        onClick = { onAppToggled(app) }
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
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(
                        if (isSelected) SeverAccent else Color.Transparent,
                        shape = RoundedCornerShape(4.dp)
                    )
                    .border(
                        1.dp,
                        if (isSelected) Color.Transparent else SeverAccent,
                        shape = RoundedCornerShape(4.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(Icons.Default.Check, contentDescription = "Selected", tint = Color.Black, modifier = Modifier.size(16.dp))
                } else {
                    Icon(Icons.Default.Add, contentDescription = "Add App", tint = SeverAccent, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121212)
@Composable
fun AppDrawerPreview() {
    AppDrawerContent(
        onDismiss = {},
        searchQuery = "Search...",
        apps = listOf(
            AppInfo(name = "App 1", icon = null, packageName = "com.example.app1", category = "Games"),
            AppInfo(name = "App 2", icon = null, packageName = "com.example.app2", category = "Productivity"),
            AppInfo(name = "App 3", icon = null, packageName = "com.example.app3", category = "Social")
        ),
        selectedApps = setOf(AppInfo(name = "App 1", icon = null, packageName = "com.example.app1", category = "Games")),
        onAppToggled = {},
        onSearchQueryChanged = {},
        onConfirm = {}
    )
}
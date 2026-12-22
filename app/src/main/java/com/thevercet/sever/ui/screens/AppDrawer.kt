package com.thevercet.sever.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.thevercet.sever.domain.model.AppInfo
import com.thevercet.sever.ui.components.SeverSectionLabel
import com.thevercet.sever.ui.components.shimmerBackground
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
import com.thevercet.sever.ui.viewmodel.AppDrawerViewModel

@Composable
fun AppDrawer(
    onDismiss: () -> Unit,
    onConfirm: (Set<AppInfo>) -> Unit,
    monitoredApps: List<String>,
    viewModel: AppDrawerViewModel = hiltViewModel()
) {
    LaunchedEffect(monitoredApps) {
        viewModel.setMonitoredApps(monitoredApps)
    }

    val searchQuery by viewModel.searchQuery.collectAsState()
    val apps by viewModel.filteredApps.collectAsState()
    val selectedApps by viewModel.selectedApps.collectAsState()
    val isLoading = apps.isEmpty() && searchQuery.isEmpty()

    AppDrawerContent(
        onDismiss = onDismiss,
        onConfirm = { onConfirm(selectedApps) },
        searchQuery = searchQuery,
        apps = apps,
        selectedApps = selectedApps,
        onSearchQueryChanged = { viewModel.onSearchQueryChanged(it) },
        onAppToggled = { viewModel.onAppToggled(it) },
        isLoading = isLoading
    )
}

@Composable
fun AppDrawerContent(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    searchQuery: String,
    apps: List<AppInfo>,
    selectedApps: Set<AppInfo>,
    onSearchQueryChanged: (String) -> Unit,
    onAppToggled: (AppInfo) -> Unit,
    isLoading: Boolean
) {
    val scrimAlpha = if (com.thevercet.sever.ui.theme.LocalSeverIsDark.current) 0.65f else 0.4f
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = scrimAlpha)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.82f),
            shape = RoundedCornerShape(22.dp),
            color = SeverBackground,
            border = BorderStroke(1.dp, SeverBorder)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxSize()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Add apps",
                        style = MaterialTheme.typography.titleLarge,
                        color = SeverTextPrimary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = SeverTextSecondary)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChanged,
                    placeholder = {
                        Text(
                            text = "Search installed apps",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SeverTextTertiary
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    trailingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = SeverTextTertiary) },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = SeverTextPrimary),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SeverSurface,
                        unfocusedContainerColor = SeverSurface,
                        focusedBorderColor = SeverAccent.copy(alpha = 0.6f),
                        unfocusedBorderColor = SeverBorder,
                        cursorColor = SeverAccent
                    )
                )
                Spacer(modifier = Modifier.height(18.dp))

                SeverSectionLabel(text = "Available")
                Spacer(modifier = Modifier.height(10.dp))
                if (isLoading) {
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(8) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(58.dp)
                                    .shimmerBackground(RoundedCornerShape(14.dp))
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(apps, key = { it.packageName }) { app ->
                            AppDrawerListItem(
                                app = app,
                                isSelected = selectedApps.contains(app),
                                onAppToggled = { onAppToggled(app) }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onConfirm,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SeverAccent,
                        contentColor = SeverDark,
                        disabledContainerColor = SeverSurfaceElevated,
                        disabledContentColor = SeverTextTertiary
                    ),
                    enabled = selectedApps.isNotEmpty()
                ) {
                    val label = if (selectedApps.isEmpty()) "Select apps" else "Add ${selectedApps.size} ${if (selectedApps.size == 1) "app" else "apps"}"
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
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
    Surface(
        onClick = onAppToggled,
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) SeverAccentMuted else SeverSurface,
        border = BorderStroke(1.dp, if (isSelected) SeverAccent.copy(alpha = 0.45f) else SeverBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(SeverSurfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(app.icon)
                        .crossfade(true)
                        .build(),
                    contentDescription = "App Icon",
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = SeverTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = app.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = SeverTextTertiary
                )
            }
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onAppToggled() },
                colors = CheckboxDefaults.colors(
                    checkedColor = SeverAccent,
                    checkmarkColor = SeverDark,
                    uncheckedColor = SeverTextTertiary
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppDrawerPreview() {
    val apps = listOf(
        AppInfo(name = "Instagram", icon = null, packageName = "com.instagram.android", category = "Social"),
        AppInfo(name = "YouTube", icon = null, packageName = "com.google.android.youtube", category = "Video"),
        AppInfo(name = "Reddit", icon = null, packageName = "com.reddit.frontpage", category = "Social")
    )
    val selected = remember { mutableStateOf(setOf(apps[1])) }
    SeverTheme {
        AppDrawerContent(
            onDismiss = {},
            onConfirm = {},
            searchQuery = "",
            apps = apps,
            selectedApps = selected.value,
            onSearchQueryChanged = {},
            onAppToggled = { app ->
                selected.value = if (app in selected.value) selected.value - app else selected.value + app
            },
            isLoading = false
        )
    }
}

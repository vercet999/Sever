package com.thevercet.sever.ui.screens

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thevercet.sever.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlocklistScreen() {
    var domain by remember { mutableStateOf("") }
    var selectedDuration by remember { mutableStateOf("90D") }
    var showConfirmationDialog by remember { mutableStateOf(false) }
    
    // Active severances state
    val activeSeverances = remember { mutableStateListOf<ActiveSeverance>() }

    val durations = listOf("1D", "7D", "15D", "30D", "60D", "90D")

    if (showConfirmationDialog) {
        ConfirmationDialog(
            onDismissRequest = { showConfirmationDialog = false },
            onConfirm = {
                // Execute severance logic
                val days = selectedDuration.removeSuffix("D").toIntOrNull() ?: 0
                activeSeverances.add(
                    ActiveSeverance(
                        domain = domain.lowercase().trim(),
                        remainingTime = "${days}d 00h",
                        progress = 0.01f // Starting progress
                    )
                )
                domain = ""
                showConfirmationDialog = false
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
                    IconButton(onClick = { /* TODO */ }) {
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
                        value = domain,
                        onValueChange = { domain = it },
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
                    Text(
                        "Enter the exact website URL you wish to sever",
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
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
                    onClick = { showConfirmationDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SeverAccent,
                        contentColor = Color.Black
                    ),
                    enabled = domain.isNotBlank()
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
                items(activeSeverances) { severance ->
                    ActiveSeveranceItem(severance)
                }
            }

            item { Spacer(modifier = Modifier.height(140.dp)) }
        }
    }
}

@Composable
fun ConfirmationDialog(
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
                "This action will block access to the selected domain for the entire lock duration. This commitment cannot be reversed once activated.",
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
fun ActiveSeveranceItem(severance: ActiveSeverance) {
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
                    progress = { severance.progress },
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
                    text = severance.remainingTime,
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

data class ActiveSeverance(
    val domain: String,
    val remainingTime: String,
    val progress: Float
)

@Preview
@Composable
fun BlocklistScreenPreview() {
    SeverTheme {
        BlocklistScreen()
    }
}
package com.thevercet.sever.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thevercet.sever.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirectivesScreen(onNavigateToNewOrder: () -> Unit) {
    var selectedFilter by remember { mutableStateOf<DirectiveStatus?>(null) }
    val tabs = listOf(
        "ACTIVE" to DirectiveStatus.ACTIVE,
        "PENDING" to DirectiveStatus.PENDING,
        "FAILED" to DirectiveStatus.FAILED
    )

    val filteredDirectives = remember(selectedFilter) {
        if (selectedFilter == null) sampleDirectives
        else sampleDirectives.filter { it.status == selectedFilter }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "DIRECTIVES",
                        fontFamily = JetbrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        letterSpacing = 2.sp
                    )
                },
                actions = {
                    IconButton(onClick = onNavigateToNewOrder) {
                        Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White)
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
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Custom Tab Row with Filtering
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.Start
                ) {
                    tabs.forEach { (title, status) ->
                        val isSelected = selectedFilter == status
                        val tabColor = when(status) {
                            DirectiveStatus.ACTIVE -> SeverAccent
                            DirectiveStatus.PENDING -> Color.Gray
                            DirectiveStatus.FAILED -> SeverWarning
                        }
                        
                        Column(
                            modifier = Modifier
                                .padding(end = 24.dp)
                                .width(IntrinsicSize.Max)
                        ) {
                            TextButton(
                                onClick = { 
                                    selectedFilter = if (isSelected) null else status
                                },
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(
                                    text = title,
                                    color = if (isSelected) Color.White else Color.Gray,
                                    fontFamily = JetbrainsMono,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(2.dp)
                                        .background(tabColor)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Directives List
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredDirectives) { directive ->
                        DirectiveItem(directive)
                    }
                    // Spacer to ensure content isn't covered by floating bar and island
                    item { Spacer(modifier = Modifier.height(200.dp)) }
                }
            }

            // Footer Section (Discipline Score & The Judge)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(SeverBackground)
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp, bottom = 85.dp) // Gap above persistent island
            ) {
                HorizontalDivider(color = Color.Gray.copy(alpha = 0.2f), thickness = 1.dp)
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            "DISCIPLINE SCORE",
                            color = SeverAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetbrainsMono
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                "47",
                                color = Color.White,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetbrainsMono
                            )
                            Text(
                                "/100",
                                color = Color.Gray,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetbrainsMono,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Outlined.Gavel,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "THE JUDGE",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetbrainsMono
                            )
                        }
                        Text(
                            "\"MEDIOCRITY DETECTED. DO BETTER.\"",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontFamily = JetbrainsMono,
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DirectiveItem(directive: Directive) {
    val statusColor = when (directive.status) {
        DirectiveStatus.ACTIVE -> SeverAccent
        DirectiveStatus.PENDING -> Color.Gray
        DirectiveStatus.FAILED -> SeverWarning
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SeverSurface),
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            // Left Status Bar
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(statusColor)
            )

            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .padding(start = 12.dp), // Extra padding for left bar
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icon Box
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                        .border(1.dp, Color.Gray.copy(alpha = 0.1f), RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        directive.icon,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Center Content
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = directive.title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        fontFamily = JetbrainsMono
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        color = Color.Gray.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = directive.category,
                            color = Color.Gray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetbrainsMono,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                // Right Content
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = directive.statusText,
                        color = if (directive.status == DirectiveStatus.FAILED) SeverWarning else statusColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        fontFamily = JetbrainsMono
                    )
                    Text(
                        text = directive.label,
                        color = Color.Gray,
                        fontSize = 10.sp,
                        fontFamily = JetbrainsMono
                    )
                }
            }

            // Status Dot
            Box(
                modifier = Modifier
                    .padding(8.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(statusColor)
                    .align(Alignment.TopEnd)
            )
            
            // Bottom Progress Bar (for active ones)
            if (directive.status == DirectiveStatus.ACTIVE) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.4f)
                        .height(2.dp)
                        .align(Alignment.BottomStart)
                        .padding(start = 12.dp)
                        .background(statusColor)
                )
            }
        }
    }
}

enum class DirectiveStatus {
    ACTIVE, PENDING, FAILED
}

data class Directive(
    val title: String,
    val category: String,
    val statusText: String,
    val label: String,
    val icon: ImageVector,
    val status: DirectiveStatus,
    val progress: Float = 0f
)

val sampleDirectives = listOf(
    Directive(
        "SIX PACK",
        "KINETIC",
        "D-68",
        "REMAINING",
        Icons.Default.ElectricBolt,
        DirectiveStatus.ACTIVE
    ),
    Directive(
        "DEEP WORK",
        "COGNITIVE",
        "D-24",
        "REMAINING",
        Icons.Default.Psychology,
        DirectiveStatus.ACTIVE
    ),
    Directive(
        "5AM WAKE UP",
        "PROTOCOL",
        "T-MINUS",
        "STARTS D-02",
        Icons.Default.Assignment,
        DirectiveStatus.PENDING
    ),
    Directive(
        "NO SUGAR",
        "RESTRICTIONS",
        "FAILURE",
        "IMMINENT",
        Icons.Default.Block,
        DirectiveStatus.FAILED
    )
)

@Preview
@Composable
fun DirectivesScreenPreview() {
    SeverTheme {
        DirectivesScreen(onNavigateToNewOrder = {})
    }
}

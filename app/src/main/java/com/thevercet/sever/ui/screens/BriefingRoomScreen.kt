package com.thevercet.sever.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.thevercet.sever.data.local.DirectiveEntity
import com.thevercet.sever.ui.theme.*
import com.thevercet.sever.ui.viewmodel.DirectiveViewModel
import kotlinx.coroutines.delay

@Composable
fun BriefingRoomScreen(
    directiveId: Int,
    onNavigateBack: () -> Unit,
    viewModel: DirectiveViewModel = hiltViewModel()
) {
    val directives by viewModel.allDirectives.collectAsStateWithLifecycle()
    val directive = remember(directives, directiveId) {
        directives.find { it.id == directiveId }
    }

    if (directive == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = SeverAccent)
        }
        return
    }

    BriefingRoomContent(
        directive = directive,
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BriefingRoomContent(
    directive: DirectiveEntity,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(SeverAccent)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "DIRECTIVE #${directive.id.toString().padStart(2, '0')}",
                            fontFamily = JetbrainsMono,
                            fontSize = 12.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = SeverBackground)
            )
        },
        containerColor = SeverBackground,
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .navigationBarsPadding()
            ) {
                Button(
                    onClick = { /* Submit Report */ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SeverAccent),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        "SUBMIT REPORT",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetbrainsMono
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            
            // Status Badge
            Surface(
                color = Color.Black.copy(alpha = 0.3f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SeverAccent.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(SeverAccent))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "STATUS: ${directive.status}",
                        color = SeverAccent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetbrainsMono
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = directive.title.uppercase(),
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = JetbrainsMono,
                textAlign = TextAlign.Center,
                lineHeight = 38.sp
            )

            if (directive.note.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = directive.note,
                    color = Color.Gray,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Time Remaining Section
            TimeRemainingDisplay(directive.deadlineDateTime)

            Spacer(modifier = Modifier.height(16.dp))

            // Streak Cards
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                StreakCard(label = "DAY STREAK", value = "12", modifier = Modifier.weight(1f))
                StreakCard(label = "DAY STREAK", value = "12", modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Performance Log
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "PERFORMANCE LOG",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetbrainsMono
                    )
                    Text(
                        "LAST 30 CYCLES",
                        color = Color.Gray,
                        fontSize = 10.sp,
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                PerformanceGrid()
            }
            
            // Extra spacer to ensure content isn't hidden behind the floating button
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun TimeRemainingDisplay(deadline: Long) {
    var currentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }
    
    LaunchedEffect(Unit) {
        while (true) {
            currentTime = System.currentTimeMillis()
            delay(1000)
        }
    }

    val diff = (deadline - currentTime).coerceAtLeast(0)
    val days = diff / (24 * 60 * 60 * 1000)
    val hours = (diff / (60 * 60 * 1000)) % 24
    val minutes = (diff / (60 * 1000)) % 60
    val seconds = (diff / 1000) % 60

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .border(1.dp, SeverAccent.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
            .background(SeverSurface.copy(alpha = 0.3f), RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "TIME REMAINING",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = JetbrainsMono
            )
            Spacer(modifier = Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                TimeUnitText(days.toString().padStart(2, '0'), "D")
                TimeUnitText(hours.toString().padStart(2, '0'), "H")
                TimeUnitText(minutes.toString().padStart(2, '0'), "M")
                TimeUnitText(seconds.toString().padStart(2, '0'), "S")
            }
        }
    }
}

@Composable
fun TimeUnitText(value: String, label: String) {
    Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(start = 8.dp)) {
        Text(
            text = value,
            color = SeverAccent,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = JetbrainsMono
        )
        Text(
            text = "$label''",
            color = SeverAccent,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = JetbrainsMono,
            modifier = Modifier.padding(bottom = 4.dp, start = 2.dp)
        )
    }
}

@Composable
fun StreakCard(label: String, value: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(80.dp)
            .border(1.dp, SeverAccent.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
            .background(SeverSurface.copy(alpha = 0.3f), RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = value,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = JetbrainsMono
            )
            Text(
                text = label,
                color = SeverAccent,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = JetbrainsMono
            )
        }
    }
}

@Composable
fun PerformanceGrid() {
    val items = List(30) { index ->
        when {
            index < 18 -> "SUCCESS"
            index == 18 -> "FAIL"
            index < 22 -> "SUCCESS"
            index == 22 -> "FAIL"
            index < 26 -> "SUCCESS"
            else -> "EMPTY"
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (row in 0 until 5) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                for (col in 0 until 7) {
                    val index = row * 7 + col
                    if (index < 30) {
                        val status = items[index]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    when (status) {
                                        "SUCCESS" -> SeverAccent
                                        "FAIL" -> SeverWarning.copy(alpha = 0.2f)
                                        else -> SeverSurface.copy(alpha = 0.5f)
                                    }
                                )
                                .then(
                                    if (status == "FAIL") Modifier.border(1.dp, SeverWarning.copy(alpha = 0.5f), RoundedCornerShape(4.dp)) else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (status == "FAIL") {
                                Icon(Icons.Default.Close, null, tint = SeverWarning, modifier = Modifier.size(16.dp))
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun BriefingRoomPreview() {
    val sample = DirectiveEntity(
        id = 4,
        title = "Reading Protocol",
        note = "Read 30 pages of non-fiction. No interruptions. Digital devices powered down.",
        category = "Mental",
        threatLevel = "IMPORTANT",
        startImmediately = true,
        startDateTime = System.currentTimeMillis(),
        deadlineDateTime = System.currentTimeMillis() + 3600000 * 4 + 240000 + 4000,
        status = "ACTIVE",
        createdAt = System.currentTimeMillis()
    )
    SeverTheme {
        BriefingRoomContent(directive = sample, onNavigateBack = {})
    }
}

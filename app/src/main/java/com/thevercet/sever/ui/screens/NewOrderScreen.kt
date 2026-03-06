package com.thevercet.sever.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.*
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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun NewOrderScreen(onNavigateBack: () -> Unit) {
    val calendar = remember {
        Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 7)
        }
    }
    
    val initialMonth = remember { SimpleDateFormat("MMM", Locale.ENGLISH).format(calendar.time).uppercase() }
    val initialDay = remember { SimpleDateFormat("d", Locale.ENGLISH).format(calendar.time) }
    val initialTime = remember { SimpleDateFormat("HH:00", Locale.ENGLISH).format(calendar.time) }

    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedClass by remember { mutableStateOf("Physical") }
    var threatLevel by remember { mutableStateOf("ELEVATED") }
    
    // Deadline state
    var selectedMonth by remember { mutableStateOf(initialMonth) }
    var selectedDay by remember { mutableStateOf(initialDay) }
    var selectedTime by remember { mutableStateOf(initialTime) }

    val directiveClasses = listOf(
        DirectiveClass("Physical", Icons.AutoMirrored.Filled.DirectionsRun, "ELEVATED"),
        DirectiveClass("Mental", Icons.Default.Psychology, "ELEVATED"),
        DirectiveClass("Professional", Icons.Default.Work, "SEVERE"),
        DirectiveClass("Financial", Icons.Default.Payments, "SEVERE"),
        DirectiveClass("Social", Icons.Default.Groups, "LOW"),
        DirectiveClass("Personal", Icons.Default.Person, "ELEVATED"),
        DirectiveClass("Restriction", Icons.Default.Block, "SEVERE")
    )

    val consequences = when (threatLevel) {
        "LOW" -> listOf("−2 Discipline score", "Warning notification")
        "ELEVATED" -> listOf("−5 Discipline score", "−10 minutes screen time allowance next day")
        "SEVERE" -> listOf("−10 Discipline score", "−30 minutes global screen time", "Emergency override disabled for 24h")
        "CRITICAL" -> listOf("−25 Discipline score", "−60 minutes screen time", "Emergency override disabled for 72h", "Block high-distraction apps for 24h")
        else -> emptyList()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "NEW ORDER",
                        fontFamily = JetbrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        letterSpacing = 2.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { /* Help */ }) {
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

            // Objective Parameters Header
            item {
                SectionHeader("OBJECTIVE PARAMETERS")
            }

            // Directive Title
            item {
                Column {
                    Text("DIRECTIVE TITLE", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = JetbrainsMono)
                    Spacer(modifier = Modifier.height(8.dp))
                    SeverTextField(
                        value = title,
                        onValueChange = { title = it },
                        placeholder = "ENTER OBJECTIVE (e.g., 5AM WAKE UP)"
                    )
                }
            }

            // Note
            item {
                Column {
                    Text("NOTE", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = JetbrainsMono)
                    Spacer(modifier = Modifier.height(8.dp))
                    SeverTextField(
                        value = note,
                        onValueChange = { if (it.length <= 120) note = it },
                        placeholder = "NOTE: [120 CHAR MAX]"
                    )
                }
            }

            // Directive Class
            item {
                Column {
                    SectionHeader("DIRECTIVE CLASS")
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        directiveClasses.forEach { dc ->
                            ClassItem(
                                name = dc.name.uppercase(),
                                icon = dc.icon,
                                isSelected = selectedClass == dc.name,
                                onClick = {
                                    selectedClass = dc.name
                                    threatLevel = dc.suggestedThreat
                                }
                            )
                        }
                    }
                }
            }

            // Termination Deadline
            item {
                Column {
                    Text("TERMINATION DEADLINE", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = JetbrainsMono)
                    Spacer(modifier = Modifier.height(8.dp))
                    FunctionalDeadlinePicker(
                        selectedMonth = selectedMonth,
                        selectedDay = selectedDay,
                        selectedTime = selectedTime,
                        onMonthSelected = { selectedMonth = it },
                        onDaySelected = { selectedDay = it },
                        onTimeSelected = { selectedTime = it }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Deadline is final. Extensions require Governance.",
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }
            }

            // Threat Level
            item {
                Column {
                    SectionHeader("THREAT LEVEL")
                    Spacer(modifier = Modifier.height(12.dp))
                    ThreatLevelSelector(
                        selectedLevel = threatLevel,
                        onLevelSelected = { threatLevel = it }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    val threatDesc = when(threatLevel) {
                        "LOW" -> "LOW: Reminder only"
                        "ELEVATED" -> "ELEVATED: Minor penalty"
                        "SEVERE" -> "SEVERE: Strong penalty"
                        "CRITICAL" -> "CRITICAL: Punishment + lockdown"
                        else -> ""
                    }
                    Text(
                        threatDesc,
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }
            }

            // Consequences
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SeverSurface.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.2f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("CONSEQUENCES", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = JetbrainsMono)
                        Spacer(modifier = Modifier.height(12.dp))
                        consequences.forEach { ConsequenceItem(it) }
                    }
                }
            }

            // Issue Directive Button
            item {
                Button(
                    onClick = { /* Issue Directive */ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SeverAccent,
                        contentColor = Color.Black
                    ),
                    enabled = title.isNotBlank()
                ) {
                    Text(
                        "ISSUE DIRECTIVE",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        fontFamily = JetbrainsMono,
                        letterSpacing = 1.sp
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(40.dp)) }
        }
    }
}

data class DirectiveClass(val name: String, val icon: ImageVector, val suggestedThreat: String)

@Composable
private fun SectionHeader(title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.width(3.dp).height(16.dp).background(SeverAccent))
        Spacer(modifier = Modifier.width(8.dp))
        Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = JetbrainsMono)
    }
}

@Composable
private fun SeverTextField(value: String, onValueChange: (String) -> Unit, placeholder: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, color = Color.Gray, fontSize = 14.sp, fontFamily = JetbrainsMono) },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = SeverAccent,
            unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f),
            cursorColor = SeverAccent,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        ),
        shape = RoundedCornerShape(8.dp),
        singleLine = true
    )
}

@Composable
private fun ClassItem(name: String, icon: ImageVector, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(140.dp)
            .height(50.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (isSelected) SeverAccent else SeverSurface)
            .border(1.dp, if (isSelected) SeverAccent else Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = if (isSelected) Color.Black else Color.Gray, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(name, color = if (isSelected) Color.Black else Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = JetbrainsMono)
        }
    }
}

@Composable
private fun ThreatLevelSelector(selectedLevel: String, onLevelSelected: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(SeverSurface, RoundedCornerShape(4.dp))
            .padding(4.dp)
    ) {
        val levels = listOf("LOW", "ELEVATED", "SEVERE", "CRITICAL")
        levels.forEach { level ->
            val isSelected = selectedLevel == level
            val levelColor = when (level) {
                "LOW" -> Color.Gray
                "ELEVATED" -> Color(0xFFFFD700)
                "SEVERE" -> SeverAccent
                "CRITICAL" -> SeverWarning
                else -> Color.Gray
            }
            
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (isSelected) levelColor else Color.Transparent)
                    .clickable { onLevelSelected(level) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = level,
                    color = if (isSelected) Color.Black else levelColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = JetbrainsMono
                )
            }
        }
    }
}

@Composable
private fun ConsequenceItem(text: String) {
    Row(modifier = Modifier.padding(vertical = 4.dp)) {
        Text("•", color = SeverAccent, modifier = Modifier.padding(end = 8.dp))
        Text(text, color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
fun FunctionalDeadlinePicker(
    selectedMonth: String,
    selectedDay: String,
    selectedTime: String,
    onMonthSelected: (String) -> Unit,
    onDaySelected: (String) -> Unit,
    onTimeSelected: (String) -> Unit
) {
    val months = listOf("JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC")
    val days = (1..31).map { it.toString() }
    val times = (0..23).map { "${it.toString().padStart(2, '0')}:00" }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .background(SeverSurface, RoundedCornerShape(8.dp))
            .border(1.dp, Color.Gray.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            WheelPicker(items = months, initialIndex = months.indexOf(selectedMonth), modifier = Modifier.weight(1f), onItemSelected = onMonthSelected)
            WheelPicker(items = days, initialIndex = days.indexOf(selectedDay), modifier = Modifier.weight(1f), onItemSelected = onDaySelected)
            WheelPicker(items = times, initialIndex = times.indexOf(selectedTime), modifier = Modifier.weight(1f), onItemSelected = onTimeSelected)
        }
        
        // Selection overlay center bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .align(Alignment.Center)
                .background(SeverAccent.copy(alpha = 0.1f))
                .border(1.dp, SeverAccent.copy(alpha = 0.3f))
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WheelPicker(
    items: List<String>,
    initialIndex: Int,
    modifier: Modifier = Modifier,
    onItemSelected: (String) -> Unit
) {
    val pagerState = rememberPagerState(
        initialPage = if (initialIndex != -1) initialIndex else 0,
        pageCount = { items.size }
    )
    
    LaunchedEffect(pagerState.currentPage) {
        onItemSelected(items[pagerState.currentPage])
    }

    VerticalPager(
        state = pagerState,
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        pageSize = PageSize.Fixed(40.dp),
        contentPadding = PaddingValues(vertical = 40.dp)
    ) { page ->
        val isSelected = pagerState.currentPage == page
        Box(
            modifier = Modifier.fillMaxWidth().height(40.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = items[page],
                color = if (isSelected) SeverAccent else Color.Gray.copy(alpha = 0.5f),
                fontSize = if (isSelected) 18.sp else 14.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                fontFamily = JetbrainsMono,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview
@Composable
fun NewOrderScreenPreview() {
    SeverTheme {
        NewOrderScreen(onNavigateBack = {})
    }
}

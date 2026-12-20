package com.thevercet.sever.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.hilt.navigation.compose.hiltViewModel
import com.thevercet.sever.data.local.DirectiveClass
import com.thevercet.sever.data.local.ThreatLevel
import com.thevercet.sever.ui.theme.*
import com.thevercet.sever.ui.viewmodel.DirectiveViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun NewOrderScreen(
    onNavigateBack: () -> Unit,
    viewModel: DirectiveViewModel = hiltViewModel()
) {
    // We delegate the UI and logic to NewOrderContent to avoid ViewModel instantiation issues in Previews.
    NewOrderContent(
        onNavigateBack = onNavigateBack,
        onIssueDirective = { title, description, category, threatLevel, startTime, deadlineDateTime ->
            viewModel.issueDirective(
                title = title,
                description = description,
                category = category,
                threatLevelStr = threatLevel,
                startTime = startTime,
                deadlineDateTime = deadlineDateTime
            )
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun NewOrderContent(
    onNavigateBack: () -> Unit,
    onIssueDirective: (String, String, String, String, Long, Long) -> Unit
) {
    val currentCalendar = remember { Calendar.getInstance() }
    val curYear = currentCalendar.get(Calendar.YEAR)
    val monthList = listOf("JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC")
    
    val defaultDeadlineCalendar = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, 7)
    }
    
    val defaultMonth = SimpleDateFormat("MMM", Locale.ENGLISH).format(defaultDeadlineCalendar.time).uppercase()
    val defaultDay = SimpleDateFormat("d", Locale.ENGLISH).format(defaultDeadlineCalendar.time)
    val defaultYear = defaultDeadlineCalendar.get(Calendar.YEAR).toString()

    val curMonthStr = SimpleDateFormat("MMM", Locale.ENGLISH).format(currentCalendar.time).uppercase()
    val curDayStr = SimpleDateFormat("d", Locale.ENGLISH).format(currentCalendar.time)
    val curTimeStr = SimpleDateFormat("HH:00", Locale.ENGLISH).format(currentCalendar.time)

    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var showNoteField by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var selectedClass by remember { mutableStateOf("Physical") }
    var threatLevel by remember { mutableStateOf("IMPORTANT") }
    
    // Start state
    var startImmediately by remember { mutableStateOf(true) }
    var selectedStartMonth by remember { mutableStateOf(curMonthStr) }
    var selectedStartDay by remember { mutableStateOf(curDayStr) }
    var selectedStartTime by remember { mutableStateOf(curTimeStr) }

    // Deadline state
    var selectedMonth by remember { mutableStateOf(defaultMonth) }
    var selectedDay by remember { mutableStateOf(defaultDay) }
    var selectedYear by remember { mutableStateOf(defaultYear) }

    val directiveClasses = listOf(
        DirectiveClassItem("Physical", Icons.AutoMirrored.Filled.DirectionsRun, "IMPORTANT"),
        DirectiveClassItem("Mental", Icons.Default.Psychology, "IMPORTANT"),
        DirectiveClassItem("Professional", Icons.Default.Work, "SERIOUS"),
        DirectiveClassItem("Financial", Icons.Default.Payments, "SERIOUS"),
        DirectiveClassItem("Social", Icons.Default.Groups, "ROUTINE"),
        DirectiveClassItem("Restriction", Icons.Default.Block, "SERIOUS")
    )

    val consequences = when (threatLevel) {
        "ROUTINE" -> listOf("−2 Discipline score", "Warning notification")
        "IMPORTANT" -> listOf("−5 Discipline score", "−10 minutes screen time allowance next day")
        "SERIOUS" -> listOf("−10 Discipline score", "−30 minutes global screen time", "Emergency override disabled for 24h")
        "CRITICAL" -> listOf("−25 Discipline score", "−60 minutes screen time", "Emergency override disabled for 72h", "Block high-distraction apps for 24h")
        else -> emptyList()
    }

    // ENFORCE VALID DEADLINE LOGIC
    LaunchedEffect(selectedMonth, selectedDay, selectedYear) {
        val now = Calendar.getInstance()
        val monthIdx = monthList.indexOf(selectedMonth)
        val dayInt = selectedDay.toIntOrNull() ?: 1
        val yearInt = selectedYear.toIntOrNull() ?: curYear
        
        val sel = Calendar.getInstance().apply {
            set(Calendar.YEAR, yearInt)
            set(Calendar.MONTH, monthIdx)
            set(Calendar.DAY_OF_MONTH, dayInt)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
        }
        
        if (sel.before(now)) {
            if (selectedYear == curYear.toString()) {
                selectedYear = (curYear + 1).toString()
            }
        }
    }

    val onYearSelected: (String) -> Unit = { year ->
        if (year == curYear.toString()) {
            val now = Calendar.getInstance()
            val monthIdx = monthList.indexOf(selectedMonth)
            val dayInt = selectedDay.toIntOrNull() ?: 1
            
            val check = Calendar.getInstance().apply {
                set(Calendar.YEAR, curYear)
                set(Calendar.MONTH, monthIdx)
                set(Calendar.DAY_OF_MONTH, dayInt)
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
            }
            
            if (check.before(now)) {
                val reset = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 7) }
                selectedMonth = monthList[reset.get(Calendar.MONTH)]
                selectedDay = reset.get(Calendar.DAY_OF_MONTH).toString()
                selectedYear = curYear.toString()
            } else {
                selectedYear = year
            }
        } else {
            selectedYear = year
        }
    }

    val deadlineNote = remember(selectedMonth, selectedDay, selectedYear) {
        val sel = Calendar.getInstance()
        val monthIdx = monthList.indexOf(selectedMonth)
        val dayInt = selectedDay.toIntOrNull() ?: 1
        val yearInt = selectedYear.toIntOrNull() ?: curYear
        
        sel.set(Calendar.YEAR, yearInt)
        sel.set(Calendar.MONTH, monthIdx)
        sel.set(Calendar.DAY_OF_MONTH, dayInt)
        
        val fullMonthName = SimpleDateFormat("MMMM", Locale.ENGLISH).format(sel.time)
        val suffix = when (dayInt) {
            1, 21, 31 -> "st"
            2, 22 -> "nd"
            3, 23 -> "rd"
            else -> "th"
        }
        
        val now = Calendar.getInstance()
        val isTomorrow = (sel.get(Calendar.DAY_OF_YEAR) == (now.get(Calendar.DAY_OF_YEAR) + 1)) && (sel.get(Calendar.YEAR) == now.get(Calendar.YEAR))
        
        val datePart = if (isTomorrow) "Tomorrow" 
                      else if (sel.get(Calendar.YEAR) > now.get(Calendar.YEAR)) "$fullMonthName ${dayInt}$suffix, ${sel.get(Calendar.YEAR)}"
                      else "$fullMonthName ${dayInt}$suffix"
                      
        "Deadline is set to $datePart"
    }

    // --- COMPUTED START DATE LISTS (Next 6 Months Only) ---
    val availableStartMonths = remember(curMonthStr) {
        val idx = monthList.indexOf(curMonthStr)
        (0..6).map { monthList[(idx + it) % 12] }
    }
    
    val computedStartYear = remember(selectedStartMonth, curMonthStr) {
        val curIdx = monthList.indexOf(curMonthStr)
        val selIdx = monthList.indexOf(selectedStartMonth)
        if (selIdx < curIdx) (curYear + 1).toString() else curYear.toString()
    }

    // AUTO-UPDATE DEADLINE TO 7 DAYS AFTER START DATE
    LaunchedEffect(selectedStartMonth, selectedStartDay, computedStartYear, startImmediately) {
        val startCal = Calendar.getInstance()
        if (!startImmediately) {
            val monthIdx = monthList.indexOf(selectedStartMonth).coerceAtLeast(0)
            val dayInt = selectedStartDay.toIntOrNull() ?: 1
            startCal.set(Calendar.YEAR, computedStartYear.toInt())
            startCal.set(Calendar.MONTH, monthIdx)
            startCal.set(Calendar.DAY_OF_MONTH, dayInt)
        }
        
        startCal.add(Calendar.DAY_OF_YEAR, 7)
        
        selectedMonth = monthList[startCal.get(Calendar.MONTH)]
        selectedDay = startCal.get(Calendar.DAY_OF_MONTH).toString()
        selectedYear = startCal.get(Calendar.YEAR).toString()
    }
    
    val startDaysInMonth = remember(selectedStartMonth, computedStartYear) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, computedStartYear.toInt())
            set(Calendar.MONTH, monthList.indexOf(selectedStartMonth))
        }.getActualMaximum(Calendar.DAY_OF_MONTH)
    }
    
    val availableStartDays = remember(selectedStartMonth, startDaysInMonth, curDayStr) {
        val curDay = curDayStr.toInt()
        if (selectedStartMonth == availableStartMonths.first()) {
            (curDay..startDaysInMonth).map { it.toString() }
        } else if (selectedStartMonth == availableStartMonths.last()) {
            (1..minOf(curDay, startDaysInMonth)).map { it.toString() }
        } else {
            (1..startDaysInMonth).map { it.toString() }
        }
    }
    
    val availableStartTimes = remember(selectedStartMonth, selectedStartDay, curDayStr, curTimeStr, startDaysInMonth) {
        val curDay = curDayStr.toInt()
        val selDay = selectedStartDay.toIntOrNull() ?: 1
        val curHour = curTimeStr.split(":")[0].toInt()
        
        if (selectedStartMonth == availableStartMonths.first() && selDay == curDay) {
            (curHour..23).map { "${it.toString().padStart(2, '0')}:00" }
        } else if (selectedStartMonth == availableStartMonths.last() && selDay == minOf(curDay, startDaysInMonth)) {
            (0..curHour).map { "${it.toString().padStart(2, '0')}:00" }
        } else {
            (0..23).map { "${it.toString().padStart(2, '0')}:00" }
        }
    }

    // --- COMPUTED DEADLINE LISTS ---
    val deadlineDaysInMonth = remember(selectedMonth, selectedYear) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, selectedYear.toIntOrNull() ?: curYear)
            set(Calendar.MONTH, monthList.indexOf(selectedMonth))
        }.getActualMaximum(Calendar.DAY_OF_MONTH)
    }
    val availableDeadlineDays = remember(deadlineDaysInMonth) {
        (1..deadlineDaysInMonth).map { it.toString() }
    }
    val availableDeadlineMonths = monthList
    val availableDeadlineYears = listOf(curYear.toString(), (curYear + 1).toString())

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = SeverSurface,
            title = {
                Text(
                    "ISSUE A DIRECTIVE",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontFamily = JetbrainsMono
                )
            },
            text = {
                Text(
                    "Directives are commitments tracked over time. Choose a category and threat level, then either start immediately or schedule a future start.\n\n" +
                        "Once active, submit a daily report from the briefing room. You get one report per day. Missing a day or failing at the deadline triggers the consequences listed for that threat level, including discipline score and screen-time penalties.\n\n" +
                        "Judgement mode changes the tone of system messages only; outcomes stay the same.",
                    color = Color.Gray,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text("GOT IT", color = SeverAccent, fontWeight = FontWeight.Bold)
                }
            }
        )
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
                    IconButton(onClick = { showHelpDialog = true }) {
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

            item { SectionHeader("OBJECTIVE PARAMETERS") }

            item {
                Column {
                    Text("DIRECTIVE TITLE", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = JetbrainsMono)
                    Spacer(modifier = Modifier.height(8.dp))
                    SeverTextField(
                        value = title,
                        onValueChange = { title = it },
                        placeholder = "ENTER OBJECTIVE (e.g., 5AM WAKE UP)"
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    AnimatedVisibility(visible = !showNoteField) {
                        Text(
                            text = "+ ADD NOTE",
                            color = SeverAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetbrainsMono,
                            modifier = Modifier.clickable { showNoteField = true }.padding(vertical = 4.dp)
                        )
                    }

                    AnimatedVisibility(visible = showNoteField) {
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("NOTE", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = JetbrainsMono)
                                Icon(Icons.Default.Close, null, tint = Color.Gray, modifier = Modifier.size(16.dp).clickable { showNoteField = false; note = "" })
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            SeverTextField(value = note, onValueChange = { if (it.length <= 120) note = it }, placeholder = "NOTE: [120 CHAR MAX]")
                        }
                    }
                }
            }

            item {
                Column {
                    SectionHeader("CATEGORY")
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        directiveClasses.forEach { dc ->
                            ClassItem(name = dc.name.uppercase(), icon = dc.icon, isSelected = selectedClass == dc.name, onClick = { selectedClass = dc.name; threatLevel = dc.suggestedThreat })
                        }
                    }
                }
            }

            item {
                Column {
                    SectionHeader("TIMELINE")
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("START", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = JetbrainsMono)
                    Spacer(modifier = Modifier.height(8.dp))
                    StartToggle(immediately = startImmediately, onToggle = { startImmediately = it })

                    AnimatedVisibility(visible = !startImmediately) {
                        Column {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("START DATE & TIME", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = JetbrainsMono)
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            TripleWheelPicker(
                                items1 = availableStartMonths, selected1 = selectedStartMonth, onSelected1 = { selectedStartMonth = it },
                                items2 = availableStartDays, selected2 = selectedStartDay, onSelected2 = { selectedStartDay = it },
                                items3 = availableStartTimes, selected3 = selectedStartTime, onSelected3 = { selectedStartTime = it },
                                isInfinite = false
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("DEADLINE", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = JetbrainsMono)
                    Spacer(modifier = Modifier.height(8.dp))
                    TripleWheelPicker(
                        items1 = availableDeadlineMonths, selected1 = selectedMonth, onSelected1 = { selectedMonth = it },
                        items2 = availableDeadlineDays, selected2 = selectedDay, onSelected2 = { selectedDay = it },
                        items3 = availableDeadlineYears, selected3 = selectedYear, onSelected3 = onYearSelected,
                        isInfinite = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(deadlineNote, color = Color.Gray, fontSize = 11.sp)
                }
            }

            item {
                Column {
                    SectionHeader("THREAT LEVEL")
                    Spacer(modifier = Modifier.height(12.dp))
                    ThreatLevelSelector(selectedLevel = threatLevel, onLevelSelected = { threatLevel = it })
                    Spacer(modifier = Modifier.height(8.dp))
                    val threatDesc = when(threatLevel) {
                        "ROUTINE" -> "ROUTINE: Reminder only"
                        "IMPORTANT" -> "IMPORTANT: Minor penalty"
                        "SERIOUS" -> "SERIOUS: Strong penalty"
                        "CRITICAL" -> "CRITICAL: Punishment + lockdown"
                        else -> ""
                    }
                    Text(threatDesc, color = Color.Gray, fontSize = 11.sp)
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = SeverSurface.copy(alpha = 0.5f)), shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.2f))) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("CONSEQUENCES", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = JetbrainsMono)
                        Spacer(modifier = Modifier.height(12.dp))
                        consequences.forEach { ConsequenceItem(it) }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        val startDateTime = if (startImmediately) {
                            System.currentTimeMillis()
                        } else {
                            getTimestamp(
                                selectedStartMonth,
                                selectedStartDay,
                                computedStartYear,
                                selectedStartTime,
                                monthList
                            )
                        }
                        val deadlineDateTime = getTimestamp(selectedMonth, selectedDay, selectedYear, null, monthList)

                        onIssueDirective(
                            title,
                            note,
                            selectedClass,
                            threatLevel,
                            startDateTime,
                            deadlineDateTime
                        )
                        onNavigateBack()
                    },
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SeverAccent, contentColor = Color.Black),
                    enabled = title.isNotBlank()
                ) {
                    Text("ISSUE DIRECTIVE", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, fontFamily = JetbrainsMono, letterSpacing = 1.sp)
                }
            }
            item { Spacer(modifier = Modifier.height(40.dp)) }
        }
    }
}

private fun getTimestamp(monthStr: String, dayStr: String, yearStr: String, timeStr: String?, monthList: List<String>): Long {
    val cal = Calendar.getInstance()
    cal.set(Calendar.YEAR, yearStr.toInt())
    cal.set(Calendar.MONTH, monthList.indexOf(monthStr))
    cal.set(Calendar.DAY_OF_MONTH, dayStr.toInt())
    if (timeStr != null) {
        val parts = timeStr.split(":")
        cal.set(Calendar.HOUR_OF_DAY, parts[0].toInt())
        cal.set(Calendar.MINUTE, parts[1].toInt())
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
    } else {
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
    }
    return cal.timeInMillis
}

data class DirectiveClassItem(val name: String, val icon: ImageVector, val suggestedThreat: String)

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
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SeverAccent, unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f), cursorColor = SeverAccent, focusedTextColor = Color.White, unfocusedTextColor = Color.White),
        shape = RoundedCornerShape(8.dp),
        singleLine = true
    )
}

@Composable
private fun ClassItem(name: String, icon: ImageVector, isSelected: Boolean, onClick: () -> Unit) {
    Box(modifier = Modifier.width(140.dp).height(50.dp).clip(RoundedCornerShape(4.dp)).background(if (isSelected) SeverAccent else SeverSurface).border(1.dp, if (isSelected) SeverAccent else Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(4.dp)).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = if (isSelected) Color.Black else Color.Gray, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(name, color = if (isSelected) Color.Black else Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = JetbrainsMono)
        }
    }
}

@Composable
private fun StartToggle(immediately: Boolean, onToggle: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().height(50.dp).background(SeverSurface, RoundedCornerShape(4.dp)).padding(4.dp)) {
        Box(modifier = Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(2.dp)).background(if (immediately) SeverAccent else Color.Transparent).clickable { onToggle(true) }, contentAlignment = Alignment.Center) {
            Text("Immediately", color = if (immediately) Color.Black else Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = JetbrainsMono)
        }
        Box(modifier = Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(2.dp)).background(if (!immediately) SeverAccent else Color.Transparent).clickable { onToggle(false) }, contentAlignment = Alignment.Center) {
            Text("Schedule", color = if (!immediately) Color.Black else Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = JetbrainsMono)
        }
    }
}

@Composable
private fun ThreatLevelSelector(selectedLevel: String, onLevelSelected: (String) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().height(50.dp).background(SeverSurface, RoundedCornerShape(4.dp)).padding(4.dp)) {
        val levels = listOf("ROUTINE", "IMPORTANT", "SERIOUS", "CRITICAL")
        levels.forEach { level ->
            val isSelected = selectedLevel == level
            val levelColor = when (level) {
                "ROUTINE" -> Color.Gray
                "IMPORTANT" -> SeverAccent
                "SERIOUS" -> Color(0xFFFFA500)
                "CRITICAL" -> SeverWarning
                else -> Color.Gray
            }
            Box(modifier = Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(2.dp)).background(if (isSelected) levelColor else Color.Transparent).clickable { onLevelSelected(level) }, contentAlignment = Alignment.Center) {
                Text(level, color = if (isSelected) Color.Black else levelColor, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = JetbrainsMono)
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
fun TripleWheelPicker(
    items1: List<String>, selected1: String, onSelected1: (String) -> Unit,
    items2: List<String>, selected2: String, onSelected2: (String) -> Unit,
    items3: List<String>, selected3: String, onSelected3: (String) -> Unit,
    isInfinite: Boolean = false
) {
    LaunchedEffect(items1) {
        if (selected1 !in items1 && items1.isNotEmpty()) onSelected1(items1.first())
    }
    LaunchedEffect(items2) {
        if (selected2 !in items2 && items2.isNotEmpty()) {
            val selInt = selected2.toIntOrNull()
            val maxInt = items2.mapNotNull { it.toIntOrNull() }.maxOrNull()
            if (selInt != null && maxInt != null && selInt > maxInt) {
                onSelected2(maxInt.toString())
            } else {
                onSelected2(items2.first())
            }
        }
    }
    LaunchedEffect(items3) {
        if (selected3 !in items3 && items3.isNotEmpty()) onSelected3(items3.first())
    }

    Box(modifier = Modifier.fillMaxWidth().height(120.dp).background(SeverSurface, RoundedCornerShape(8.dp)).border(1.dp, Color.Gray.copy(alpha = 0.2f), RoundedCornerShape(8.dp))) {
        Row(modifier = Modifier.fillMaxSize()) {
            WheelPicker(items = items1, selectedValue = selected1, modifier = Modifier.weight(1f), onItemSelected = onSelected1, isInfinite = isInfinite)
            WheelPicker(items = items2, selectedValue = selected2, modifier = Modifier.weight(1f), onItemSelected = onSelected2, isInfinite = isInfinite)
            WheelPicker(items = items3, selectedValue = selected3, modifier = Modifier.weight(1f), onItemSelected = onSelected3, isInfinite = isInfinite)
        }
        Box(modifier = Modifier.fillMaxWidth().height(40.dp).align(Alignment.Center).background(SeverAccent.copy(alpha = 0.1f)).border(1.dp, SeverAccent.copy(alpha = 0.3f)))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WheelPicker(
    items: List<String>, 
    selectedValue: String, 
    modifier: Modifier = Modifier, 
    onItemSelected: (String) -> Unit, 
    isInfinite: Boolean = false
) {
    val infiniteCount = 10000
    val targetIndex = items.indexOf(selectedValue).coerceAtLeast(0)
    val initialIndex = if (isInfinite && items.isNotEmpty()) {
        val middle = (infiniteCount / 2)
        val itemsSize = items.size.coerceAtLeast(1)
        middle - (middle % itemsSize) + targetIndex
    } else {
        targetIndex
    }
    
    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { if (isInfinite && items.isNotEmpty()) infiniteCount else items.size })
    
    LaunchedEffect(selectedValue, items) {
        if (items.isNotEmpty()) {
            val currentIndex = pagerState.currentPage % items.size
            val targetIndexInItems = items.indexOf(selectedValue).coerceAtLeast(0)
            if (currentIndex != targetIndexInItems) {
                val delta = targetIndexInItems - currentIndex
                pagerState.animateScrollToPage(pagerState.currentPage + delta)
            }
        }
    }

    LaunchedEffect(pagerState.currentPage, items) {
        if (items.isNotEmpty()) {
            onItemSelected(items[pagerState.currentPage % items.size])
        }
    }

    VerticalPager(state = pagerState, modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally, pageSize = PageSize.Fixed(40.dp), contentPadding = PaddingValues(vertical = 40.dp)) { page ->
        val itemIndex = if (items.isNotEmpty()) page % items.size else 0
        val isSelected = if (items.isNotEmpty()) (pagerState.currentPage % items.size) == itemIndex else true
        
        Box(modifier = Modifier.fillMaxWidth().height(40.dp), contentAlignment = Alignment.Center) {
            if (items.isNotEmpty()) {
                Text(
                    text = items[itemIndex], 
                    color = if (isSelected) SeverAccent else Color.Gray.copy(alpha = 0.5f), 
                    fontSize = if (isSelected) 18.sp else 14.sp, 
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, 
                    fontFamily = JetbrainsMono, 
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview
@Composable
fun NewOrderScreenPreview() {
    SeverTheme {
        NewOrderContent(
            onNavigateBack = {},
            onIssueDirective = { _, _, _, _, _, _ -> }
        )
    }
}

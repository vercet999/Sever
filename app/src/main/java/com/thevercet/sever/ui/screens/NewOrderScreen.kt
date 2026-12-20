package com.thevercet.sever.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.thevercet.sever.domain.ConsequencePolicy
import com.thevercet.sever.ui.components.SeverSectionLabel
import com.thevercet.sever.ui.theme.SeverAccent
import com.thevercet.sever.ui.theme.SeverAccentMuted
import com.thevercet.sever.ui.theme.SeverAmber
import com.thevercet.sever.ui.theme.SeverAmberMuted
import com.thevercet.sever.ui.theme.SeverBackground
import com.thevercet.sever.ui.theme.SeverBorder
import com.thevercet.sever.ui.theme.SeverDark
import com.thevercet.sever.ui.theme.SeverSurface
import com.thevercet.sever.ui.theme.SeverSurfaceElevated
import com.thevercet.sever.ui.theme.SeverTextPrimary
import com.thevercet.sever.ui.theme.SeverTextSecondary
import com.thevercet.sever.ui.theme.SeverTextTertiary
import com.thevercet.sever.ui.theme.SeverTheme
import com.thevercet.sever.ui.theme.SeverWarning
import com.thevercet.sever.ui.theme.SeverWarningMuted
import com.thevercet.sever.ui.viewmodel.DirectiveViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun NewOrderScreen(
    onNavigateBack: () -> Unit,
    viewModel: DirectiveViewModel = hiltViewModel()
) {
    NewOrderContent(
        onNavigateBack = onNavigateBack,
        onIssueDirective = { title, description, directiveClass, threatLevel, startTime, deadlineDateTime ->
            viewModel.issueDirective(
                title = title,
                description = description,
                directiveClass = directiveClass,
                threatLevel = threatLevel,
                startTime = startTime,
                deadlineDateTime = deadlineDateTime
            )
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewOrderContent(
    onNavigateBack: () -> Unit,
    onIssueDirective: (String, String, DirectiveClass, ThreatLevel, Long, Long) -> Unit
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
    var selectedClass by remember { mutableStateOf(DirectiveClass.PHYSICAL) }
    var threatLevel by remember { mutableStateOf(DirectiveClass.PHYSICAL.suggestedThreat) }
    var isSubmitting by remember { mutableStateOf(false) }

    var startImmediately by remember { mutableStateOf(true) }
    var selectedStartMonth by remember { mutableStateOf(curMonthStr) }
    var selectedStartDay by remember { mutableStateOf(curDayStr) }
    var selectedStartTime by remember { mutableStateOf(curTimeStr) }

    var selectedMonth by remember { mutableStateOf(defaultMonth) }
    var selectedDay by remember { mutableStateOf(defaultDay) }
    var selectedYear by remember { mutableStateOf(defaultYear) }

    val directiveClasses = remember {
        listOf(
            DirectiveClassItem(DirectiveClass.PHYSICAL, Icons.AutoMirrored.Filled.DirectionsRun),
            DirectiveClassItem(DirectiveClass.MENTAL, Icons.Default.Psychology),
            DirectiveClassItem(DirectiveClass.PROFESSIONAL, Icons.Default.Work),
            DirectiveClassItem(DirectiveClass.FINANCIAL, Icons.Default.Payments),
            DirectiveClassItem(DirectiveClass.SOCIAL, Icons.Default.Groups),
            DirectiveClassItem(DirectiveClass.RESTRICTION, Icons.Default.Block)
        )
    }

    val policy = remember(threatLevel) { ConsequencePolicy.forThreatLevel(threatLevel) }
    val consequences = remember(policy) {
        buildList {
            add("${policy.scoreDelta} discipline score")
            if (policy.nextDayPenaltyMinutes > 0) {
                add("−${policy.nextDayPenaltyMinutes} min screen time next day")
            }
            if (policy.immediatePenaltyMinutes > 0) {
                add("−${policy.immediatePenaltyMinutes} min immediate screen time")
            }
            if (policy.overrideBlockHours > 0) {
                add("Emergency override disabled for ${policy.overrideBlockHours}h")
            }
            if (policy.lockdownHours > 0) {
                add("Lock down all monitored apps for ${policy.lockdownHours}h")
            }
            if (size == 1) {
                add("Warning notification")
            }
        }
    }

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
        if (sel.before(now) && selectedYear == curYear.toString()) {
            selectedYear = (curYear + 1).toString()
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
        val sel = Calendar.getInstance().apply {
            set(Calendar.YEAR, selectedYear.toIntOrNull() ?: curYear)
            set(Calendar.MONTH, monthList.indexOf(selectedMonth))
            set(Calendar.DAY_OF_MONTH, selectedDay.toIntOrNull() ?: 1)
        }
        val formatted = SimpleDateFormat("MMMM d, yyyy", Locale.ENGLISH).format(sel.time)
        "Ends on $formatted at 11:59 PM"
    }

    val availableStartMonths = remember(curMonthStr) {
        val idx = monthList.indexOf(curMonthStr)
        (0..6).map { monthList[(idx + it) % 12] }
    }

    val computedStartYear = remember(selectedStartMonth, curMonthStr) {
        val curIdx = monthList.indexOf(curMonthStr)
        val selIdx = monthList.indexOf(selectedStartMonth)
        if (selIdx < curIdx) (curYear + 1).toString() else curYear.toString()
    }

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
        when (selectedStartMonth) {
            availableStartMonths.first() -> (curDay..startDaysInMonth).map { it.toString() }
            availableStartMonths.last() -> (1..minOf(curDay, startDaysInMonth)).map { it.toString() }
            else -> (1..startDaysInMonth).map { it.toString() }
        }
    }

    val availableStartTimes = remember(selectedStartMonth, selectedStartDay, curDayStr, curTimeStr, startDaysInMonth) {
        val curDay = curDayStr.toInt()
        val selDay = selectedStartDay.toIntOrNull() ?: 1
        val curHour = curTimeStr.split(":")[0].toInt()
        when {
            selectedStartMonth == availableStartMonths.first() && selDay == curDay ->
                (curHour..23).map { "${it.toString().padStart(2, '0')}:00" }
            selectedStartMonth == availableStartMonths.last() && selDay == minOf(curDay, startDaysInMonth) ->
                (0..curHour).map { "${it.toString().padStart(2, '0')}:00" }
            else -> (0..23).map { "${it.toString().padStart(2, '0')}:00" }
        }
    }

    val deadlineDaysInMonth = remember(selectedMonth, selectedYear) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, selectedYear.toIntOrNull() ?: curYear)
            set(Calendar.MONTH, monthList.indexOf(selectedMonth))
        }.getActualMaximum(Calendar.DAY_OF_MONTH)
    }
    val availableDeadlineDays = remember(deadlineDaysInMonth) {
        (1..deadlineDaysInMonth).map { it.toString() }
    }
    val availableDeadlineYears = listOf(curYear.toString(), (curYear + 1).toString())

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = SeverSurface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "How directives work",
                    style = MaterialTheme.typography.titleMedium,
                    color = SeverTextPrimary
                )
            },
            text = {
                Text(
                    "Directives are commitments tracked over your configured daily reset cycle. Choose a category and threat level, then start immediately or schedule a future start.\n\n" +
                        "Once active, submit one daily report per cycle from the briefing room. Missing a cycle logs a miss, resets your streaks, and deducts 2 discipline score. Reporting a failure or failing at the deadline (requires final-day success and 80% completion) triggers the full consequences listed for that threat level.\n\n" +
                        "CRITICAL lockdown blocks all monitored apps for 24h. Judgement mode changes the tone of Judge messages only; outcomes stay the same.",
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                    color = SeverTextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text("Got it", color = SeverAccent, style = MaterialTheme.typography.labelLarge)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "New directive",
                        style = MaterialTheme.typography.titleMedium,
                        color = SeverTextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = SeverTextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = { showHelpDialog = true }) {
                        Icon(
                            Icons.AutoMirrored.Outlined.HelpOutline,
                            contentDescription = "Help",
                            tint = SeverTextSecondary
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = SeverBackground)
            )
        },
        containerColor = SeverBackground
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            item {
                Column {
                    SeverSectionLabel(text = "Details")
                    Spacer(modifier = Modifier.height(10.dp))
                    SeverTextField(
                        value = title,
                        onValueChange = { if (it.length <= 40) title = it },
                        placeholder = "Directive title (e.g. Read 30 pages)"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (!showNoteField) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showNoteField = true }
                                .padding(vertical = 4.dp, horizontal = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Add, null, tint = SeverAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Add note",
                                style = MaterialTheme.typography.labelMedium,
                                color = SeverAccent
                            )
                        }
                    } else {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Note",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SeverTextSecondary
                                )
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Remove note",
                                    tint = SeverTextTertiary,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { showNoteField = false; note = "" }
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            SeverTextField(
                                value = note,
                                onValueChange = { if (it.length <= 120) note = it },
                                placeholder = "Optional details (120 char max)"
                            )
                        }
                    }
                }
            }

            item {
                Column {
                    SeverSectionLabel(text = "Category")
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        directiveClasses.forEach { dc ->
                            ClassItem(
                                name = dc.directiveClass.displayLabel,
                                icon = dc.icon,
                                isSelected = selectedClass == dc.directiveClass,
                                onClick = {
                                    selectedClass = dc.directiveClass
                                    threatLevel = dc.directiveClass.suggestedThreat
                                }
                            )
                        }
                    }
                }
            }

            item {
                Column {
                    SeverSectionLabel(text = "Timeline")
                    Spacer(modifier = Modifier.height(10.dp))
                    StartToggle(immediately = startImmediately, onToggle = { startImmediately = it })

                    AnimatedVisibility(visible = !startImmediately) {
                        Column {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Start date & time",
                                style = MaterialTheme.typography.labelSmall,
                                color = SeverTextSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            TripleWheelPicker(
                                items1 = availableStartMonths, selected1 = selectedStartMonth, onSelected1 = { selectedStartMonth = it },
                                items2 = availableStartDays, selected2 = selectedStartDay, onSelected2 = { selectedStartDay = it },
                                items3 = availableStartTimes, selected3 = selectedStartTime, onSelected3 = { selectedStartTime = it },
                                isInfinite = false
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Deadline",
                        style = MaterialTheme.typography.labelSmall,
                        color = SeverTextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TripleWheelPicker(
                        items1 = monthList, selected1 = selectedMonth, onSelected1 = { selectedMonth = it },
                        items2 = availableDeadlineDays, selected2 = selectedDay, onSelected2 = { selectedDay = it },
                        items3 = availableDeadlineYears, selected3 = selectedYear, onSelected3 = onYearSelected,
                        isInfinite = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = deadlineNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = SeverTextTertiary
                    )
                }
            }

            item {
                Column {
                    SeverSectionLabel(text = "Threat level")
                    Spacer(modifier = Modifier.height(10.dp))
                    ThreatLevelSelector(
                        selectedLevel = threatLevel,
                        onLevelSelected = { threatLevel = it }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = SeverSurface,
                        border = BorderStroke(1.dp, SeverBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Failure consequences",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = SeverTextSecondary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            consequences.forEach { ConsequenceItem(it, threatLevel) }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        if (isSubmitting || title.isBlank()) return@Button
                        isSubmitting = true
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
                            title.trim(),
                            note.trim(),
                            selectedClass,
                            threatLevel,
                            startDateTime,
                            deadlineDateTime
                        )
                        onNavigateBack()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SeverAccent,
                        contentColor = SeverDark,
                        disabledContainerColor = SeverSurfaceElevated,
                        disabledContentColor = SeverTextTertiary
                    ),
                    enabled = title.isNotBlank() && !isSubmitting
                ) {
                    Text(
                        text = "Issue directive",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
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

data class DirectiveClassItem(val directiveClass: DirectiveClass, val icon: ImageVector)

@Composable
private fun SeverTextField(value: String, onValueChange: (String) -> Unit, placeholder: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = SeverTextTertiary
            )
        },
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = SeverTextPrimary),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = SeverSurface,
            unfocusedContainerColor = SeverSurface,
            focusedBorderColor = SeverAccent.copy(alpha = 0.6f),
            unfocusedBorderColor = SeverBorder,
            cursorColor = SeverAccent,
            focusedTextColor = SeverTextPrimary,
            unfocusedTextColor = SeverTextPrimary
        ),
        shape = RoundedCornerShape(14.dp),
        singleLine = true
    )
}

@Composable
private fun ClassItem(
    name: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) SeverAccentMuted else SeverSurface,
        border = BorderStroke(1.dp, if (isSelected) SeverAccent.copy(alpha = 0.5f) else SeverBorder)
    ) {
        Column(
            modifier = Modifier
                .width(86.dp)
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = name,
                tint = if (isSelected) SeverAccent else SeverTextSecondary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = if (isSelected) SeverAccent else SeverTextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun StartToggle(immediately: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SeverSurface)
            .border(1.dp, SeverBorder, RoundedCornerShape(12.dp))
            .padding(4.dp)
    ) {
        listOf(true to "Start now", false to "Schedule").forEach { (value, label) ->
            val selected = immediately == value
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (selected) SeverSurfaceElevated else Color.Transparent)
                    .clickable { onToggle(value) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = if (selected) SeverTextPrimary else SeverTextTertiary
                )
            }
        }
    }
}

@Composable
private fun ThreatLevelSelector(
    selectedLevel: ThreatLevel,
    onLevelSelected: (ThreatLevel) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ThreatLevel.entries.forEach { level ->
            val isSelected = selectedLevel == level
            val (activeColor, activeBg) = when (level) {
                ThreatLevel.LOW -> SeverTextPrimary to SeverSurfaceElevated
                ThreatLevel.ELEVATED -> SeverAccent to SeverAccentMuted
                ThreatLevel.SEVERE -> SeverAmber to SeverAmberMuted
                ThreatLevel.CRITICAL -> SeverWarning to SeverWarningMuted
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) activeBg else SeverSurface)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) activeColor.copy(alpha = 0.55f) else SeverBorder,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { onLevelSelected(level) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = level.displayLabel.lowercase().replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = if (isSelected) activeColor else SeverTextSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ConsequenceItem(text: String, level: ThreatLevel) {
    val dotColor = when (level) {
        ThreatLevel.CRITICAL -> SeverWarning
        ThreatLevel.SEVERE -> SeverAmber
        else -> SeverAccent
    }
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = SeverTextSecondary
        )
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

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(SeverSurface)
            .border(1.dp, SeverBorder, RoundedCornerShape(16.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .height(40.dp)
                .align(Alignment.Center)
                .clip(RoundedCornerShape(10.dp))
                .background(SeverAccentMuted)
                .border(1.dp, SeverAccent.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
        )
        Row(modifier = Modifier.fillMaxSize()) {
            WheelPicker(items = items1, selectedValue = selected1, modifier = Modifier.weight(1f), onItemSelected = onSelected1, isInfinite = isInfinite)
            WheelPicker(items = items2, selectedValue = selected2, modifier = Modifier.weight(1f), onItemSelected = onSelected2, isInfinite = isInfinite)
            WheelPicker(items = items3, selectedValue = selected3, modifier = Modifier.weight(1f), onItemSelected = onSelected3, isInfinite = isInfinite)
        }
    }
}

@Composable
fun WheelPicker(
    items: List<String>,
    selectedValue: String,
    modifier: Modifier = Modifier,
    onItemSelected: (String) -> Unit,
    isInfinite: Boolean = false
) {
    com.thevercet.sever.ui.components.SeverWheelPicker(
        items = items,
        selectedValue = selectedValue,
        modifier = modifier,
        onItemSelected = onItemSelected,
        isInfinite = isInfinite
    )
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

package com.thevercet.sever.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.thevercet.sever.data.local.DailyReport
import com.thevercet.sever.data.local.DailyReportOutcome
import com.thevercet.sever.data.local.Directive
import com.thevercet.sever.data.local.DirectiveClass
import com.thevercet.sever.data.local.DirectiveStatus
import com.thevercet.sever.data.local.ThreatLevel
import com.thevercet.sever.ui.components.SeverSectionLabel
import com.thevercet.sever.ui.components.SeverStatusPill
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
import com.thevercet.sever.util.DateUtils
import kotlinx.coroutines.delay

@Composable
fun BriefingRoomScreen(
    directiveId: Int,
    onNavigateBack: () -> Unit,
    onNavigateToDailyReport: (Int) -> Unit,
    viewModel: DirectiveViewModel = hiltViewModel()
) {
    val directives by viewModel.allDirectives.collectAsStateWithLifecycle()
    val allReports by viewModel.allReports.collectAsStateWithLifecycle()
    val currentCycleDay by viewModel.currentCycleDay.collectAsStateWithLifecycle()
    val directive = remember(directives, directiveId) {
        directives.find { it.id == directiveId }
    }
    val directiveReports = remember(allReports, directiveId) {
        allReports.filter { it.directiveId == directiveId }.sortedBy { it.cycleDate }
    }
    val judgeMessageFlow = remember(directiveId) {
        viewModel.observeJudgeMessageForDirective(directiveId)
    }
    val judgeMessage by judgeMessageFlow.collectAsStateWithLifecycle(initialValue = null)

    if (directive == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SeverBackground)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Directive not found",
                    style = MaterialTheme.typography.titleMedium,
                    color = SeverTextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "This directive may have been deleted or is no longer available.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SeverTextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                TextButton(onClick = onNavigateBack) {
                    Text(
                        text = "Go back",
                        color = SeverAccent,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
        return
    }

    BriefingRoomContent(
        directive = directive,
        reports = directiveReports,
        todayCycleDay = currentCycleDay,
        judgeMessage = judgeMessage,
        onNavigateBack = onNavigateBack,
        onNavigateToDailyReport = { onNavigateToDailyReport(directiveId) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BriefingRoomContent(
    directive: Directive,
    reports: List<DailyReport> = emptyList(),
    todayCycleDay: Long = DateUtils.localDayIndex(),
    judgeMessage: String? = null,
    onNavigateBack: () -> Unit,
    onNavigateToDailyReport: () -> Unit = {}
) {
    val (statusColor, statusContainer, statusLabel) = when (directive.status) {
        DirectiveStatus.ACTIVE -> Triple(SeverAccent, SeverAccentMuted, "Active")
        DirectiveStatus.PENDING -> Triple(SeverAmber, SeverAmberMuted, "Pending")
        DirectiveStatus.FAILED -> Triple(SeverWarning, SeverWarningMuted, "Failed")
        DirectiveStatus.COMPLETED -> Triple(SeverAccent, SeverAccentMuted, "Completed")
    }
    val reportedToday = directive.lastReportDay == todayCycleDay ||
        reports.any { it.cycleDate == todayCycleDay && it.result != DailyReportOutcome.MISSED }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    val displayId = directive.id.toString().padStart(2, '0')
                    Text(
                        text = "Directive #$displayId",
                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                        color = SeverTextSecondary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = SeverTextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = SeverBackground)
            )
        },
        containerColor = SeverBackground,
        bottomBar = {
            if (directive.status == DirectiveStatus.ACTIVE) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SeverBackground)
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                        .navigationBarsPadding()
                ) {
                    Button(
                        onClick = onNavigateToDailyReport,
                        enabled = !reportedToday,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SeverAccent,
                            contentColor = SeverDark,
                            disabledContainerColor = SeverSurfaceElevated,
                            disabledContentColor = SeverTextTertiary
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (reportedToday) "Report submitted today" else "Submit daily report",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SeverStatusPill(
                    label = statusLabel,
                    dotColor = statusColor,
                    containerColor = statusContainer
                )
                Surface(
                    shape = CircleShape,
                    color = SeverSurface,
                    border = BorderStroke(1.dp, SeverBorder)
                ) {
                    Text(
                        text = directive.directiveClass.displayLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = SeverTextSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = directive.title,
                style = MaterialTheme.typography.headlineLarge,
                color = SeverTextPrimary,
                textAlign = TextAlign.Center
            )

            if (directive.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = directive.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SeverTextSecondary,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            TimeRemainingDisplay(directive, statusColor)

            Spacer(modifier = Modifier.height(14.dp))

            val streakValue = if (directive.status == DirectiveStatus.PENDING) "0" else directive.currentDayStreak.toString()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StreakCard(
                    label = "Day streak",
                    value = streakValue,
                    accentColor = statusColor,
                    modifier = Modifier.weight(1f)
                )
                StreakCard(
                    label = "Week streak",
                    value = directive.currentWeekStreak.toString(),
                    accentColor = statusColor,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (!judgeMessage.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SeverSurface,
                    border = BorderStroke(1.dp, SeverBorder)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                        SeverSectionLabel(text = "The Judge")
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "“$judgeMessage”",
                            style = MaterialTheme.typography.bodySmall,
                            color = SeverTextSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SeverSurface,
                border = BorderStroke(1.dp, SeverBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SeverSectionLabel(text = "Performance log")
                        Text(
                            text = "Last 30 cycles",
                            style = MaterialTheme.typography.labelSmall,
                            color = SeverTextTertiary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Oldest (top-left) to newest (bottom-right)",
                        style = MaterialTheme.typography.bodySmall,
                        color = SeverTextTertiary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    PerformanceGrid(
                        status = directive.status,
                        performanceLog = directive.performanceLog,
                        reports = reports
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun TimeRemainingDisplay(directive: Directive, statusColor: Color) {
    val isPending = directive.status == DirectiveStatus.PENDING
    val targetTime = if (isPending) directive.startTime else directive.deadline
    val labelText = if (isPending) "Starts in" else "Time remaining"

    var currentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val diff = (targetTime - currentTime).coerceAtLeast(0L)
    val days = diff / (1000L * 60 * 60 * 24)
    val hours = (diff / (1000L * 60 * 60)) % 24
    val minutes = (diff / (1000L * 60)) % 60
    val seconds = (diff / 1000L) % 60

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SeverSurface,
        border = BorderStroke(1.dp, SeverBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SeverSectionLabel(text = labelText)
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TimeUnitText(days.toString().padStart(2, '0'), "d", statusColor)
                TimeUnitText(hours.toString().padStart(2, '0'), "h", statusColor)
                TimeUnitText(minutes.toString().padStart(2, '0'), "m", statusColor)
                TimeUnitText(seconds.toString().padStart(2, '0'), "s", statusColor)
            }
        }
    }
}

@Composable
fun TimeUnitText(value: String, label: String, color: Color) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.Bold
            ),
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SeverTextTertiary,
            modifier = Modifier.padding(bottom = 3.dp, start = 1.dp)
        )
    }
}

@Composable
fun StreakCard(label: String, value: String, accentColor: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = SeverSurface,
        border = BorderStroke(1.dp, SeverBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 18.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFeatureSettings = "tnum",
                    fontSize = 30.sp
                ),
                color = SeverTextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = accentColor
            )
        }
    }
}

@Composable
fun PerformanceGrid(
    status: DirectiveStatus,
    performanceLog: List<Boolean>,
    reports: List<DailyReport> = emptyList()
) {
    if (status == DirectiveStatus.PENDING) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SeverSurfaceElevated),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Available once directive starts",
                style = MaterialTheme.typography.bodySmall,
                color = SeverTextTertiary
            )
        }
        return
    }

    val outcomes: List<DailyReportOutcome> = if (reports.isNotEmpty()) {
        reports.sortedBy { it.cycleDate }.takeLast(30).map { it.result }
    } else {
        performanceLog.takeLast(30).map {
            if (it) DailyReportOutcome.SUCCESS else DailyReportOutcome.FAILURE
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (row in 0 until 5) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                for (col in 0 until 7) {
                    val index = row * 7 + col
                    if (index < 30) {
                        val itemOutcome = outcomes.getOrNull(index)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.12f)
                                .clip(RoundedCornerShape(7.dp))
                                .background(
                                    when (itemOutcome) {
                                        DailyReportOutcome.SUCCESS -> SeverAccentMuted
                                        DailyReportOutcome.FAILURE -> SeverWarningMuted
                                        DailyReportOutcome.MISSED -> SeverAmberMuted
                                        null -> SeverSurfaceElevated.copy(alpha = 0.7f)
                                    }
                                )
                                .then(
                                    when (itemOutcome) {
                                        DailyReportOutcome.SUCCESS ->
                                            Modifier.border(1.dp, SeverAccent.copy(alpha = 0.55f), RoundedCornerShape(7.dp))
                                        DailyReportOutcome.FAILURE ->
                                            Modifier.border(1.dp, SeverWarning.copy(alpha = 0.5f), RoundedCornerShape(7.dp))
                                        DailyReportOutcome.MISSED ->
                                            Modifier.border(1.dp, SeverAmber.copy(alpha = 0.45f), RoundedCornerShape(7.dp))
                                        else -> Modifier
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            when (itemOutcome) {
                                DailyReportOutcome.SUCCESS ->
                                    Icon(Icons.Default.Check, null, tint = SeverAccent, modifier = Modifier.size(14.dp))
                                DailyReportOutcome.FAILURE ->
                                    Icon(Icons.Default.Close, null, tint = SeverWarning, modifier = Modifier.size(14.dp))
                                DailyReportOutcome.MISSED ->
                                    Text("—", color = SeverAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                null -> Unit
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendItem(color = SeverAccent, label = "Success")
            LegendItem(color = SeverWarning, label = "Failed")
            LegendItem(color = SeverAmber, label = "Missed")
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SeverTextSecondary
        )
    }
}

@Preview
@Composable
fun BriefingRoomPreview() {
    val now = System.currentTimeMillis()
    val sample = Directive(
        id = 4,
        title = "Reading Protocol",
        description = "Read 30 pages of non-fiction with devices powered down.",
        directiveClass = DirectiveClass.MENTAL,
        threatLevel = ThreatLevel.SEVERE,
        createdAt = now,
        startTime = now,
        deadline = now + 3600000 * 4 + 240000 + 4000,
        status = DirectiveStatus.ACTIVE,
        currentDayStreak = 5,
        currentWeekStreak = 1
    )
    SeverTheme {
        BriefingRoomContent(
            directive = sample,
            reports = listOf(
                DailyReport(1, 4, 1, now, DailyReportOutcome.SUCCESS),
                DailyReport(2, 4, 2, now, DailyReportOutcome.SUCCESS),
                DailyReport(3, 4, 3, now, DailyReportOutcome.MISSED),
                DailyReport(4, 4, 4, now, DailyReportOutcome.FAILURE),
                DailyReport(5, 4, 5, now, DailyReportOutcome.SUCCESS)
            ),
            onNavigateBack = {}
        )
    }
}

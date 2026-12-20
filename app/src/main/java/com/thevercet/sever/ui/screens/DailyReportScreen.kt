package com.thevercet.sever.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.thevercet.sever.data.local.Directive
import com.thevercet.sever.data.local.DirectiveClass
import com.thevercet.sever.data.local.DirectiveStatus
import com.thevercet.sever.data.local.ThreatLevel
import com.thevercet.sever.ui.components.SeverSectionLabel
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
import com.thevercet.sever.ui.theme.SeverWarning
import com.thevercet.sever.ui.theme.SeverWarningMuted
import com.thevercet.sever.ui.viewmodel.DirectiveViewModel
import com.thevercet.sever.util.DateUtils

@Composable
fun DailyReportScreen(
    directiveId: Int,
    onNavigateBack: () -> Unit,
    viewModel: DirectiveViewModel = hiltViewModel()
) {
    val directives by viewModel.allDirectives.collectAsStateWithLifecycle()
    val currentCycleDay by viewModel.currentCycleDay.collectAsStateWithLifecycle()
    val lastReportVerdict by viewModel.lastReportVerdict.collectAsStateWithLifecycle()
    val directive = remember(directives, directiveId) {
        directives.find { it.id == directiveId }
    }

    val activeVerdict = lastReportVerdict?.takeIf { it.directiveId == directiveId }

    DailyReportContent(
        directive = directive,
        verdictText = activeVerdict?.text,
        verdictIsFailure = activeVerdict?.eventType == com.thevercet.sever.judge.data.JudgeEventType.REPORT_FAILURE ||
            activeVerdict?.eventType == com.thevercet.sever.judge.data.JudgeEventType.STREAK_BROKEN ||
            activeVerdict?.eventType == com.thevercet.sever.judge.data.JudgeEventType.REPEATED_FAILURE,
        onNavigateBack = {
            viewModel.clearLastReportVerdict()
            onNavigateBack()
        },
        onSubmitReport = { success ->
            viewModel.submitDailyReport(directiveId, success) { ok ->
                if (!ok) {
                    viewModel.clearLastReportVerdict()
                }
            }
        },
        todayReportIndex = currentCycleDay
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyReportContent(
    directive: Directive?,
    onNavigateBack: () -> Unit,
    onSubmitReport: (Boolean) -> Unit,
    todayReportIndex: Long = DateUtils.localDayIndex(),
    verdictText: String? = null,
    verdictIsFailure: Boolean = false
) {
    var reportSuccess by remember { mutableStateOf<Boolean?>(null) }

    if (directive == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SeverBackground),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = SeverAccent)
        }
        return
    }

    val now = System.currentTimeMillis()
    val alreadyReportedToday = directive.lastReportDay == todayReportIndex
    val isReportable = directive.status == DirectiveStatus.ACTIVE &&
        !alreadyReportedToday &&
        now <= directive.deadline

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Daily report",
                            style = MaterialTheme.typography.titleMedium,
                            color = SeverTextPrimary
                        )
                        Text(
                            text = "Cycle compliance check-in",
                            style = MaterialTheme.typography.labelSmall,
                            color = SeverTextTertiary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = SeverTextPrimary)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = SeverBackground)
            )
        },
        containerColor = SeverBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = SeverSurface,
                border = BorderStroke(1.dp, SeverBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val displayId = directive.id.toString().padStart(2, '0')
                    Text(
                        text = "Directive #$displayId · ${directive.directiveClass.displayLabel}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = SeverAccent
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = directive.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = SeverTextPrimary,
                        textAlign = TextAlign.Center
                    )
                    if (directive.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = directive.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = SeverTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            if (!verdictText.isNullOrBlank()) {
                val accent = if (verdictIsFailure) SeverWarning else SeverAccent
                val container = if (verdictIsFailure) SeverWarningMuted else SeverAccentMuted
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = container,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "The Judge",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = accent
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "“$verdictText”",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SeverTextPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else if (isReportable) {
                Text(
                    text = "Did you honour this directive today?",
                    style = MaterialTheme.typography.titleSmall,
                    color = SeverTextPrimary
                )
                Spacer(modifier = Modifier.height(16.dp))
                ReportOptionButton(
                    text = "Confirmed — completed today",
                    icon = Icons.Default.CheckCircle,
                    isSelected = reportSuccess == true,
                    accentColor = SeverAccent,
                    containerTint = SeverAccentMuted,
                    onClick = { reportSuccess = true }
                )
                Spacer(modifier = Modifier.height(12.dp))
                ReportOptionButton(
                    text = "Failed — did not complete",
                    icon = Icons.Outlined.Cancel,
                    isSelected = reportSuccess == false,
                    accentColor = SeverWarning,
                    containerTint = SeverWarningMuted,
                    onClick = { reportSuccess = false }
                )
            } else {
                val unavailableMessage = when {
                    alreadyReportedToday -> "Today's report has already been submitted."
                    directive.status != DirectiveStatus.ACTIVE ->
                        "Reporting is unavailable because this directive is ${directive.status.name.lowercase()}."
                    else -> "Reporting is unavailable because the deadline has passed."
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SeverWarningMuted,
                    border = BorderStroke(1.dp, SeverWarning.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = unavailableMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SeverWarning,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SeverSurface,
                border = BorderStroke(1.dp, SeverBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SeverSectionLabel(text = "Streak impact")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${directive.currentDayStreak}d",
                            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                            color = SeverTextTertiary
                        )
                        Text(
                            text = "  →  ",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SeverTextTertiary
                        )
                        when (reportSuccess) {
                            null -> Text(
                                text = "?",
                                style = MaterialTheme.typography.titleMedium,
                                color = SeverTextTertiary
                            )
                            true -> Text(
                                text = "${directive.currentDayStreak + 1}d",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFeatureSettings = "tnum",
                                    fontWeight = FontWeight.Bold
                                ),
                                color = SeverAccent
                            )
                            false -> Text(
                                text = "Reset to 0",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = SeverWarning
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (!verdictText.isNullOrBlank()) {
                Button(
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (verdictIsFailure) SeverWarning else SeverAccent,
                        contentColor = SeverDark
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "Done",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            } else {
                Button(
                    onClick = {
                        if (isReportable) {
                            reportSuccess?.let { onSubmitReport(it) }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (reportSuccess == false) SeverWarning else SeverAccent,
                        contentColor = SeverDark,
                        disabledContainerColor = SeverSurfaceElevated,
                        disabledContentColor = SeverTextTertiary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    enabled = isReportable && reportSuccess != null
                ) {
                    Text(
                        text = "Submit report",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Submissions are final for this cycle.",
                style = MaterialTheme.typography.bodySmall,
                color = SeverTextTertiary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun ReportOptionButton(
    text: String,
    icon: ImageVector,
    isSelected: Boolean,
    accentColor: Color,
    containerTint: Color,
    onClick: () -> Unit
) {
    val bg = if (isSelected) containerTint else SeverSurface
    val borderColor = if (isSelected) accentColor.copy(alpha = 0.65f) else SeverBorder

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (isSelected) accentColor.copy(alpha = 0.2f) else SeverSurfaceElevated),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) accentColor else SeverTextTertiary,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (isSelected) accentColor else SeverTextPrimary
        )
    }
}

@Preview
@Composable
fun DailyReportScreenPreview() {
    val sampleDirective = Directive(
        id = 4,
        title = "Reading Protocol",
        description = "Read 30 pages of non-fiction with devices powered down.",
        directiveClass = DirectiveClass.MENTAL,
        threatLevel = ThreatLevel.SEVERE,
        deadline = System.currentTimeMillis() + 3600000 * 4,
        status = DirectiveStatus.ACTIVE,
        createdAt = System.currentTimeMillis(),
        startTime = System.currentTimeMillis(),
        currentDayStreak = 5
    )
    SeverTheme {
        DailyReportContent(
            directive = sampleDirective,
            onNavigateBack = {},
            onSubmitReport = {}
        )
    }
}

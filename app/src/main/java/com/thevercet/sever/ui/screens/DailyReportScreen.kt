package com.thevercet.sever.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.thevercet.sever.data.local.Directive
import com.thevercet.sever.data.local.DirectiveClass
import com.thevercet.sever.data.local.DirectiveStatus
import com.thevercet.sever.data.local.ThreatLevel
import com.thevercet.sever.ui.theme.*
import com.thevercet.sever.ui.viewmodel.DirectiveViewModel
import com.thevercet.sever.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyReportScreen(
    directiveId: Int,
    onNavigateBack: () -> Unit,
    viewModel: DirectiveViewModel = hiltViewModel()
) {
    val directives by viewModel.allDirectives.collectAsStateWithLifecycle()
    val directive = remember(directives, directiveId) {
        directives.find { it.id == directiveId }
    }

    DailyReportContent(
        directive = directive,
        onNavigateBack = onNavigateBack,
        onSubmitReport = { success ->
            viewModel.submitDailyReport(directiveId, success) { ok ->
                if (ok) onNavigateBack()
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyReportContent(
    directive: Directive?,
    onNavigateBack: () -> Unit,
    onSubmitReport: (Boolean) -> Unit,
    todayReportIndex: Long = DateUtils.localDayIndex()
) {
    var reportSuccess by remember { mutableStateOf<Boolean?>(null) }

    if (directive == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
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
                            "DAILY REPORT",
                            fontFamily = JetbrainsMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            letterSpacing = 2.sp,
                            color = Color.White
                        )
                        Text(
                            "END-OF-DAY COMPLIANCE CONFIRMATION",
                            fontFamily = JetbrainsMono,
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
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
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Directive Info Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SeverAccent.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .background(SeverSurface.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                    .padding(24.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    val displayId = directive.id.toString().padStart(2, '0')
                    Text(
                        "DIRECTIVE #$displayId",
                        color = SeverAccent,
                        fontFamily = JetbrainsMono,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = directive.title.uppercase(),
                        color = Color.White,
                        fontFamily = JetbrainsMono,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = directive.description,
                        color = Color.Gray,
                        fontFamily = JetbrainsMono,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            if (isReportable) {
                Text(
                    "DID YOU HONOUR THIS DIRECTIVE TODAY?",
                    color = Color.Gray,
                    fontFamily = JetbrainsMono,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Selection Buttons
                ReportOptionButton(
                    text = "CONFIRM - DIRECTIVE HONOURED",
                    isSelected = reportSuccess == true,
                    selectedColor = SeverAccent,
                    onClick = { reportSuccess = true }
                )

                Spacer(modifier = Modifier.height(16.dp))

                ReportOptionButton(
                    text = "REPORT FAILURE",
                    isSelected = reportSuccess == false,
                    selectedColor = SeverWarning,
                    onClick = { reportSuccess = false }
                )
            } else {
                val unavailableMessage = when {
                    alreadyReportedToday -> "TODAY'S REPORT HAS ALREADY BEEN SUBMITTED"
                    directive.status != DirectiveStatus.ACTIVE ->
                        "REPORT UNAVAILABLE: DIRECTIVE IS ${directive.status.name}"
                    else -> "REPORT UNAVAILABLE: DEADLINE HAS PASSED"
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SeverWarning.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .background(SeverWarning.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        unavailableMessage,
                        color = SeverWarning,
                        fontFamily = JetbrainsMono,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
            HorizontalDivider(color = Color.Gray.copy(alpha = 0.2f), thickness = 1.dp)
            Spacer(modifier = Modifier.height(24.dp))

            // Streak Impact Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "STREAK IMPACT",
                    color = Color.White,
                    fontFamily = JetbrainsMono,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${directive.currentDayStreak} DAYS",
                        color = Color.Gray,
                        fontFamily = JetbrainsMono,
                        fontSize = 14.sp,
                        textDecoration = TextDecoration.LineThrough
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "→",
                        color = Color.White,
                        fontSize = 20.sp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    when (reportSuccess) {
                        null -> {
                            Text("?", color = Color.Gray, fontFamily = JetbrainsMono, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        true -> {
                            Text(
                                "${directive.currentDayStreak + 1} DAYS",
                                color = SeverAccent,
                                fontFamily = JetbrainsMono,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        false -> {
                            Text(
                                "STREAK RESET",
                                color = SeverWarning,
                                fontFamily = JetbrainsMono,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Submit Button
            Button(
                onClick = {
                    if (isReportable) {
                        reportSuccess?.let { success ->
                            onSubmitReport(success)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (reportSuccess == true) SeverAccent else if (reportSuccess == false) SeverWarning else SeverAccent.copy(alpha = 0.5f),
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(4.dp),
                enabled = isReportable && reportSuccess != null
            ) {
                Text(
                    "SUBMIT REPORT",
                    fontFamily = JetbrainsMono,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "SUBMISSION IS FINAL. FALSE REPORTING\nVOIDS STREAK INTEGRITY.",
                color = Color.Gray,
                fontFamily = JetbrainsMono,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ReportOptionButton(
    text: String,
    isSelected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(if (isSelected) selectedColor else Color.Transparent, RoundedCornerShape(4.dp))
            .border(1.dp, if (isSelected) selectedColor else selectedColor.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (isSelected) Color.Black else selectedColor,
            fontFamily = JetbrainsMono,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview
@Composable
fun DailyReportScreenPreview() {
    val sampleDirective = Directive(
        id = 4,
        title = "Reading Protocol",
        description = "Read 30 pages of non-fiction. No interruptions. Digital devices powered down.",
        directiveClass = DirectiveClass.COGNITIVE,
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

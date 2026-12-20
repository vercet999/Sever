package com.thevercet.sever.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.thevercet.sever.data.local.Directive
import com.thevercet.sever.data.local.DirectiveClass
import com.thevercet.sever.data.local.DirectiveStatus
import com.thevercet.sever.data.local.ThreatLevel
import com.thevercet.sever.domain.model.JudgementMode
import com.thevercet.sever.ui.components.SeverIconBadge
import com.thevercet.sever.ui.components.SeverSectionLabel
import com.thevercet.sever.ui.theme.SeverAccent
import com.thevercet.sever.ui.theme.SeverAccentMuted
import com.thevercet.sever.ui.theme.SeverAmber
import com.thevercet.sever.ui.theme.SeverAmberMuted
import com.thevercet.sever.ui.theme.SeverBackground
import com.thevercet.sever.ui.theme.SeverBorder
import com.thevercet.sever.ui.theme.SeverSurface
import com.thevercet.sever.ui.theme.SeverSurfaceElevated
import com.thevercet.sever.ui.theme.SeverTextPrimary
import com.thevercet.sever.ui.theme.SeverTextSecondary
import com.thevercet.sever.ui.theme.SeverTextTertiary
import com.thevercet.sever.ui.theme.SeverTheme
import com.thevercet.sever.ui.theme.SeverWarning
import com.thevercet.sever.ui.theme.SeverWarningMuted
import com.thevercet.sever.ui.viewmodel.DirectiveViewModel
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

@Composable
fun DirectivesScreen(
    onNavigateToNewOrder: () -> Unit,
    onNavigateToBriefing: (Int) -> Unit,
    viewModel: DirectiveViewModel = hiltViewModel()
) {
    val directives by viewModel.allDirectives.collectAsStateWithLifecycle()
    val disciplineScore by viewModel.disciplineScore.collectAsStateWithLifecycle()
    val judgementMode by viewModel.judgementMode.collectAsStateWithLifecycle()
    val judgeFooterMessage by viewModel.judgeFooterMessage.collectAsStateWithLifecycle()
    val pendingDeletionDirective by viewModel.pendingDeletionDirective.collectAsStateWithLifecycle()

    DirectivesScreenContent(
        directives = directives,
        pendingDeletionDirective = pendingDeletionDirective,
        onNavigateToNewOrder = onNavigateToNewOrder,
        onNavigateToBriefing = onNavigateToBriefing,
        onRequestDeleteDirective = { directive -> viewModel.requestDeleteDirective(directive) },
        onUndoDeleteDirective = { viewModel.undoDeleteDirective() },
        disciplineScore = disciplineScore,
        judgementMode = judgementMode,
        judgeMessage = judgeFooterMessage
    )
}

@Composable
fun DirectiveItem(directive: Directive, modifier: Modifier = Modifier) {
    val (accentColor, containerTint) = when (directive.status) {
        DirectiveStatus.ACTIVE -> SeverAccent to SeverAccentMuted
        DirectiveStatus.PENDING -> SeverAmber to SeverAmberMuted
        DirectiveStatus.FAILED -> SeverWarning to SeverWarningMuted
        DirectiveStatus.COMPLETED -> SeverAccent to SeverAccentMuted
    }

    val icon = when (directive.directiveClass) {
        DirectiveClass.PHYSICAL -> Icons.AutoMirrored.Filled.DirectionsRun
        DirectiveClass.MENTAL -> Icons.Default.Psychology
        DirectiveClass.PROFESSIONAL -> Icons.Default.Work
        DirectiveClass.FINANCIAL -> Icons.Default.Payments
        DirectiveClass.SOCIAL -> Icons.Default.Groups
        DirectiveClass.RESTRICTION -> Icons.Default.Block
    }

    val currentTime = System.currentTimeMillis()
    val startDateTime = directive.startTime
    val isAfterStart = currentTime >= startDateTime
    val timeLeft = (directive.deadline - currentTime).coerceAtLeast(0)
    val totalDuration = (directive.deadline - startDateTime).coerceAtLeast(1)

    val progress = if (directive.status == DirectiveStatus.ACTIVE ||
        (directive.status == DirectiveStatus.PENDING && isAfterStart)
    ) {
        (1f - (timeLeft.toFloat() / totalDuration.toFloat())).coerceIn(0f, 1f)
    } else if (directive.status == DirectiveStatus.COMPLETED) {
        1f
    } else {
        0f
    }

    val (statusText, label) = when {
        directive.status == DirectiveStatus.COMPLETED -> "Done" to "Completed"
        directive.status == DirectiveStatus.FAILED -> "Failed" to "Archived"
        directive.status == DirectiveStatus.PENDING && !isAfterStart -> {
            val daysToStart = TimeUnit.MILLISECONDS.toDays(startDateTime - currentTime)
            if (daysToStart > 0) "${daysToStart}d" to "Starts in" else "Soon" to "Pending"
        }
        else -> {
            val daysLeft = TimeUnit.MILLISECONDS.toDays(timeLeft)
            if (daysLeft > 0) "${daysLeft}d" to "Remaining" else {
                val hoursLeft = TimeUnit.MILLISECONDS.toHours(timeLeft)
                "${hoursLeft}h" to "Remaining"
            }
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = SeverSurface,
        border = BorderStroke(1.dp, SeverBorder)
    ) {
        Column {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SeverIconBadge(
                    icon = icon,
                    tint = accentColor,
                    containerColor = containerTint,
                    size = 44.dp,
                    iconSize = 20.dp
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = directive.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = SeverTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = directive.directiveClass.displayLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = SeverTextSecondary
                        )
                        Box(
                            modifier = Modifier
                                .size(3.dp)
                                .clip(CircleShape)
                                .background(SeverTextTertiary)
                        )
                        Text(
                            text = directive.threatLevel.displayLabel.lowercase()
                                .replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelSmall,
                            color = when (directive.threatLevel) {
                                ThreatLevel.CRITICAL -> SeverWarning
                                ThreatLevel.SEVERE -> SeverAmber
                                else -> SeverTextTertiary
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFeatureSettings = "tnum",
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (directive.status == DirectiveStatus.FAILED) SeverWarning else accentColor
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = SeverTextTertiary
                    )
                }
            }
            if (directive.status == DirectiveStatus.ACTIVE || directive.status == DirectiveStatus.COMPLETED) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = accentColor,
                    trackColor = SeverSurfaceElevated
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirectivesScreenContent(
    directives: List<Directive>,
    pendingDeletionDirective: Directive?,
    onNavigateToNewOrder: () -> Unit,
    onNavigateToBriefing: (Int) -> Unit,
    onRequestDeleteDirective: (Directive) -> Unit,
    onUndoDeleteDirective: () -> Unit,
    disciplineScore: Int,
    judgementMode: JudgementMode = JudgementMode.RUTHLESS,
    judgeMessage: String = if (judgementMode == JudgementMode.RUTHLESS) {
        "Discipline verified."
    } else {
        "Consistency builds discipline. Keep going."
    }
) {
    var selectedFilter by remember { mutableStateOf<DirectiveStatus?>(null) }

    val tabs = listOf(
        "All" to null,
        "Active" to DirectiveStatus.ACTIVE,
        "Pending" to DirectiveStatus.PENDING,
        "Completed" to DirectiveStatus.COMPLETED,
        "Failed" to DirectiveStatus.FAILED
    )

    val filteredDirectives = remember(directives, selectedFilter, pendingDeletionDirective) {
        val baseList = if (selectedFilter == null) directives
        else directives.filter { it.status == selectedFilter }
        if (pendingDeletionDirective != null) {
            baseList.filter { it.id != pendingDeletionDirective.id }
        } else {
            baseList
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Directives",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SeverTextPrimary
                    )
                },
                actions = {
                    FilledTonalIconButton(
                        onClick = onNavigateToNewOrder,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = SeverAccentMuted,
                            contentColor = SeverAccent
                        ),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "New directive")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SeverBackground)
            )
        },
        containerColor = SeverBackground
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEach { (title, status) ->
                        val isSelected = selectedFilter == status
                        val chipColor = if (isSelected) SeverAccentMuted else SeverSurface
                        val borderColor = if (isSelected) SeverAccent.copy(alpha = 0.4f) else SeverBorder
                        val textColor = if (isSelected) SeverAccent else SeverTextSecondary

                        Surface(
                            onClick = { selectedFilter = status },
                            shape = CircleShape,
                            color = chipColor,
                            border = BorderStroke(1.dp, borderColor)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = textColor,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 216.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (filteredDirectives.isEmpty()) {
                        item {
                            DirectiveEmptyState(
                                filter = selectedFilter,
                                onNavigateToNewOrder = onNavigateToNewOrder
                            )
                        }
                    } else {
                        items(filteredDirectives, key = { it.id }) { directive ->
                            SwipeToRevealDelete(
                                onDelete = { onRequestDeleteDirective(directive) },
                                onClick = { onNavigateToBriefing(directive.id) }
                            ) {
                                DirectiveItem(directive = directive)
                            }
                        }
                    }
                }
            }

            // Discipline Score & Judge Summary Card
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 92.dp),
                shape = RoundedCornerShape(18.dp),
                color = SeverSurface,
                border = BorderStroke(1.dp, SeverBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        SeverSectionLabel(text = "Discipline")
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = disciplineScore.toString(),
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                color = SeverTextPrimary
                            )
                            Text(
                                text = "/100",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                color = SeverTextTertiary,
                                modifier = Modifier.padding(bottom = 5.dp, start = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Gavel,
                                contentDescription = null,
                                tint = SeverAccent,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "The Judge",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = SeverAccent
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "“$judgeMessage”",
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = SeverTextSecondary,
                            textAlign = TextAlign.End,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = pendingDeletionDirective != null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 186.dp, start = 16.dp, end = 16.dp)
            ) {
                pendingDeletionDirective?.let { directive ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SeverSurfaceElevated,
                        border = BorderStroke(1.dp, SeverBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Removed “${directive.title}”",
                                style = MaterialTheme.typography.bodySmall,
                                color = SeverTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onUndoDeleteDirective) {
                                Text(
                                    text = "Undo",
                                    color = SeverAccent,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SwipeToRevealDelete(
    onDelete: () -> Unit,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val revealWidthPx = with(density) { 80.dp.toPx() }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var lastSettledX by remember { mutableFloatStateOf(0f) }
    var widthPx by remember { mutableFloatStateOf(1f) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(SeverWarningMuted)
                .clickable {
                    offsetX = 0f
                    lastSettledX = 0f
                    onDelete()
                }
                .padding(end = 24.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete directive",
                tint = SeverWarning
            )
        }

        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), 0) }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            val next = (offsetX + dragAmount).coerceIn(-widthPx * 0.65f, 0f)
                            offsetX = next
                        },
                        onDragEnd = {
                            when {
                                -offsetX > widthPx * 0.5f -> {
                                    offsetX = 0f
                                    lastSettledX = 0f
                                    onDelete()
                                }
                                -offsetX > widthPx * 0.16f -> {
                                    offsetX = -revealWidthPx
                                    lastSettledX = -revealWidthPx
                                }
                                else -> {
                                    offsetX = 0f
                                    lastSettledX = 0f
                                }
                            }
                        }
                    )
                }
                .clickable {
                    if (lastSettledX == 0f) {
                        onClick()
                    } else {
                        offsetX = 0f
                        lastSettledX = 0f
                    }
                }
        ) {
            content()
        }
    }
}

@Composable
private fun DirectiveEmptyState(
    filter: DirectiveStatus?,
    onNavigateToNewOrder: () -> Unit
) {
    val (title, message) = when (filter) {
        DirectiveStatus.ACTIVE -> "No active directives" to
            "Issue a directive to start building daily discipline."
        DirectiveStatus.PENDING -> "No pending directives" to
            "Scheduled directives waiting to start will appear here."
        DirectiveStatus.COMPLETED -> "No completed directives" to
            "Finished directives will be archived here."
        DirectiveStatus.FAILED -> "No failed directives" to
            "Directives that miss their standard will appear here."
        else -> "No directives yet" to
            "Create your first directive to set clear expectations."
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp),
        shape = RoundedCornerShape(18.dp),
        color = SeverSurface,
        border = BorderStroke(1.dp, SeverBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = SeverTextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = SeverTextSecondary,
                textAlign = TextAlign.Center
            )
            if (filter == DirectiveStatus.ACTIVE || filter == null) {
                Spacer(modifier = Modifier.height(16.dp))
                TextButton(onClick = onNavigateToNewOrder) {
                    Text(
                        text = "New directive",
                        color = SeverAccent,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun DirectivesScreenPreview() {
    val sampleData = listOf(
        Directive(
            id = 1,
            title = "Morning Training",
            description = "",
            directiveClass = DirectiveClass.PHYSICAL,
            threatLevel = ThreatLevel.SEVERE,
            createdAt = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(2),
            startTime = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(2),
            deadline = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(5),
            status = DirectiveStatus.ACTIVE
        ),
        Directive(
            id = 2,
            title = "Deep Work Block",
            description = "",
            directiveClass = DirectiveClass.MENTAL,
            threatLevel = ThreatLevel.ELEVATED,
            createdAt = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(1),
            startTime = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(1),
            deadline = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(1),
            status = DirectiveStatus.ACTIVE
        ),
        Directive(
            id = 3,
            title = "5 AM Wake Up",
            description = "",
            directiveClass = DirectiveClass.SOCIAL,
            threatLevel = ThreatLevel.LOW,
            createdAt = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(1),
            startTime = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(1),
            deadline = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(2),
            status = DirectiveStatus.PENDING
        )
    )
    SeverTheme {
        DirectivesScreenContent(
            directives = sampleData,
            pendingDeletionDirective = null,
            onNavigateToNewOrder = {},
            onNavigateToBriefing = {},
            onRequestDeleteDirective = {},
            onUndoDeleteDirective = {},
            disciplineScore = 72,
            judgeMessage = "Discipline verified."
        )
    }
}

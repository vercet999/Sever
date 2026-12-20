package com.thevercet.sever.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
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
import com.thevercet.sever.data.local.DirectiveStatus
import com.thevercet.sever.data.local.ThreatLevel
import com.thevercet.sever.data.local.DirectiveClass
import com.thevercet.sever.domain.model.JudgementMode
import com.thevercet.sever.ui.theme.*
import com.thevercet.sever.ui.viewmodel.DirectiveViewModel
import kotlinx.coroutines.delay
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirectivesScreen(
    onNavigateToNewOrder: () -> Unit,
    onNavigateToBriefing: (Int) -> Unit,
    viewModel: DirectiveViewModel = hiltViewModel()
) {
    val directives by viewModel.allDirectives.collectAsStateWithLifecycle()
    val disciplineScore by viewModel.disciplineScore.collectAsStateWithLifecycle()
    val judgementMode by viewModel.judgementMode.collectAsStateWithLifecycle()

    DirectivesScreenContent(
        directives = directives,
        onNavigateToNewOrder = onNavigateToNewOrder,
        onNavigateToBriefing = onNavigateToBriefing,
        onDeleteDirective = { id -> viewModel.deleteDirective(id) },
        disciplineScore = disciplineScore,
        judgementMode = judgementMode
    )
}

@Composable
fun DirectiveItem(directive: Directive, modifier: Modifier = Modifier) {
    val statusColor = when (directive.status) {
        DirectiveStatus.ACTIVE -> SeverAccent
        DirectiveStatus.PENDING -> Color.Gray
        DirectiveStatus.FAILED -> SeverWarning
        DirectiveStatus.COMPLETED -> SeverAccent
    }

    val icon = when (directive.directiveClass) {
        DirectiveClass.KINETIC -> Icons.AutoMirrored.Filled.DirectionsRun
        DirectiveClass.COGNITIVE -> Icons.Default.Psychology
        DirectiveClass.PROTOCOL -> Icons.Default.Work
        DirectiveClass.WELLNESS -> Icons.Default.LocalHospital
        DirectiveClass.RESTRICTION -> Icons.Default.Block
        else -> Icons.AutoMirrored.Filled.Assignment
    }

    val currentTime = System.currentTimeMillis()
    val startDateTime = directive.startTime
    val isAfterStart = currentTime >= startDateTime
    
    val timeLeft = (directive.deadline - currentTime).coerceAtLeast(0)
    val totalDuration = (directive.deadline - startDateTime).coerceAtLeast(1)
    
    val progress = if (directive.status == DirectiveStatus.ACTIVE || (directive.status == DirectiveStatus.PENDING && isAfterStart)) {
        (1f - (timeLeft.toFloat() / totalDuration.toFloat())).coerceIn(0f, 1f)
    } else 0f

    val (statusText, label) = when {
        directive.status == DirectiveStatus.COMPLETED -> "COMPLETE" to "ARCHIVED"
        directive.status == DirectiveStatus.FAILED -> "FAILURE" to "IMMINENT"
        directive.status == DirectiveStatus.PENDING && !isAfterStart -> {
            val timeToStart = startDateTime - currentTime
            val daysToStart = TimeUnit.MILLISECONDS.toDays(timeToStart)
            "D-${daysToStart.toString().padStart(2, '0')}" to "T-MINUS"
        }
        else -> {
            val daysLeft = TimeUnit.MILLISECONDS.toDays(timeLeft)
            "D-${daysLeft.toString().padStart(2, '0')}" to "REMAINING"
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SeverSurface),
        shape = RoundedCornerShape(4.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            // Left Status Bar
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .fillMaxHeight()
                    .background(statusColor)
            )

            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .padding(start = 12.dp),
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
                        icon,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Center Content
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = directive.title.uppercase(),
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
                            text = directive.directiveClass.name.uppercase(),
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
                        text = statusText,
                        color = if (directive.status == DirectiveStatus.FAILED) SeverWarning else statusColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        fontFamily = JetbrainsMono
                    )
                    Text(
                        text = label,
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
            
            // Bottom Progress Bar
            if (directive.status == DirectiveStatus.ACTIVE || (directive.status == DirectiveStatus.PENDING && isAfterStart)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(2.dp)
                        .align(Alignment.BottomStart)
                        .padding(start = 8.dp)
                        .background(statusColor)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirectivesScreenContent(
    directives: List<Directive>,
    onNavigateToNewOrder: () -> Unit,
    onNavigateToBriefing: (Int) -> Unit,
    onDeleteDirective: (Int) -> Unit,
    disciplineScore: Int = 47,
    judgementMode: JudgementMode = JudgementMode.RUTHLESS
) {
    var selectedFilter by remember { mutableStateOf<DirectiveStatus?>(null) }
    var pendingDeletionDirective by remember { mutableStateOf<Directive?>(null) }
    
    val tabs = listOf(
        "ACTIVE" to DirectiveStatus.ACTIVE,
        "PENDING" to DirectiveStatus.PENDING,
        "COMPLETED" to DirectiveStatus.COMPLETED,
        "FAILED" to DirectiveStatus.FAILED
    )

    val filteredDirectives = remember(directives, selectedFilter, pendingDeletionDirective) {
        val baseList = if (selectedFilter == null) directives
        else directives.filter { it.status == selectedFilter }
        
        // Hide the directive that is about to be deleted from the main list
        if (pendingDeletionDirective != null) {
            baseList.filter { it.id != pendingDeletionDirective?.id }
        } else {
            baseList
        }
    }

    // Effect to handle actual deletion after 5 seconds
    LaunchedEffect(pendingDeletionDirective?.id) {
        pendingDeletionDirective?.let { directive ->
            delay(5000)
            onDeleteDirective(directive.id)
            pendingDeletionDirective = null
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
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
                            DirectiveStatus.COMPLETED -> SeverAccent
                            DirectiveStatus.FAILED -> SeverWarning
                            else -> Color.Gray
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

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredDirectives, key = { it.id }) { directive ->
                        SwipeToRevealDelete(
                            onDelete = { 
                                // Immediate commit of previous if any before starting new
                                pendingDeletionDirective?.let { onDeleteDirective(it.id) }
                                pendingDeletionDirective = directive 
                            },
                            onClick = { onNavigateToBriefing(directive.id) }
                        ) {
                            DirectiveItem(directive = directive)
                        }
                    }
                    item { Spacer(modifier = Modifier.height(200.dp)) }
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(SeverBackground)
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp, bottom = 85.dp)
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
                                disciplineScore.toString(),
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
                            if (judgementMode == JudgementMode.RUTHLESS) {
                                "\"MEDIOCRITY DETECTED. DO BETTER.\""
                            } else {
                                "\"CONSISTENCY BUILDS DISCIPLINE. KEEP GOING.\""
                            },
                            color = Color.White,
                            fontSize = 10.sp,
                            fontFamily = JetbrainsMono,
                            textAlign = TextAlign.End
                        )
                    }
                }
            }

            // Undo Toast
            AnimatedVisibility(
                visible = pendingDeletionDirective != null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 160.dp) // Positioned above the discipline score area
                    .padding(horizontal = 16.dp)
            ) {
                pendingDeletionDirective?.let { directive ->
                    UndoDeleteToast(
                        directiveTitle = directive.title,
                        onUndo = { pendingDeletionDirective = null },
                        directiveId = directive.id
                    )
                }
            }
        }
    }
}

@Composable
fun UndoDeleteToast(
    directiveTitle: String,
    onUndo: () -> Unit,
    directiveId: Int
) {
    val progress = remember { Animatable(1f) }
    
    LaunchedEffect(directiveId) {
        progress.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 5000, easing = LinearEasing)
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        colors = CardDefaults.cardColors(containerColor = SeverSurface),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.2f))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "DIRECTIVE DELETED",
                        color = Color.Gray,
                        fontFamily = JetbrainsMono,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = directiveTitle.uppercase(),
                        color = Color.White,
                        fontFamily = JetbrainsMono,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                Text(
                    text = "UNDO",
                    color = SeverAccent,
                    fontFamily = JetbrainsMono,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(2.dp))
                        .clickable { onUndo() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            
            // Linear Progress Loader at the bottom indicating the timer
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.value)
                    .height(2.dp)
                    .background(SeverAccent)
                    .align(Alignment.BottomStart)
            )
        }
    }
}

@Composable
fun SwipeToRevealDelete(
    onDelete: () -> Unit,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    var lastSettledX by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current
    val revealWidth = 80.dp
    val revealWidthPx = with(density) { revealWidth.toPx() }
    
    val animatedOffset by animateFloatAsState(
        targetValue = offsetX,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "offset"
    )

    var screenWidth by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onSizeChanged { screenWidth = it.width.toFloat() }
            .clip(RoundedCornerShape(4.dp))
            .background(SeverWarning)
    ) {
        // Delete button (background)
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(revealWidth)
                .fillMaxHeight()
                .clickable { 
                    offsetX = 0f
                    lastSettledX = 0f
                    onDelete() 
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Delete, null, tint = Color.White)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(animatedOffset.roundToInt(), 0) }
                .background(SeverBackground)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, dragAmount ->
                            offsetX = (offsetX + dragAmount).coerceAtMost(0f)
                        },
                        onDragEnd = {
                            if (screenWidth > 0) {
                                when {
                                    // Swipe past 75% threshold triggers delete immediately
                                    -offsetX > screenWidth * 0.75f -> {
                                        offsetX = 0f
                                        lastSettledX = 0f
                                        onDelete()
                                    }
                                    // Second swipe left while already revealed
                                    lastSettledX < 0f && offsetX < lastSettledX - (20.dp.toPx()) -> {
                                        offsetX = 0f
                                        lastSettledX = 0f
                                        onDelete()
                                    }
                                    // 20% Reveal threshold
                                    -offsetX > screenWidth * 0.2f -> {
                                        offsetX = -revealWidthPx
                                        lastSettledX = -revealWidthPx
                                    }
                                    // Reset on swipe right or insufficient swipe
                                    else -> {
                                        offsetX = 0f
                                        lastSettledX = 0f
                                    }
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

@Preview
@Composable
fun DirectivesScreenPreview() {
    val sampleData = listOf(
        Directive(
            id = 1,
            title = "Six Pack",
            description = "",
            directiveClass = DirectiveClass.KINETIC,
            threatLevel = ThreatLevel.SEVERE,
            createdAt = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(2),
            startTime = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(2),
            deadline = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(5),
            status = DirectiveStatus.ACTIVE
        ),
        Directive(
            id = 2,
            title = "Deep Work",
            description = "",
            directiveClass = DirectiveClass.COGNITIVE,
            threatLevel = ThreatLevel.SEVERE,
            createdAt = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(1),
            startTime = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(1),
            deadline = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(1),
            status = DirectiveStatus.ACTIVE
        ),
        Directive(
            id = 3,
            title = "5AM Wake Up",
            description = "",
            directiveClass = DirectiveClass.KINETIC,
            threatLevel = ThreatLevel.LOW,
            createdAt = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(1),
            startTime = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(1),
            deadline = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(2),
            status = DirectiveStatus.PENDING
        )
    )
    SeverTheme {
        DirectivesScreenContent(directives = sampleData, onNavigateToNewOrder = {}, onNavigateToBriefing = {}, onDeleteDirective = {})
    }
}

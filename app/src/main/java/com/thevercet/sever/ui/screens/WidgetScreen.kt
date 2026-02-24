package com.thevercet.sever.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.thevercet.sever.ui.theme.*
import com.thevercet.sever.ui.viewmodel.MonitorViewModel
import com.thevercet.sever.widget.SeverStatusWidget
import java.util.Calendar

@Composable
fun WidgetScreen(
    onNavigateBack: () -> Unit,
    viewModel: MonitorViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    WidgetScreenContent(
        onNavigateBack = onNavigateBack,
        totalUsage = state.totalUsage,
        totalLimit = state.totalLimit
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetScreenContent(
    onNavigateBack: () -> Unit,
    totalUsage: Long,
    totalLimit: Long
) {
    val context = LocalContext.current
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Widgets", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SeverBackground)
            )
        },
        containerColor = SeverBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            SeverStatusWidgetCard(totalUsage = totalUsage, totalLimit = totalLimit)
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    val appWidgetManager = AppWidgetManager.getInstance(context)
                    val myProvider = ComponentName(context, "com.thevercet.sever.widget.SeverStatusWidgetReceiver")
                    if (appWidgetManager.isRequestPinAppWidgetSupported) {
                        appWidgetManager.requestPinAppWidget(myProvider, null, null)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SeverSurface)
            ) {
                Text("Add Primary Status Widget")
            }
        }
    }
}

@Composable
fun SeverStatusWidgetCard(totalUsage: Long, totalLimit: Long) {
    val daysRemaining = remember {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val daysInYear = if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 366 else 365
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        daysInYear - dayOfYear
    }

    val usageProgress = if (totalLimit > 0) (totalUsage.toFloat() / totalLimit.toFloat()).coerceIn(0f, 1f) else 0f

    fun formatTime(millis: Long): String {
        val totalSeconds = millis / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    Column(horizontalAlignment = Alignment.Start, modifier = Modifier.fillMaxWidth()) {
        Text("PRIMARY STATUS WIDGET", color = Color.Gray, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SeverSurface)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Side: Days Remaining
            Column(
                modifier = Modifier.width(80.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = daysRemaining.toString(),
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = JetbrainsMono
                )
                Text(
                    "DAYS REMAINING",
                    color = Color.Gray,
                    fontSize = 10.sp
                )
            }

            Spacer(modifier = Modifier.width(25.dp))

            // Divider
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(60.dp)
                    .background(Color.Gray.copy(alpha = 0.3f))
            )

            Spacer(modifier = Modifier.width(25.dp))

            // Right Side: Screen Time Tracker
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                 Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = formatTime(totalUsage),
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetbrainsMono
                    )
                    Text(
                        text = " / ${formatTime(totalLimit)} used",
                        color = Color.Gray,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { usageProgress },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = SeverAccent,
                    trackColor = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(4.dp))

                val remainingTime = if (totalLimit > totalUsage) totalLimit - totalUsage else 0L
                Text(
                    text = "${formatTime(remainingTime)} remaining",
                    color = Color.Gray,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WidgetScreenPreview() {
    SeverTheme {
        WidgetScreen(onNavigateBack = {})
    }
}
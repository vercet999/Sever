package com.thevercet.sever.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thevercet.sever.ui.theme.*

@Composable
fun WidgetScreen(
    onNavigateBack: () -> Unit
) {
    WidgetScreenContent(onNavigateBack = onNavigateBack)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetScreenContent(
    onNavigateBack: () -> Unit
) {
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
            NoMissionWidget()
            Spacer(modifier = Modifier.height(24.dp))
            MissionActiveWidget()
        }
    }
}

@Composable
fun NoMissionWidget() {
    Column(horizontalAlignment = Alignment.Start) {
        Text("STATE: NO MISSION (YEAR END)", color = Color.Gray, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SeverSurface)
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("D-358", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Bold, fontFamily = JetbrainsMono)
                    Text("YEAR REMAINING", color = Color.Gray, fontSize = 12.sp)
                }
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(100.dp)) {
                    CircularProgressIndicator(
                        progress = 0.8f,
                        modifier = Modifier.fillMaxSize(),
                        color = SeverAccent,
                        strokeWidth = 8.dp,
                        trackColor = Color.DarkGray
                    )
                    Text("12:45", color = Color.White, fontSize = 20.sp, fontFamily = JetbrainsMono)
                }
            }
        }
    }
}

@Composable
fun MissionActiveWidget() {
    Column(horizontalAlignment = Alignment.Start) {
        Text("STATE: MISSION ACTIVE", color = Color.Gray, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SeverSurface)
                .padding(24.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("PROJECT: SIX PACK", color = Color.White, fontSize = 14.sp)
                    Text("12:45", color = Color.Gray, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("68d", color = SeverAccent, fontSize = 40.sp, fontWeight = FontWeight.Bold, fontFamily = JetbrainsMono)
                    Text(" : ", color = Color.Gray, fontSize = 40.sp, fontWeight = FontWeight.Bold, fontFamily = JetbrainsMono)
                    Text("02h", color = SeverAccent, fontSize = 40.sp, fontWeight = FontWeight.Bold, fontFamily = JetbrainsMono)
                    Text(" : ", color = Color.Gray, fontSize = 40.sp, fontWeight = FontWeight.Bold, fontFamily = JetbrainsMono)
                    Text("01m", color = SeverAccent, fontSize = 40.sp, fontWeight = FontWeight.Bold, fontFamily = JetbrainsMono)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Stay Focused.",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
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

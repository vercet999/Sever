package com.thevercet.sever.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thevercet.sever.ui.theme.SeverAccent

@Composable
fun ActiveMonitorIndicator(isActive: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (isActive) SeverAccent else Color.Gray)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "ACTIVE MONITOR",
            fontSize = 12.sp,
            color = Color.White
        )
    }
}
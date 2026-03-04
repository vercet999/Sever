package com.thevercet.sever.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.thevercet.sever.R
import com.thevercet.sever.ui.theme.*
import com.thevercet.sever.ui.viewmodel.MonitorViewModel

@Composable
fun WidgetScreen(
    onNavigateBack: () -> Unit,
    viewModel: MonitorViewModel = hiltViewModel()
) {
    WidgetScreenContent(
        onNavigateBack = onNavigateBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetScreenContent(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val isInPreview = LocalInspectionMode.current

    val widgets = listOf(
        Widget("Primary Usage (Circular)", R.drawable.sever_widget_4x2_ring, "com.thevercet.sever.widget.SeverStatusWidgetReceiver", isWide = true),
        Widget("Primary Usage (Linear)", R.drawable.sever_widget_4x2_linear, "com.thevercet.sever.widget.SeverLinearWidgetReceiver", isWide = true),
        Widget("Year Countdown (Circular)", R.drawable.yearcount_widget_2x2_ring, "com.thevercet.sever.widget.YearStatusWidgetReceiver"),
        Widget("Year Countdown (Linear)", R.drawable.yearcount_widget_2x2_linear, "com.thevercet.sever.widget.YearLinearWidgetReceiver"),
        Widget("Year Countdown (Icon)", R.drawable.yearcount_widget_1x1, "com.thevercet.sever.widget.YearRemainingWidgetReceiver"),
    )

    fun requestPinWidget(receiverClass: String) {
        if (!isInPreview) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val myProvider = ComponentName(context, receiverClass)
            if (appWidgetManager.isRequestPinAppWidgetSupported) {
                appWidgetManager.requestPinAppWidget(myProvider, null, null)
            }
        }
    }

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
        Column(modifier = Modifier.padding(paddingValues)) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(
                    items = widgets,
                    span = { widget ->
                        if (widget.isWide) GridItemSpan(2) else GridItemSpan(1)
                    }
                ) { widget ->
                    WidgetCard(widget = widget, onClick = { requestPinWidget(widget.receiverClass) })
                }
            }
        }
    }
}

data class Widget(val name: String, val previewImage: Int, val receiverClass: String, val isWide: Boolean = false)

@Composable
fun WidgetCard(widget: Widget, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(SeverSurface)
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = if (widget.previewImage != 0) widget.previewImage else R.drawable.sever_bold),
            contentDescription = widget.name,
            modifier = Modifier
                .fillMaxWidth()
                .height(if (widget.isWide) 120.dp else 100.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Fit
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = widget.name,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Preview(showBackground = true)
@Composable
fun WidgetScreenPreview() {
    SeverTheme {
        WidgetScreenContent(onNavigateBack = {})
    }
}

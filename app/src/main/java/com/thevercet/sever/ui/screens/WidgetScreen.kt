package com.thevercet.sever.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.thevercet.sever.R
import com.thevercet.sever.ui.theme.SeverBackground
import com.thevercet.sever.ui.theme.SeverBorder
import com.thevercet.sever.ui.theme.SeverSurface
import com.thevercet.sever.ui.theme.SeverTextPrimary
import com.thevercet.sever.ui.theme.SeverTextSecondary
import com.thevercet.sever.ui.theme.SeverTheme

@Composable
fun WidgetScreen() {
    WidgetScreenContent()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetScreenContent() {
    val context = LocalContext.current
    val isInPreview = LocalInspectionMode.current

    val widgets = listOf(
        Widget("Usage ring (4×2)", R.drawable.sever_widget_4x2_ring, "com.thevercet.sever.widget.SeverStatusWidgetReceiver", isWide = true),
        Widget("Usage bar (4×2)", R.drawable.sever_widget_4x2_linear, "com.thevercet.sever.widget.SeverLinearWidgetReceiver", isWide = true),
        Widget("Year ring (2×2)", R.drawable.yearcount_widget_2x2_ring, "com.thevercet.sever.widget.YearStatusWidgetReceiver"),
        Widget("Year bar (2×2)", R.drawable.yearcount_widget_2x2_linear, "com.thevercet.sever.widget.YearLinearWidgetReceiver"),
        Widget("Year badge (1×1)", R.drawable.yearcount_widget_1x1, "com.thevercet.sever.widget.YearRemainingWidgetReceiver"),
    )

    fun requestPinWidget(receiverClass: String) {
        if (isInPreview) return
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            Toast.makeText(context, "Pinning widgets requires Android 8.0+", Toast.LENGTH_SHORT).show()
            return
        }
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val myProvider = ComponentName(context, receiverClass)
        if (appWidgetManager.isRequestPinAppWidgetSupported) {
            appWidgetManager.requestPinAppWidget(myProvider, null, null)
        } else {
            Toast.makeText(context, "This launcher does not support pinning widgets", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Widgets",
                            style = MaterialTheme.typography.headlineMedium,
                            color = SeverTextPrimary
                        )
                        Text(
                            text = "Tap any preview to add to your home screen",
                            style = MaterialTheme.typography.bodySmall,
                            color = SeverTextSecondary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SeverBackground)
            )
        },
        containerColor = SeverBackground
    ) { paddingValues ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = widgets,
                span = { widget -> if (widget.isWide) GridItemSpan(2) else GridItemSpan(1) }
            ) { widget ->
                WidgetCard(widget = widget, onClick = { requestPinWidget(widget.receiverClass) })
            }

            item(span = { GridItemSpan(2) }) {
                Spacer(modifier = Modifier.height(104.dp))
            }
        }
    }
}

data class Widget(val name: String, val previewImage: Int, val receiverClass: String, val isWide: Boolean = false)

@Composable
fun WidgetCard(widget: Widget, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = SeverSurface,
        border = BorderStroke(1.dp, SeverBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = if (widget.previewImage != 0) widget.previewImage else R.drawable.sever_bold),
                contentDescription = widget.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (widget.isWide) 140.dp else 130.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = widget.name,
                style = MaterialTheme.typography.labelMedium,
                color = SeverTextSecondary
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WidgetScreenPreview() {
    SeverTheme {
        WidgetScreenContent()
    }
}

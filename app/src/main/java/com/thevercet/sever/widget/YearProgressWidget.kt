package com.thevercet.sever.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import com.thevercet.sever.ui.theme.SeverAccent
import com.thevercet.sever.ui.theme.SeverSurface
import java.util.Calendar

class YearProgressWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            YearProgressWidgetContent()
        }
    }

    @Composable
    private fun YearProgressWidgetContent() {
        val daysRemaining = getDaysRemainingInYear()

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(SeverSurface)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "D-$daysRemaining",
                    style = TextStyle(
                        color = ColorProvider(day = SeverAccent, night = SeverAccent),
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "YEAR REMAINING",
                    style = TextStyle(
                        color = ColorProvider(day = androidx.compose.ui.graphics.Color.Gray, night = androidx.compose.ui.graphics.Color.Gray),
                        fontSize = 12.sp
                    )
                )
            }
        }
    }

    private fun getDaysRemainingInYear(): Int {
        val calendar = Calendar.getInstance()
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        val totalDaysInYear = if (calendar.getActualMaximum(Calendar.YEAR) > 365) 366 else 365
        return totalDaysInYear - dayOfYear
    }
}
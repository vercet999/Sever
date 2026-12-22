package com.thevercet.sever.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.ColorFilter
import androidx.glance.currentState
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.thevercet.sever.R

class YearRemainingWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            YearRemainingWidgetContent()
        }
    }

    @Composable
    fun YearRemainingWidgetContent() {
        val prefs = currentState<Preferences>()
        val fontScale = WidgetStyle.fontScaleOf(prefs)
        val year = WidgetStyle.yearStats()
        val barBitmap = WidgetStyle.createHorizontalBarBitmap(
            progress = year.elapsedFraction,
            widthPx = 200,
            heightPx = 14
        )

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ImageProvider(R.drawable.widget_background))
                .clickable(actionRunCallback<RefreshAction>())
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            Image(
                provider = ImageProvider(R.drawable.sever_bold),
                contentDescription = null,
                modifier = GlanceModifier.size(14.dp),
                colorFilter = ColorFilter.tint(WidgetStyle.accent)
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = year.daysRemaining.toString(),
                style = TextStyle(
                    color = WidgetStyle.textPrimary,
                    fontSize = WidgetStyle.scaledSp(34f, fontScale),
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "days left",
                style = TextStyle(
                    color = WidgetStyle.textSecondary,
                    fontSize = WidgetStyle.scaledSp(11.5f, fontScale),
                    fontWeight = FontWeight.Medium
                )
            )
            Spacer(modifier = GlanceModifier.height(6.dp))
            Image(
                provider = ImageProvider(barBitmap),
                contentDescription = "Year elapsed progress",
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(4.dp)
            )
        }
    }
}

class YearRemainingWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = YearRemainingWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        WidgetUpdateScheduler.schedulePeriodic(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        WidgetUpdateScheduler.cancelIfNoWidgets(context)
    }
}

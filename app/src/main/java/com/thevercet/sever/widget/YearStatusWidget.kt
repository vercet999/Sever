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
import androidx.glance.layout.Row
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

class YearStatusWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            YearStatusWidgetContent()
        }
    }

    @Composable
    fun YearStatusWidgetContent() {
        val prefs = currentState<Preferences>()
        val fontScale = WidgetStyle.fontScaleOf(prefs)
        val year = WidgetStyle.yearStats()
        val ringBitmap = WidgetStyle.createRingBitmap(
            progress = year.elapsedFraction,
            primaryText = year.daysRemaining.toString(),
            secondaryText = "days left",
            sizePx = 280,
            strokePx = 18f,
            primaryTextSizePx = WidgetStyle.scaledPx(74f, fontScale),
            secondaryTextSizePx = WidgetStyle.scaledPx(26f, fontScale)
        )

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ImageProvider(R.drawable.widget_background))
                .clickable(actionRunCallback<RefreshAction>())
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.Horizontal.CenterHorizontally
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Text(
                    text = "${year.year}",
                    style = TextStyle(
                        color = WidgetStyle.textSecondary,
                        fontSize = WidgetStyle.scaledSp(12f, fontScale),
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = GlanceModifier.defaultWeight()
                )
                Image(
                    provider = ImageProvider(R.drawable.sever_bold),
                    contentDescription = "Refresh",
                    modifier = GlanceModifier.size(14.dp),
                    colorFilter = ColorFilter.tint(WidgetStyle.accent)
                )
            }

            Spacer(modifier = GlanceModifier.height(4.dp))

            Image(
                provider = ImageProvider(ringBitmap),
                contentDescription = "Year progress",
                modifier = GlanceModifier
                    .size(102.dp)
                    .defaultWeight()
            )

            Spacer(modifier = GlanceModifier.height(4.dp))

            Text(
                text = "${year.elapsedPercent}% elapsed",
                style = TextStyle(
                    color = WidgetStyle.textTertiary,
                    fontSize = WidgetStyle.scaledSp(12f, fontScale),
                    fontWeight = FontWeight.Medium
                )
            )
        }
    }
}

class YearStatusWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = YearStatusWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        WidgetUpdateScheduler.schedulePeriodic(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        WidgetUpdateScheduler.cancelIfNoWidgets(context)
    }
}

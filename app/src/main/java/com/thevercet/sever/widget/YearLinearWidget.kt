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
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.thevercet.sever.R

class YearLinearWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            YearLinearWidgetContent()
        }
    }

    @Composable
    fun YearLinearWidgetContent() {
        val prefs = currentState<Preferences>()
        val fontScale = WidgetStyle.fontScaleOf(prefs)
        val year = WidgetStyle.yearStats()
        val barBitmap = WidgetStyle.createVerticalBarBitmap(year.elapsedFraction, widthPx = 28, heightPx = 320)

        Row(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ImageProvider(R.drawable.widget_background))
                .clickable(actionRunCallback<RefreshAction>())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            Column(
                modifier = GlanceModifier
                    .defaultWeight()
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.Horizontal.Start
            ) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Text(
                        text = "${year.year}",
                        style = TextStyle(
                            color = WidgetStyle.accent,
                            fontSize = WidgetStyle.scaledSp(13f, fontScale),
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

                Spacer(modifier = GlanceModifier.defaultWeight())

                Text(
                    text = "${year.daysRemaining}",
                    style = TextStyle(
                        color = WidgetStyle.textPrimary,
                        fontSize = WidgetStyle.scaledSp(48f, fontScale),
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "days remaining",
                    style = TextStyle(
                        color = WidgetStyle.textSecondary,
                        fontSize = WidgetStyle.scaledSp(12.5f, fontScale),
                        fontWeight = FontWeight.Medium
                    )
                )
                Spacer(modifier = GlanceModifier.height(2.dp))
                Text(
                    text = "${year.elapsedPercent}% elapsed",
                    style = TextStyle(
                        color = WidgetStyle.textTertiary,
                        fontSize = WidgetStyle.scaledSp(11.5f, fontScale)
                    )
                )
            }

            Spacer(modifier = GlanceModifier.width(14.dp))

            // Vertical bar sits cleanly unobstructed on the right edge
            Image(
                provider = ImageProvider(barBitmap),
                contentDescription = "Year progress bar",
                modifier = GlanceModifier
                    .width(10.dp)
                    .fillMaxHeight()
            )
        }
    }
}

class YearLinearWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = YearLinearWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        WidgetUpdateScheduler.schedulePeriodic(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        WidgetUpdateScheduler.cancelIfNoWidgets(context)
    }
}

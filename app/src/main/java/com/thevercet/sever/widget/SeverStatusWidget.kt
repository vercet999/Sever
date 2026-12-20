package com.thevercet.sever.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.ColorFilter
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
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.thevercet.sever.R

val totalUsageKey = longPreferencesKey("totalUsage")
val totalLimitKey = longPreferencesKey("totalLimit")
val failureKey = booleanPreferencesKey("failure")

class SeverStatusWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            SeverStatusWidgetContent()
        }
    }

    @Composable
    fun SeverStatusWidgetContent() {
        val prefs = currentState<Preferences>()
        val totalUsage = prefs[totalUsageKey] ?: 0L
        val totalLimit = prefs[totalLimitKey] ?: 0L
        val failure = prefs[failureKey] ?: false
        val year = WidgetStyle.yearStats()

        val usageProgress = if (totalLimit > 0L) (totalUsage.toFloat() / totalLimit.toFloat()).coerceIn(0f, 1f) else 0f
        val remainingTime = if (totalLimit > totalUsage) totalLimit - totalUsage else 0L
        val isAlert = failure || (totalLimit > 0L && usageProgress >= 0.9f)

        val ringBitmap = WidgetStyle.createRingBitmap(
            progress = usageProgress,
            primaryText = WidgetStyle.formatMinutesSeconds(remainingTime),
            secondaryText = if (failure) "Severed" else "remaining",
            isWarning = isAlert,
            sizePx = 300,
            strokePx = 16f,
            primaryTextSizePx = 56f,
            secondaryTextSizePx = 22f
        )

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ImageProvider(R.drawable.widget_background))
        ) {
            Row(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Column(
                    modifier = GlanceModifier.defaultWeight(),
                    horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Text(
                        text = "Year left",
                        style = TextStyle(
                            color = WidgetStyle.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(2.dp))
                    Text(
                        text = "${year.daysRemaining}",
                        style = TextStyle(
                            color = WidgetStyle.textPrimary,
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(2.dp))
                    Text(
                        text = "${year.elapsedPercent}% elapsed",
                        style = TextStyle(
                            color = WidgetStyle.textTertiary,
                            fontSize = 11.sp
                        )
                    )
                }

                Box(
                    modifier = GlanceModifier
                        .width(1.dp)
                        .height(64.dp)
                        .background(WidgetStyle.divider)
                ) {}

                Spacer(modifier = GlanceModifier.width(12.dp))

                Column(
                    modifier = GlanceModifier.defaultWeight(),
                    horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Image(
                        provider = ImageProvider(ringBitmap),
                        contentDescription = "Daily usage progress",
                        modifier = GlanceModifier.size(106.dp)
                    )
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(
                        text = prefs[judgeStatusKey]
                            ?.takeIf { it.isNotBlank() && it != "Active monitor" }
                            ?: "${WidgetStyle.formatMinutesSeconds(totalUsage)} / ${WidgetStyle.formatMinutesSeconds(totalLimit)}",
                        style = TextStyle(
                            color = if (failure) WidgetStyle.warning else WidgetStyle.textTertiary,
                            fontSize = 11.sp
                        )
                    )
                }
            }

            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .padding(10.dp),
                contentAlignment = Alignment.TopEnd
            ) {
                Image(
                    provider = ImageProvider(R.drawable.sever_bold),
                    contentDescription = "Refresh",
                    modifier = GlanceModifier
                        .size(20.dp)
                        .clickable(actionRunCallback<RefreshAction>()),
                    colorFilter = ColorFilter.tint(WidgetStyle.accentOrWarning(failure))
                )
            }
        }
    }
}

class SeverStatusWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SeverStatusWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        WidgetUpdateScheduler.schedulePeriodic(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        WidgetUpdateScheduler.cancelIfNoWidgets(context)
    }
}

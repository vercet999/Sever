package com.thevercet.sever.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences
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
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.thevercet.sever.R

class SeverLinearWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            SeverLinearWidgetContent()
        }
    }

    @Composable
    fun SeverLinearWidgetContent() {
        val prefs = currentState<Preferences>()
        val totalUsage = prefs[totalUsageKey] ?: 0L
        val totalLimit = prefs[totalLimitKey] ?: 0L
        val failure = prefs[failureKey] ?: false
        val fontScale = WidgetStyle.fontScaleOf(prefs)
        val judgeStatus = prefs[judgeStatusKey]?.takeIf { it.isNotBlank() && it != "Active monitor" }
        val realityStatus = prefs[realityStatusKey]?.takeIf { it.isNotBlank() }
        val year = WidgetStyle.yearStats()

        val usageProgress = if (totalLimit > 0L) (totalUsage.toFloat() / totalLimit.toFloat()).coerceIn(0f, 1f) else 0f
        val remainingTime = if (totalLimit > totalUsage) totalLimit - totalUsage else 0L
        val isAlert = failure || (totalLimit > 0L && usageProgress >= 0.9f)
        val statusLabel = judgeStatus ?: realityStatus ?: "ACTIVE"
        val barBitmap = WidgetStyle.createHorizontalBarBitmap(usageProgress, isWarning = isAlert, heightPx = 22)

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ImageProvider(R.drawable.widget_background))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Text(
                    text = "SEVER · ${statusLabel.uppercase()}",
                    style = TextStyle(
                        color = if (isAlert) WidgetStyle.warning else WidgetStyle.accent,
                        fontSize = WidgetStyle.scaledSp(12f, fontScale),
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = GlanceModifier.defaultWeight()
                )
                Image(
                    provider = ImageProvider(R.drawable.sever_bold),
                    contentDescription = "Refresh",
                    modifier = GlanceModifier
                        .size(16.dp)
                        .clickable(actionRunCallback<RefreshAction>()),
                    colorFilter = ColorFilter.tint(WidgetStyle.accentOrWarning(isAlert))
                )
            }

            Spacer(modifier = GlanceModifier.height(6.dp))

            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .defaultWeight(),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Column(
                    modifier = GlanceModifier.width(88.dp),
                    horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Text(
                        text = "${year.daysRemaining}",
                        style = TextStyle(
                            color = WidgetStyle.textPrimary,
                            fontSize = WidgetStyle.scaledSp(40f, fontScale),
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "days left",
                        style = TextStyle(
                            color = WidgetStyle.textTertiary,
                            fontSize = WidgetStyle.scaledSp(11.5f, fontScale),
                            fontWeight = FontWeight.Medium
                        )
                    )
                }

                Spacer(modifier = GlanceModifier.width(10.dp))

                Box(
                    modifier = GlanceModifier
                        .width(1.dp)
                        .height(52.dp)
                        .background(WidgetStyle.divider)
                ) {}

                Spacer(modifier = GlanceModifier.width(14.dp))

                Column(
                    modifier = GlanceModifier.defaultWeight(),
                    horizontalAlignment = Alignment.Horizontal.Start,
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Text(
                        text = if (failure) "Severed today" else "${WidgetStyle.formatMinutesSeconds(remainingTime)} left",
                        style = TextStyle(
                            color = if (isAlert) WidgetStyle.warning else WidgetStyle.textPrimary,
                            fontSize = WidgetStyle.scaledSp(24f, fontScale),
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(8.dp))
                    Image(
                        provider = ImageProvider(barBitmap),
                        contentDescription = "Daily usage bar",
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .height(8.dp)
                    )
                    Spacer(modifier = GlanceModifier.height(6.dp))
                    Text(
                        text = "${WidgetStyle.formatMinutesSeconds(totalUsage)} of ${WidgetStyle.formatMinutesSeconds(totalLimit)} used",
                        style = TextStyle(
                            color = if (isAlert) WidgetStyle.warning else WidgetStyle.textTertiary,
                            fontSize = WidgetStyle.scaledSp(12.5f, fontScale)
                        )
                    )
                }
            }
        }
    }
}

class SeverLinearWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SeverLinearWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        WidgetUpdateScheduler.schedulePeriodic(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        WidgetUpdateScheduler.cancelIfNoWidgets(context)
    }
}

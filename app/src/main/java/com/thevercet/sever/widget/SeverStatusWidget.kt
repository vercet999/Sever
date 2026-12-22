package com.thevercet.sever.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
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
import androidx.glance.layout.fillMaxWidth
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
        val fontScale = WidgetStyle.fontScaleOf(prefs)
        val judgeStatus = prefs[judgeStatusKey]?.takeIf { it.isNotBlank() && it != "Active monitor" }
        val realityStatus = prefs[realityStatusKey]?.takeIf { it.isNotBlank() }
        val year = WidgetStyle.yearStats()

        val usageProgress = if (totalLimit > 0L) (totalUsage.toFloat() / totalLimit.toFloat()).coerceIn(0f, 1f) else 0f
        val remainingTime = if (totalLimit > totalUsage) totalLimit - totalUsage else 0L
        val isAlert = failure || (totalLimit > 0L && usageProgress >= 0.9f)
        val statusLabel = judgeStatus ?: realityStatus ?: "ACTIVE"

        val ringBitmap = WidgetStyle.createRingBitmap(
            progress = usageProgress,
            primaryText = WidgetStyle.formatMinutesSeconds(remainingTime),
            secondaryText = if (failure) "severed" else "left",
            isWarning = isAlert,
            sizePx = 300,
            strokePx = 18f,
            primaryTextSizePx = WidgetStyle.scaledPx(64f, fontScale),
            secondaryTextSizePx = WidgetStyle.scaledPx(26f, fontScale)
        )

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ImageProvider(R.drawable.widget_background))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Compact header bar — keeps refresh logo cleanly separated from gauges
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
                    modifier = GlanceModifier.defaultWeight(),
                    horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Text(
                        text = "${year.daysRemaining}",
                        style = TextStyle(
                            color = WidgetStyle.textPrimary,
                            fontSize = WidgetStyle.scaledSp(44f, fontScale),
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "days left in ${year.year}",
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

                Box(
                    modifier = GlanceModifier
                        .width(1.dp)
                        .height(64.dp)
                        .background(WidgetStyle.divider)
                ) {}

                Spacer(modifier = GlanceModifier.width(10.dp))

                Column(
                    modifier = GlanceModifier.defaultWeight(),
                    horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Image(
                        provider = ImageProvider(ringBitmap),
                        contentDescription = "Daily usage progress",
                        modifier = GlanceModifier.size(92.dp)
                    )
                    Spacer(modifier = GlanceModifier.height(3.dp))
                    Text(
                        text = "${WidgetStyle.formatMinutesSeconds(totalUsage)} / ${WidgetStyle.formatMinutesSeconds(totalLimit)}",
                        style = TextStyle(
                            color = if (isAlert) WidgetStyle.warning else WidgetStyle.textTertiary,
                            fontSize = WidgetStyle.scaledSp(11.5f, fontScale)
                        )
                    )
                }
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

package com.thevercet.sever.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.Image
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.currentState
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.thevercet.sever.R
import com.thevercet.sever.ui.theme.SeverAccent
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

val totalUsageKey = longPreferencesKey("totalUsage")
val totalLimitKey = longPreferencesKey("totalLimit")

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
        val daysRemaining = getDaysRemainingInYear()

        val usageProgress = if (totalLimit > 0) (totalUsage.toFloat() / totalLimit.toFloat()).coerceIn(0f, 1f) else 0f
        val remainingTime = if (totalLimit > totalUsage) totalLimit - totalUsage else 0L

        fun formatTime(millis: Long): String {
            val totalSeconds = millis / 1000
            val minutes = totalSeconds / 60
            val seconds = totalSeconds % 60
            return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
        }

        val remainingText = formatTime(remainingTime)
        val progressBitmap = createCircularProgressBitmap(usageProgress, remainingText)

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ImageProvider(R.drawable.widget_background))
        ) {
            // Main Content Row
            Row(
                modifier = GlanceModifier.fillMaxSize().padding(16.dp),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                // Left Side: Days Remaining
                Column(
                    modifier = GlanceModifier.defaultWeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Text(
                        text = "YEAR PROGRESS",
                        style = TextStyle(
                            color = ColorProvider(day = Color.Gray, night = Color.Gray),
                            fontSize = 10.sp
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(
                        text = "$daysRemaining",
                        style = TextStyle(
                            color = ColorProvider(day = Color.White, night = Color.White),
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(
                        text = "DAYS REMAINING",
                        style = TextStyle(
                            color = ColorProvider(day = Color.Gray, night = Color.Gray),
                            fontSize = 12.sp
                        )
                    )
                }

                // Divider Section
                Row(
                    modifier = GlanceModifier.wrapContentWidth(),
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Spacer(modifier = GlanceModifier.width(25.dp))
                    Box(
                        modifier = GlanceModifier
                            .width(1.dp)
                            .height(60.dp)
                            .background(ColorProvider(day = Color.Gray.copy(alpha = 0.3f), night = Color.Gray.copy(alpha = 0.3f)))
                    ) {}
                    Spacer(modifier = GlanceModifier.width(25.dp))
                }

                // Right Side: Circular Screen Time Tracker
                Column(
                    modifier = GlanceModifier.defaultWeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            provider = ImageProvider(progressBitmap),
                            contentDescription = "Usage Progress",
                            modifier = GlanceModifier.size(120.dp)
                        )
                    }
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(
                        text = "${formatTime(totalUsage)} / ${formatTime(totalLimit)} used",
                        style = TextStyle(
                            color = ColorProvider(day = Color.Gray, night = Color.Gray),
                            fontSize = 12.sp
                        )
                    )
                }
            }

            // Top Right Logo (Manual Refresh)
            Column(
                modifier = GlanceModifier.fillMaxSize(),
                horizontalAlignment = Alignment.Horizontal.End,
                verticalAlignment = Alignment.Vertical.Top
            ) {
                Image(
                    provider = ImageProvider(R.drawable.sever_bold),
                    contentDescription = "Refresh",
                    modifier = GlanceModifier
                        .padding(12.dp)
                        .size(45.dp)
                        .clickable(actionRunCallback<RefreshAction>()),
                    colorFilter = androidx.glance.ColorFilter.tint(ColorProvider(day = SeverAccent, night = SeverAccent))
                )
            }
        }
    }

    private fun createCircularProgressBitmap(progress: Float, timeRemaining: String): Bitmap {
        val size = 300 // pixels
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val strokeWidth = 20f
        
        // Background track (dark grey)
        val paintTrack = Paint().apply {
            color = android.graphics.Color.parseColor("#333333")
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidth
            isAntiAlias = true
        }
        canvas.drawCircle(size / 2f, size / 2f, (size - strokeWidth) / 2f, paintTrack)

        // Progress arc (neon green)
        val paintProgress = Paint().apply {
            color = 0xFF32CD32.toInt() // Neon Green
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidth
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }
        val rect = RectF(strokeWidth/2, strokeWidth/2, size - strokeWidth/2, size - strokeWidth/2)
        canvas.drawArc(rect, -90f, 360f * progress, false, paintProgress)

        // Center Time Text
        val paintTime = Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = 60f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            isAntiAlias = true
        }
        
        // Center "REMAINING" Text
        val paintLabel = Paint().apply {
            color = android.graphics.Color.parseColor("#888888")
            textSize = 24f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            isAntiAlias = true
        }

        val centerX = size / 2f
        val centerY = size / 2f
        
        // Calculate combined height for centering
        val timeHeight = paintTime.descent() - paintTime.ascent()
        val labelHeight = paintLabel.descent() - paintLabel.ascent()
        val totalTextHeight = timeHeight + 5f + labelHeight // 5f gap
        
        val startY = centerY - totalTextHeight / 2f - paintTime.ascent()
        
        canvas.drawText(timeRemaining, centerX, startY, paintTime)
        canvas.drawText("REMAINING", centerX, startY + labelHeight + 5f, paintLabel)

        return bitmap
    }

    private fun getDaysRemainingInYear(): Int {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val daysInYear = if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 366 else 365
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        return daysInYear - dayOfYear
    }
}

class SeverStatusWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SeverStatusWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        val workRequest = PeriodicWorkRequestBuilder<WidgetUpdateWorker>(15, TimeUnit.MINUTES).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "severStatusWidgetUpdate",
            ExistingPeriodicWorkPolicy.REPLACE,
            workRequest
        )
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        WorkManager.getInstance(context).cancelUniqueWork("severStatusWidgetUpdate")
    }
}
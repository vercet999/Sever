package com.thevercet.sever.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import java.util.concurrent.TimeUnit

class YearLinearWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            YearLinearWidgetContent()
        }
    }

    @Composable
    fun YearLinearWidgetContent() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val daysInYear = if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 366 else 365
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        val daysRemaining = daysInYear - dayOfYear
        val progress = dayOfYear.toFloat() / daysInYear.toFloat()

        val progressBitmap = createVerticalProgressBitmap(progress)

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ImageProvider(R.drawable.widget_background))
        ) {
            Row(
                modifier = GlanceModifier.fillMaxSize().padding(12.dp),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Column(
                    modifier = GlanceModifier.defaultWeight(),
                    horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Text(
                        text = "YEAR PROGRESS",
                        style = TextStyle(
                            color = ColorProvider(day = Color.Gray, night = Color.Gray),
                            fontSize = 10.sp
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(8.dp))
                    Text(
                        text = "$daysRemaining",
                        style = TextStyle(
                            color = ColorProvider(day = Color.White, night = Color.White),
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(8.dp))
                    Text(
                        text = "DAYS REMAINING",
                        style = TextStyle(
                            color = ColorProvider(day = Color.Gray, night = Color.Gray),
                            fontSize = 10.sp
                        )
                    )
                }

                Spacer(modifier = GlanceModifier.width(12.dp))

                // Vertical Progress Bar (Bitmap-based for consistency)
                Image(
                    provider = ImageProvider(progressBitmap),
                    contentDescription = "Year Progress Bar",
                    modifier = GlanceModifier.width(12.dp).fillMaxHeight()
                )
            }

            // Manual Refresh Logo
            Column(
                modifier = GlanceModifier.fillMaxSize(),
                horizontalAlignment = Alignment.Horizontal.End,
                verticalAlignment = Alignment.Vertical.Top
            ) {
                Image(
                    provider = ImageProvider(R.drawable.sever_bold),
                    contentDescription = "Refresh",
                    modifier = GlanceModifier
                        .padding(8.dp)
                        .size(18.dp)
                        .clickable(actionRunCallback<RefreshAction>()),
                    colorFilter = androidx.glance.ColorFilter.tint(ColorProvider(day = SeverAccent, night = SeverAccent))
                )
            }
        }
    }

    private fun createVerticalProgressBitmap(progress: Float): Bitmap {
        val width = 40
        val height = 400
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val cornerRadius = 20f

        // Background track
        val paintTrack = Paint().apply {
            color = android.graphics.Color.parseColor("#333333")
            isAntiAlias = true
        }
        val rectTrack = RectF(0f, 0f, width.toFloat(), height.toFloat())
        canvas.drawRoundRect(rectTrack, cornerRadius, cornerRadius, paintTrack)

        // Progress fill (bottom to top)
        val paintProgress = Paint().apply {
            color = 0xFF32CD32.toInt()
            isAntiAlias = true
        }
        val progressHeight = height * progress
        val rectProgress = RectF(0f, height - progressHeight, width.toFloat(), height.toFloat())
        canvas.drawRoundRect(rectProgress, cornerRadius, cornerRadius, paintProgress)

        return bitmap
    }
}

class YearLinearWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = YearLinearWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        val workRequest = PeriodicWorkRequestBuilder<WidgetUpdateWorker>(15, TimeUnit.MINUTES).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "yearLinearWidgetUpdate",
            ExistingPeriodicWorkPolicy.REPLACE,
            workRequest
        )
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        WorkManager.getInstance(context).cancelUniqueWork("yearLinearWidgetUpdate")
    }
}

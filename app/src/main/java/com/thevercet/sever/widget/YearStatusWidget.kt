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

class YearStatusWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            YearStatusWidgetContent()
        }
    }

    @Composable
    fun YearStatusWidgetContent() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val daysInYear = if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 366 else 365
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        val daysRemaining = daysInYear - dayOfYear
        val progress = dayOfYear.toFloat() / daysInYear.toFloat()

        val progressBitmap = createCircularProgressBitmap(progress, daysRemaining.toString())

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ImageProvider(R.drawable.widget_background))
        ) {
            Column(
                modifier = GlanceModifier.fillMaxSize().padding(8.dp),
                horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Text(
                    text = "YEAR PROGRESS",
                    style = TextStyle(
                        color = ColorProvider(day = Color.Gray, night = Color.Gray),
                        fontSize = 12.sp
                    )
                )
                Spacer(modifier = GlanceModifier.height(8.dp))
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        provider = ImageProvider(progressBitmap),
                        contentDescription = "Year Progress",
                        modifier = GlanceModifier.size(110.dp)
                    )
                }
            }
        }
    }

    private fun createCircularProgressBitmap(progress: Float, daysRemaining: String): Bitmap {
        val size = 250
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val strokeWidth = 20f

        val paintTrack = Paint().apply {
            color = android.graphics.Color.parseColor("#333333")
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidth
            isAntiAlias = true
        }
        canvas.drawCircle(size / 2f, size / 2f, (size - strokeWidth) / 2f, paintTrack)

        val paintProgress = Paint().apply {
            color = 0xFF32CD32.toInt()
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidth
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }
        val rect = RectF(strokeWidth/2, strokeWidth/2, size - strokeWidth/2, size - strokeWidth/2)
        canvas.drawArc(rect, -90f, 360f * progress, false, paintProgress)

        val paintText = Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = 60f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            isAntiAlias = true
        }

        val paintLabel = Paint().apply {
            color = android.graphics.Color.parseColor("#888888")
            textSize = 18f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            isAntiAlias = true
        }

        val centerX = size / 2f
        val centerY = size / 2f

        val textHeight = paintText.descent() - paintText.ascent()
        val labelHeight = paintLabel.descent() - paintLabel.ascent()
        val totalTextHeight = textHeight + 5f + labelHeight

        val startY = centerY - totalTextHeight / 2f - paintText.ascent()

        canvas.drawText(daysRemaining, centerX, startY, paintText)
        canvas.drawText("DAYS REMAINING", centerX, startY + labelHeight + 5f, paintLabel)

        return bitmap
    }
}

class YearStatusWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = YearStatusWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        val workRequest = PeriodicWorkRequestBuilder<WidgetUpdateWorker>(15, TimeUnit.MINUTES).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "yearStatusWidgetUpdate",
            ExistingPeriodicWorkPolicy.REPLACE,
            workRequest
        )
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        WorkManager.getInstance(context).cancelUniqueWork("yearStatusWidgetUpdate")
    }
}
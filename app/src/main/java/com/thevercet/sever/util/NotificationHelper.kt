package com.thevercet.sever.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import com.thevercet.sever.R
import java.util.Calendar

object NotificationHelper {

    private const val CHANNEL_ID = "year_countdown_channel"
    private const val NOTIFICATION_ID = 1

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Year Countdown"
            val descriptionText = "Persistent notification for year countdown"
            val importance = NotificationManager.IMPORTANCE_LOW
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showYearCountdownNotification(context: Context) {
        val daysRemaining = getDaysRemainingInYear()
        val remoteViews = RemoteViews(context.packageName, R.layout.notification_year_countdown)
        remoteViews.setTextViewText(R.id.notification_text, "$daysRemaining days left")

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_sever_logo) // A small icon is still required
            .setCustomContentView(remoteViews)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_LOW)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, builder.build())
    }

    fun updateYearCountdownNotification(context: Context) {
        val daysRemaining = getDaysRemainingInYear()
        val remoteViews = RemoteViews(context.packageName, R.layout.notification_year_countdown)
        remoteViews.setTextViewText(R.id.notification_text, "$daysRemaining days left")

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        // We can re-use the same builder, but for updates, we only need to pass the updated RemoteViews.
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_sever_logo)
            .setCustomContentView(remoteViews)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_LOW)

        notificationManager.notify(NOTIFICATION_ID, builder.build())
    }
    
    fun cancelYearCountdownNotification(context: Context) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(NOTIFICATION_ID)
    }

    private fun getDaysRemainingInYear(): Int {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val daysInYear = if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 366 else 365
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        return daysInYear - dayOfYear
    }
}

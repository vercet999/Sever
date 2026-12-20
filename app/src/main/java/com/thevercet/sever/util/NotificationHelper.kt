package com.thevercet.sever.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.thevercet.sever.R
import com.thevercet.sever.data.local.Directive
import com.thevercet.sever.domain.model.JudgementMode
import java.util.Calendar

object NotificationHelper {

    private const val CHANNEL_ID = "year_countdown_channel"
    private const val WARNING_CHANNEL_ID = "usage_warning_channel"
    private const val REALITY_CHANNEL_ID = "reality_check_channel"
    private const val DIRECTIVE_CHANNEL_ID = "directive_alert_channel"
    private const val NOTIFICATION_ID = 2
    private const val REALITY_NOTIFICATION_ID = 3
    private const val WARNING_NOTIFICATION_BASE = 1000
    private const val SEVERED_NOTIFICATION_BASE = 2000
    private const val DIRECTIVE_NOTIFICATION_BASE = 3000

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val yearChannel = NotificationChannel(
                CHANNEL_ID,
                "Year Countdown",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Persistent notification for year countdown"
            }
            val warningChannel = NotificationChannel(
                WARNING_CHANNEL_ID,
                "Usage Warnings",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Warnings when monitored apps approach or reach their daily limit"
            }
            val realityChannel = NotificationChannel(
                REALITY_CHANNEL_ID,
                "Reality Checks",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Periodic check-ins showing how much screen time you have used"
            }
            val directiveChannel = NotificationChannel(
                DIRECTIVE_CHANNEL_ID,
                "Directive Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Start, deadline, completion, and failure alerts for directives"
            }

            notificationManager.createNotificationChannel(yearChannel)
            notificationManager.createNotificationChannel(warningChannel)
            notificationManager.createNotificationChannel(realityChannel)
            notificationManager.createNotificationChannel(directiveChannel)
        }
    }

    fun showYearCountdownNotification(context: Context) {
        if (!canPostNotifications(context)) return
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
        showYearCountdownNotification(context)
    }

    fun cancelYearCountdownNotification(context: Context) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(NOTIFICATION_ID)
    }

    fun showUsageWarning(context: Context, appName: String, remainingMinutes: Int) {
        if (!canPostNotifications(context)) return
        val notificationId = WARNING_NOTIFICATION_BASE + stableId(appName)
        val builder = NotificationCompat.Builder(context, WARNING_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_sever_logo)
            .setContentTitle("$remainingMinutes min left on $appName")
            .setContentText("Your daily limit is almost up.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, builder.build())
    }

    fun showSeveredNotification(context: Context, appName: String) {
        if (!canPostNotifications(context)) return
        val notificationId = SEVERED_NOTIFICATION_BASE + stableId(appName)
        val builder = NotificationCompat.Builder(context, WARNING_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_sever_logo)
            .setContentTitle("$appName severed")
            .setContentText("Daily limit reached. Access resumes after the next reset.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, builder.build())
    }

    fun showRealityCheck(context: Context, totalMinutes: Int, appCount: Int) {
        if (!canPostNotifications(context)) return
        val appLabel = if (appCount == 1) "1 monitored app" else "$appCount monitored apps"
        val builder = NotificationCompat.Builder(context, REALITY_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_sever_logo)
            .setContentTitle("Reality check")
            .setContentText("$totalMinutes min used today across $appLabel. Is this intentional?")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(REALITY_NOTIFICATION_ID, builder.build())
    }

    fun showDirectiveStarted(context: Context, directive: Directive, mode: JudgementMode) {
        val body = if (mode == JudgementMode.RUTHLESS) {
            "The clock is running. Honour it or face the consequences."
        } else {
            "Your directive is now active. Stay consistent."
        }
        notifyDirective(context, directive, "DIRECTIVE STARTED: ${directive.title.uppercase()}", body)
    }

    fun showDirectiveDeadlineReminder(context: Context, directive: Directive, mode: JudgementMode) {
        val body = if (mode == JudgementMode.RUTHLESS) {
            "One hour left. Report your compliance before time runs out."
        } else {
            "One hour left. Remember to submit your daily report."
        }
        notifyDirective(context, directive, "DEADLINE APPROACHING: ${directive.title.uppercase()}", body)
    }

    fun showDirectiveFailed(
        context: Context,
        directive: Directive,
        mode: JudgementMode,
        consequenceSummary: String
    ) {
        val lead = com.thevercet.sever.domain.JudgeMessages.selectForSignal(
            signal = com.thevercet.sever.domain.JudgeSignal.STREAK_BROKEN,
            seed = directive.id.toLong() + DateUtils.localDayIndex(),
            mode = mode
        )
        val body = if (consequenceSummary.isNotBlank()) "$lead $consequenceSummary" else lead
        notifyDirective(context, directive, "DIRECTIVE FAILED: ${directive.title.uppercase()}", body)
    }

    fun showDirectiveCompleted(context: Context, directive: Directive, mode: JudgementMode) {
        val body = com.thevercet.sever.domain.JudgeMessages.selectForSignal(
            signal = com.thevercet.sever.domain.JudgeSignal.STREAK_MAINTAINED,
            seed = directive.id.toLong() + DateUtils.localDayIndex(),
            mode = mode
        )
        notifyDirective(context, directive, "DIRECTIVE COMPLETED: ${directive.title.uppercase()}", body)
    }

    fun showJudgeVerdict(
        context: Context,
        notificationIdKey: String,
        title: String,
        body: String
    ) {
        if (!canPostNotifications(context)) return
        val notificationId = DIRECTIVE_NOTIFICATION_BASE + stableId(notificationIdKey)
        val builder = NotificationCompat.Builder(context, DIRECTIVE_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_sever_logo)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, builder.build())
    }

    private fun notifyDirective(context: Context, directive: Directive, title: String, body: String) {
        showJudgeVerdict(context, "directive-${directive.id}", title, body)
    }

    private fun canPostNotifications(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun stableId(value: String): Int {
        return (value.hashCode() and 0x7FFFFFFF) % 900
    }

    private fun getDaysRemainingInYear(): Int {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val daysInYear = if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 366 else 365
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        return daysInYear - dayOfYear
    }
}

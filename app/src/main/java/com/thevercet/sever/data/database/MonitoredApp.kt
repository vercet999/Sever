package com.thevercet.sever.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

const val FIFTEEN_MINUTES_IN_MILLIS = 15 * 60 * 1000L

@Entity(tableName = "monitored_apps")
data class MonitoredApp(
    @PrimaryKey val packageName: String,
    val appName: String,
    val dailyLimit: Long = FIFTEEN_MINUTES_IN_MILLIS,
    var usageToday: Long = 0L,
    var lastResetDate: Long = System.currentTimeMillis(),
    var lastOverrideDate: Long = 0L // Tracks the last time an override was granted
)
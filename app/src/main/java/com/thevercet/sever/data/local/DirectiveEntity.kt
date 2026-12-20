package com.thevercet.sever.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "directives")
data class Directive(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val directiveClass: DirectiveClass,
    val threatLevel: ThreatLevel,
    val createdAt: Long,
    val startTime: Long,
    val deadline: Long,
    val currentDayStreak: Int = 0,
    val currentWeekStreak: Int = 0,
    val totalSuccesses: Int = 0,
    val totalFailures: Int = 0,
    val status: DirectiveStatus,
    val performanceLog: List<Boolean> = emptyList(),
    @ColumnInfo(defaultValue = "0") val lastReportDay: Long = 0L,
    @ColumnInfo(defaultValue = "0") val deadlineReminderSent: Boolean = false
)

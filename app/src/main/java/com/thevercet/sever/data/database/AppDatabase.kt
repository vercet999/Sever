package com.thevercet.sever.data.database

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.thevercet.sever.data.local.DailyReport
import com.thevercet.sever.data.local.Directive
import com.thevercet.sever.data.local.SiteSeverance
import com.thevercet.sever.judge.data.JudgeDao
import com.thevercet.sever.judge.data.JudgeEventEntity
import com.thevercet.sever.judge.data.JudgeHistoryEntity
import com.thevercet.sever.judge.data.JudgeMessageEntity
import com.thevercet.sever.judge.data.JudgeMilestoneRecordEntity
import com.thevercet.sever.judge.data.JudgeSettingsEntity
import com.thevercet.sever.reality.data.RealityCheckDao
import com.thevercet.sever.reality.data.RealityCheckHistoryEntity
import com.thevercet.sever.reality.data.RealityCheckMessageEntity
import com.thevercet.sever.reality.data.RealityCheckSettingsEntity

@Database(
    entities = [
        MonitoredApp::class,
        Directive::class,
        SiteSeverance::class,
        DailyReport::class,
        JudgeSettingsEntity::class,
        JudgeMessageEntity::class,
        JudgeHistoryEntity::class,
        JudgeEventEntity::class,
        JudgeMilestoneRecordEntity::class,
        RealityCheckSettingsEntity::class,
        RealityCheckMessageEntity::class,
        RealityCheckHistoryEntity::class
    ],
    version = 10
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun monitoredAppDao(): MonitoredAppDao
    abstract fun directiveDao(): DirectiveDao
    abstract fun siteSeveranceDao(): SiteSeveranceDao
    abstract fun dailyReportDao(): DailyReportDao
    abstract fun judgeDao(): JudgeDao
    abstract fun realityCheckDao(): RealityCheckDao
}

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("DROP TABLE IF EXISTS directives")
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS directives (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                title TEXT NOT NULL,
                description TEXT NOT NULL,
                directiveClass TEXT NOT NULL,
                threatLevel TEXT NOT NULL,
                createdAt INTEGER NOT NULL,
                startTime INTEGER NOT NULL,
                deadline INTEGER NOT NULL,
                currentDayStreak INTEGER NOT NULL DEFAULT 0,
                currentWeekStreak INTEGER NOT NULL DEFAULT 0,
                totalSuccesses INTEGER NOT NULL DEFAULT 0,
                totalFailures INTEGER NOT NULL DEFAULT 0,
                status TEXT NOT NULL,
                performanceLog TEXT NOT NULL
            )
        """.trimIndent())
    }
}

val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE directives ADD COLUMN lastReportDay INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE directives ADD COLUMN deadlineReminderSent INTEGER NOT NULL DEFAULT 0")
    }
}

val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS site_severances (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                domain TEXT NOT NULL,
                createdAt INTEGER NOT NULL,
                duration INTEGER NOT NULL,
                expiresAt INTEGER NOT NULL
            )
        """.trimIndent())
    }
}

val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("UPDATE directives SET directiveClass = 'PHYSICAL' WHERE directiveClass = 'KINETIC'")
        db.execSQL("UPDATE directives SET directiveClass = 'MENTAL' WHERE directiveClass = 'COGNITIVE'")
        db.execSQL("UPDATE directives SET directiveClass = 'PROFESSIONAL' WHERE directiveClass = 'PROTOCOL'")
        db.execSQL("UPDATE directives SET directiveClass = 'FINANCIAL' WHERE directiveClass = 'ACQUISITION'")
        db.execSQL("UPDATE directives SET directiveClass = 'SOCIAL' WHERE directiveClass = 'WELLNESS'")

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS daily_reports (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                directiveId INTEGER NOT NULL,
                cycleDate INTEGER NOT NULL,
                submittedAt INTEGER NOT NULL,
                result TEXT NOT NULL,
                FOREIGN KEY(directiveId) REFERENCES directives(id) ON UPDATE NO ACTION ON DELETE CASCADE
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_daily_reports_directiveId ON daily_reports(directiveId)")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_daily_reports_directiveId_cycleDate ON daily_reports(directiveId, cycleDate)")

        val now = System.currentTimeMillis()
        val cursor = db.query("SELECT id, performanceLog, lastReportDay FROM directives WHERE lastReportDay > 0")
        cursor.use {
            val idIdx = it.getColumnIndexOrThrow("id")
            val logIdx = it.getColumnIndexOrThrow("performanceLog")
            val lastDayIdx = it.getColumnIndexOrThrow("lastReportDay")
            val tokenRegex = Regex("true|false", RegexOption.IGNORE_CASE)
            while (it.moveToNext()) {
                val directiveId = it.getInt(idIdx)
                val lastDay = it.getLong(lastDayIdx)
                val rawLog = it.getString(logIdx).orEmpty()
                val entries = tokenRegex.findAll(rawLog)
                    .map { match -> match.value.equals("true", ignoreCase = true) }
                    .toList()
                val size = entries.size
                entries.forEachIndexed { index, succeeded ->
                    val cycleDate = lastDay - (size - 1 - index)
                    val values = ContentValues().apply {
                        put("directiveId", directiveId)
                        put("cycleDate", cycleDate)
                        put("submittedAt", now)
                        put("result", if (succeeded) "SUCCESS" else "FAILURE")
                    }
                    db.insert("daily_reports", SQLiteDatabase.CONFLICT_IGNORE, values)
                }
            }
        }
    }
}

val MIGRATION_8_9 = object : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS judge_settings (
                id INTEGER NOT NULL,
                intensity TEXT NOT NULL,
                notificationsEnabled INTEGER NOT NULL,
                updatedAt INTEGER NOT NULL,
                PRIMARY KEY(id)
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS judge_messages (
                id TEXT NOT NULL,
                text TEXT NOT NULL,
                eventType TEXT NOT NULL,
                intensity TEXT NOT NULL,
                directiveClass TEXT,
                threatLevel TEXT,
                priority TEXT NOT NULL,
                enabled INTEGER NOT NULL,
                failurePattern TEXT,
                milestoneDays INTEGER,
                scoreStanding TEXT,
                PRIMARY KEY(id)
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_judge_messages_eventType_intensity ON judge_messages(eventType, intensity)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_judge_messages_enabled ON judge_messages(enabled)")

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS judge_history (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                eventId TEXT NOT NULL,
                messageId TEXT NOT NULL,
                messageText TEXT NOT NULL,
                directiveId INTEGER,
                eventType TEXT NOT NULL,
                displayedAt INTEGER NOT NULL,
                intensity TEXT NOT NULL,
                priority TEXT NOT NULL
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_judge_history_directiveId ON judge_history(directiveId)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_judge_history_displayedAt ON judge_history(displayedAt)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_judge_history_messageId ON judge_history(messageId)")

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS judge_events (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                eventId TEXT NOT NULL,
                eventType TEXT NOT NULL,
                directiveId INTEGER,
                occurredAt INTEGER NOT NULL,
                eventData TEXT NOT NULL
            )
        """.trimIndent())
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_judge_events_eventId ON judge_events(eventId)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_judge_events_directiveId ON judge_events(directiveId)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_judge_events_occurredAt ON judge_events(occurredAt)")

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS judge_milestones (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                directiveId INTEGER NOT NULL,
                milestoneDays INTEGER NOT NULL,
                triggeredAt INTEGER NOT NULL
            )
        """.trimIndent())
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_judge_milestones_directiveId_milestoneDays ON judge_milestones(directiveId, milestoneDays)")
    }
}

val MIGRATION_9_10 = object : Migration(9, 10) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS reality_check_settings (
                id INTEGER NOT NULL,
                enabled INTEGER NOT NULL,
                interval TEXT NOT NULL,
                customIntervalMinutes INTEGER NOT NULL,
                timeBasedEnabled INTEGER NOT NULL,
                usageBasedEnabled INTEGER NOT NULL,
                directiveBasedEnabled INTEGER NOT NULL,
                systemBasedEnabled INTEGER NOT NULL,
                notificationsEnabled INTEGER NOT NULL,
                inAppEnabled INTEGER NOT NULL,
                quietPeriodEnabled INTEGER NOT NULL,
                quietPeriodStartMinutes INTEGER NOT NULL,
                quietPeriodEndMinutes INTEGER NOT NULL,
                aggregateUsageThresholdMinutes INTEGER NOT NULL,
                updatedAt INTEGER NOT NULL,
                PRIMARY KEY(id)
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS reality_check_messages (
                id TEXT NOT NULL,
                text TEXT NOT NULL,
                eventType TEXT NOT NULL,
                communicationStyle TEXT NOT NULL,
                priority TEXT NOT NULL,
                enabled INTEGER NOT NULL,
                usageThreshold INTEGER,
                directiveStatus TEXT,
                severity TEXT,
                applicableCategory TEXT,
                PRIMARY KEY(id)
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_reality_check_messages_eventType_communicationStyle ON reality_check_messages(eventType, communicationStyle)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_reality_check_messages_enabled ON reality_check_messages(enabled)")

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS reality_check_history (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                eventId TEXT NOT NULL,
                messageId TEXT NOT NULL,
                messageText TEXT NOT NULL,
                eventType TEXT NOT NULL,
                communicationStyle TEXT NOT NULL,
                priority TEXT NOT NULL,
                generatedAt INTEGER NOT NULL,
                acknowledgedAt INTEGER,
                relatedDirectiveId INTEGER
            )
        """.trimIndent())
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_reality_check_history_eventId ON reality_check_history(eventId)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_reality_check_history_generatedAt ON reality_check_history(generatedAt)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_reality_check_history_relatedDirectiveId ON reality_check_history(relatedDirectiveId)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_reality_check_history_acknowledgedAt ON reality_check_history(acknowledgedAt)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_reality_check_history_messageId ON reality_check_history(messageId)")
    }
}

package com.thevercet.sever.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.thevercet.sever.data.local.Directive
import com.thevercet.sever.data.local.SiteSeverance

@Database(entities = [MonitoredApp::class, Directive::class, SiteSeverance::class], version = 7)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun monitoredAppDao(): MonitoredAppDao
    abstract fun directiveDao(): DirectiveDao
    abstract fun siteSeveranceDao(): SiteSeveranceDao
}

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Drop old table and create new one to match the new schema requirements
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

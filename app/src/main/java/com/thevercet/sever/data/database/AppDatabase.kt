package com.thevercet.sever.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.thevercet.sever.data.local.DirectiveEntity

@Database(entities = [MonitoredApp::class, DirectiveEntity::class], version = 4)
abstract class AppDatabase : RoomDatabase() {
    abstract fun monitoredAppDao(): MonitoredAppDao
    abstract fun directiveDao(): DirectiveDao
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE monitored_apps ADD COLUMN overrideUsed INTEGER NOT NULL DEFAULT 0")
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS directives (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                title TEXT NOT NULL,
                note TEXT NOT NULL,
                category TEXT NOT NULL,
                threatLevel TEXT NOT NULL,
                startImmediately INTEGER NOT NULL,
                startDateTime INTEGER,
                deadlineDateTime INTEGER NOT NULL,
                status TEXT NOT NULL DEFAULT 'ACTIVE',
                createdAt INTEGER NOT NULL
            )
        """.trimIndent())
    }
}

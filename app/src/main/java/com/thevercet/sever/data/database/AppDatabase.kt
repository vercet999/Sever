package com.thevercet.sever.data.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [MonitoredApp::class], version = 2)
abstract class AppDatabase : RoomDatabase() {
    abstract fun monitoredAppDao(): MonitoredAppDao
}
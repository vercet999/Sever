package com.thevercet.sever.data.repository

import com.thevercet.sever.data.database.MonitoredApp
import com.thevercet.sever.data.database.MonitoredAppDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class MonitoredAppRepository @Inject constructor(
    private val monitoredAppDao: MonitoredAppDao
) {
    fun getAllApps(): Flow<List<MonitoredApp>> {
        return monitoredAppDao.getAllApps()
    }

    suspend fun getApp(packageName: String): MonitoredApp? {
        return monitoredAppDao.getApp(packageName)
    }

    suspend fun insertApp(app: MonitoredApp) {
        monitoredAppDao.insertApp(app)
    }

    suspend fun updateApp(app: MonitoredApp) {
        monitoredAppDao.updateApp(app)
    }

    suspend fun deleteApp(app: MonitoredApp) {
        monitoredAppDao.deleteApp(app)
    }

    suspend fun grantOverrideTime(packageName: String, overrideMinutes: Long = 5) {
        val app = getApp(packageName)
        if (app != null && !app.overrideUsed) {
            val overrideMillis = overrideMinutes * 60 * 1000
            val newUsage = app.usageToday - overrideMillis
            updateApp(app.copy(usageToday = newUsage.coerceAtLeast(0), overrideUsed = true))
        }
    }

    suspend fun resetAllOverrides() {
        val apps = monitoredAppDao.getAllApps().first()
        apps.forEach { app ->
            if (app.overrideUsed) {
                updateApp(app.copy(overrideUsed = false))
            }
        }
    }
}
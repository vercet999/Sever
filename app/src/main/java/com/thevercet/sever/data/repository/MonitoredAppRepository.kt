package com.thevercet.sever.data.repository

import com.thevercet.sever.data.database.MonitoredApp
import com.thevercet.sever.data.database.MonitoredAppDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class MonitoredAppRepository @Inject constructor(
    private val monitoredAppDao: MonitoredAppDao,
    private val settingsRepository: SettingsRepository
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

    suspend fun grantOverrideTime(packageName: String, overrideMinutes: Long = 5): Boolean {
        if (settingsRepository.isOverrideBlocked() || settingsRepository.isLockdownActive()) return false
        val app = getApp(packageName) ?: return false
        if (app.overrideUsed) return false
        val overrideMillis = overrideMinutes * 60 * 1000
        val newUsage = app.usageToday - overrideMillis
        updateApp(app.copy(usageToday = newUsage.coerceAtLeast(0), overrideUsed = true))
        return true
    }

    suspend fun addUsagePenalty(penaltyMinutes: Int) {
        if (penaltyMinutes <= 0) return
        val penaltyMillis = penaltyMinutes * 60_000L
        monitoredAppDao.getAllApps().first().forEach { app ->
            val newUsage = (app.usageToday + penaltyMillis).coerceAtMost(app.dailyLimit)
            if (newUsage != app.usageToday) {
                updateApp(app.copy(usageToday = newUsage))
            }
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

    suspend fun updateDailyLimit(packageName: String, dailyLimitMillis: Long) {
        val app = getApp(packageName) ?: return
        updateApp(app.copy(dailyLimit = dailyLimitMillis.coerceAtLeast(60_000L)))
    }

    suspend fun setAllDailyLimits(dailyLimitMillis: Long) {
        val limit = dailyLimitMillis.coerceAtLeast(60_000L)
        monitoredAppDao.getAllApps().first().forEach { app ->
            if (app.dailyLimit != limit) {
                updateApp(app.copy(dailyLimit = limit))
            }
        }
    }
}
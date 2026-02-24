package com.thevercet.sever.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.thevercet.sever.data.database.FIFTEEN_MINUTES_IN_MILLIS
import com.thevercet.sever.data.repository.MonitoredAppRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class ResetUsageWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: MonitoredAppRepository
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val allApps = repository.getAllApps().first()
            val now = System.currentTimeMillis()
            for (app in allApps) {
                repository.updateApp(app.copy(
                    usageToday = 0,
                    dailyLimit = FIFTEEN_MINUTES_IN_MILLIS, // Reset limit back to default 15 minutes
                    lastResetDate = now,
                    overrideUsed = false
                ))
            }
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}
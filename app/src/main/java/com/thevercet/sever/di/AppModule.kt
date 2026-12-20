package com.thevercet.sever.di

import android.content.Context
import androidx.work.WorkManager
import com.thevercet.sever.data.database.DailyReportDao
import com.thevercet.sever.data.database.DirectiveDao
import com.thevercet.sever.data.repository.DirectiveRepository
import com.thevercet.sever.data.repository.SettingsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideWorkManager(@ApplicationContext context: Context): WorkManager {
        return WorkManager.getInstance(context)
    }

    @Provides
    @Singleton
    fun provideDirectiveRepository(
        directiveDao: DirectiveDao,
        dailyReportDao: DailyReportDao
    ): DirectiveRepository {
        return DirectiveRepository(directiveDao, dailyReportDao)
    }

    @Provides
    @Singleton
    fun provideSettingsRepository(@ApplicationContext context: Context): SettingsRepository {
        return SettingsRepository.create(context)
    }
}

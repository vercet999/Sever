package com.thevercet.sever.di

import android.content.Context
import androidx.room.Room
import com.thevercet.sever.data.database.AppDatabase
import com.thevercet.sever.data.database.DailyReportDao
import com.thevercet.sever.data.database.DirectiveDao
import com.thevercet.sever.data.database.MIGRATION_4_5
import com.thevercet.sever.data.database.MIGRATION_5_6
import com.thevercet.sever.data.database.MIGRATION_6_7
import com.thevercet.sever.data.database.MIGRATION_7_8
import com.thevercet.sever.data.database.MIGRATION_8_9
import com.thevercet.sever.data.database.MIGRATION_9_10
import com.thevercet.sever.data.database.MonitoredAppDao
import com.thevercet.sever.data.database.SiteSeveranceDao
import com.thevercet.sever.judge.data.JudgeDao
import com.thevercet.sever.reality.data.RealityCheckDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "sever-database"
        )
            .addMigrations(MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10)
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideMonitoredAppDao(appDatabase: AppDatabase): MonitoredAppDao {
        return appDatabase.monitoredAppDao()
    }

    @Provides
    @Singleton
    fun provideDirectiveDao(appDatabase: AppDatabase): DirectiveDao {
        return appDatabase.directiveDao()
    }

    @Provides
    @Singleton
    fun provideDailyReportDao(appDatabase: AppDatabase): DailyReportDao {
        return appDatabase.dailyReportDao()
    }

    @Provides
    @Singleton
    fun provideSiteSeveranceDao(appDatabase: AppDatabase): SiteSeveranceDao {
        return appDatabase.siteSeveranceDao()
    }

    @Provides
    @Singleton
    fun provideJudgeDao(appDatabase: AppDatabase): JudgeDao {
        return appDatabase.judgeDao()
    }

    @Provides
    @Singleton
    fun provideRealityCheckDao(appDatabase: AppDatabase): RealityCheckDao {
        return appDatabase.realityCheckDao()
    }
}

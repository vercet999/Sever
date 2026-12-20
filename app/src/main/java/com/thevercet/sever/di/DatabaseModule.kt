package com.thevercet.sever.di

import android.content.Context
import androidx.room.Room
import com.thevercet.sever.data.database.AppDatabase
import com.thevercet.sever.data.database.DirectiveDao
import com.thevercet.sever.data.database.MIGRATION_4_5
import com.thevercet.sever.data.database.MIGRATION_5_6
import com.thevercet.sever.data.database.MIGRATION_6_7
import com.thevercet.sever.data.database.MonitoredAppDao
import com.thevercet.sever.data.database.SiteSeveranceDao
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
            .addMigrations(MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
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
    fun provideSiteSeveranceDao(appDatabase: AppDatabase): SiteSeveranceDao {
        return appDatabase.siteSeveranceDao()
    }
}
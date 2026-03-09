package com.thevercet.sever.di

import android.content.Context
import androidx.room.Room
import com.thevercet.sever.data.database.AppDatabase
import com.thevercet.sever.data.database.DirectiveDao
import com.thevercet.sever.data.database.MIGRATION_2_3
import com.thevercet.sever.data.database.MIGRATION_3_4
import com.thevercet.sever.data.database.MonitoredAppDao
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
        .addMigrations(MIGRATION_2_3, MIGRATION_3_4)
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
}

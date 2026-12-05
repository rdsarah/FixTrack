package com.example.fixtrack_final.di

import android.content.Context
import androidx.room.Room
import com.example.fixtrack_final.database.FixTrackDatabase
import com.example.fixtrack_final.database.dao.MaintenanceRequestDao
import com.example.fixtrack_final.database.dao.PropertyDao
import com.example.fixtrack_final.database.dao.UserDao
import com.example.fixtrack_final.repository.MaintenanceRequestRepository
import com.example.fixtrack_final.repository.MaintenanceRequestRepositoryImpl
import com.example.fixtrack_final.repository.PropertyRepository
import com.example.fixtrack_final.repository.PropertyRepositoryImpl
import com.example.fixtrack_final.repository.UserRepository
import com.example.fixtrack_final.repository.UserRepositoryImpl
import dagger.Binds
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
    fun provideFixTrackDatabase(
        @ApplicationContext context: Context
    ): FixTrackDatabase {
        return Room.databaseBuilder(
            context,
            FixTrackDatabase::class.java,
            "fixtrack_database.db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    fun provideUserDao(database: FixTrackDatabase): UserDao {
        return database.userDao()
    }

    @Provides
    fun provideMaintenanceRequestDao(database: FixTrackDatabase): MaintenanceRequestDao {
        return database.maintenanceRequestDao()
    }

    @Provides
    fun providePropertyDao(database: FixTrackDatabase): PropertyDao {
        return database.propertyDao()
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        impl: UserRepositoryImpl
    ): UserRepository

    @Binds
    @Singleton
    abstract fun bindMaintenanceRequestRepository(
        impl: MaintenanceRequestRepositoryImpl
    ): MaintenanceRequestRepository

    @Binds
    @Singleton
    abstract fun bindPropertyRepository(
        impl: PropertyRepositoryImpl
    ): PropertyRepository
}

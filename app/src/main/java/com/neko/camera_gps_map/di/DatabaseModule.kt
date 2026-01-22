package com.neko.camera_gps_map.di


import android.content.Context
import androidx.room.Room
import com.neko.camera_gps_map.BuildConfig
import com.neko.camera_gps_map.data.db.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class DatabaseModule {
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        val database = Room.databaseBuilder(context, AppDatabase::class.java, BuildConfig.APPLICATION_ID)
            .fallbackToDestructiveMigration(false).build()
        return database
    }


    @Singleton
    @Provides
    fun provideCollectionDao(themeDatabase: AppDatabase) = themeDatabase.collectionDao

}
package com.project.my_way_pro_kotlin.di

import android.content.Context
import androidx.room.Room
import com.project.my_way_pro_kotlin.data.local.database.AppDatabase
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
            context.applicationContext,
            AppDatabase::class.java,
            "habits_database"
        ).build()
    }
    
    @Provides
    fun provideHabitDao(database: AppDatabase) = database.habitDao()
    
    @Provides
    fun provideHabitCompletionDao(database: AppDatabase) = database.habitCompletionDao()
}


package com.project.my_way_pro_kotlin.di

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.authDataStore by preferencesDataStore(name = "auth_prefs")

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {
    // DataStore is accessed directly through Context extension property
}


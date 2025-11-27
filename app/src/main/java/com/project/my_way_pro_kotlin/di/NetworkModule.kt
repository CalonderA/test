package com.project.my_way_pro_kotlin.di

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.project.my_way_pro_kotlin.data.api.SupabaseApi
import com.project.my_way_pro_kotlin.data.local.prefs.AuthPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    
    private const val BASE_URL = "https://zokgevchulkwukefxtdv.supabase.co/"
    const val API_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Inpva2dldmNodWxrd3VrZWZ4dGR2Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjIzNTA4OTksImV4cCI6MjA3NzkyNjg5OX0.mqngoB2s7fHKcNVNBTMoElK-sGDrv4pTy9GayeBo-_g"
    
    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .setLenient()
            .create()
    }
    
    @Provides
    @Singleton
    fun provideAuthInterceptor(authPreferences: AuthPreferences): Interceptor {
        return Interceptor { chain ->
            val originalRequest = chain.request()
            
            // Получаем токен синхронно (для интерцептора это нормально)
            val accessToken = runBlocking {
                authPreferences.getAccessToken()
            }
            
            val requestBuilder = originalRequest.newBuilder()
                .header("apikey", API_KEY)
                .header("Content-Type", "application/json")
            
            // Добавляем Authorization только если есть токен
            if (accessToken != null && !accessToken.isEmpty()) {
                requestBuilder.header("Authorization", "Bearer $accessToken")
            }
            
            val request = requestBuilder.build()
            chain.proceed(request)
        }
    }
    
    @Provides
    @Singleton
    fun provideOkHttpClient(authInterceptor: Interceptor): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor()
        loggingInterceptor.level = HttpLoggingInterceptor.Level.BASIC // Уменьшаем логирование
        
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(10, TimeUnit.SECONDS) // Таймаут подключения
            .readTimeout(15, TimeUnit.SECONDS) // Таймаут чтения
            .writeTimeout(15, TimeUnit.SECONDS) // Таймаут записи
            .retryOnConnectionFailure(true) // Повтор при ошибке
            .build()
    }
    
    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, gson: Gson): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }
    
    @Provides
    @Singleton
    fun provideSupabaseApi(retrofit: Retrofit): SupabaseApi {
        return retrofit.create(SupabaseApi::class.java)
    }
}


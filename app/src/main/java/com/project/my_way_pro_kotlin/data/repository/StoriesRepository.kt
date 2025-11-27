package com.project.my_way_pro_kotlin.data.repository

import android.util.Log
import com.project.my_way_pro_kotlin.data.api.SupabaseApi
import com.project.my_way_pro_kotlin.data.api.models.Story
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StoriesRepository @Inject constructor(
    private val api: SupabaseApi
) {
    private val tag = "StoriesRepository"

    suspend fun getStories(): Result<List<Story>> {
        return try {
            Log.d(tag, "Requesting stories from Supabase...")
            val response = api.getStories(
                select = "*",
                order = "id.desc"
            )
            Log.d(
                tag,
                "Stories response: isSuccessful=${response.isSuccessful}, code=${response.code()}"
            )

            val body = response.body()
            return if (response.isSuccessful && body != null) {
                Log.d(tag, "Stories loaded from API, count=${body.size}")
                Result.success(body)
            } else {
                val errorMsg = "Failed to load stories: code=${response.code()}, errorBody=${response.errorBody()?.string()}"
                Log.e(tag, errorMsg)
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Log.e(tag, "Exception while loading stories", e)
            Result.failure(e)
        }
    }
}


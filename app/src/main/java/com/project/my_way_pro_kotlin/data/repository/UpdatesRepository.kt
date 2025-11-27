package com.project.my_way_pro_kotlin.data.repository

import com.project.my_way_pro_kotlin.data.api.SupabaseApi
import com.project.my_way_pro_kotlin.data.api.models.AppUpdate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UpdatesRepository @Inject constructor(
    private val api: SupabaseApi
) {
    suspend fun fetchLatest(): AppUpdate? {
        return try {
            val response = api.getLatestAppUpdate(select = "*", order = "version_code.desc", limit = 1)
            if (response.isSuccessful) {
                response.body().orEmpty().firstOrNull()
            } else null
        } catch (_: Exception) {
            null
        }
    }
}

package com.project.my_way_pro_kotlin.data.api.models

import com.google.gson.annotations.SerializedName

data class Habit(
    @SerializedName("id")
    val id: String? = null,
    
    @SerializedName("user_id")
    val userId: String? = null,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("created_at")
    val createdAt: String? = null,
    
    @SerializedName("updated_at")
    val updatedAt: String? = null,
    
    // Local field for completion dates
    val completionDates: List<String> = emptyList()
)

data class HabitCompletion(
    @SerializedName("id")
    val id: String? = null,
    
    @SerializedName("habit_id")
    val habitId: String? = null,
    
    @SerializedName("completion_date")
    val completionDate: String? = null,
    
    @SerializedName("created_at")
    val createdAt: String? = null
)


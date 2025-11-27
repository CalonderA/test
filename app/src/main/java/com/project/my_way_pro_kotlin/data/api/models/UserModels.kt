package com.project.my_way_pro_kotlin.data.api.models

import com.google.gson.annotations.SerializedName

data class UserProfile(
    @SerializedName("id")
    val id: String? = null,
    
    @SerializedName("email")
    val email: String? = null,
    
    @SerializedName("full_name")
    val fullName: String? = null,
    
    @SerializedName("avatar_url")
    val avatarUrl: String? = null,
    
    @SerializedName("phone")
    val phone: String? = null,
    
    @SerializedName("points")
    val points: Int = 0,
    
    @SerializedName("level")
    val level: Int = 1,
    
    @SerializedName("created_at")
    val createdAt: String? = null,
    
    @SerializedName("updated_at")
    val updatedAt: String? = null
)


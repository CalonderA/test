package com.project.my_way_pro_kotlin.data.api.models

import com.google.gson.annotations.SerializedName

data class Profession(
    @SerializedName("id")
    val id: String? = null,
    
    @SerializedName("name")
    val name: String? = null,
    
    @SerializedName("description")
    val description: String? = null,
    
    @SerializedName("icon")
    val icon: String? = null,
    
    @SerializedName("color")
    val color: String? = null,
    
    @SerializedName("is_active")
    val isActive: Boolean = true,
    
    @SerializedName("created_at")
    val createdAt: String? = null,
    
    @SerializedName("updated_at")
    val updatedAt: String? = null
)

data class Badge(
    @SerializedName("id")
    val id: String? = null,
    
    @SerializedName("code")
    val code: String? = null,
    
    @SerializedName("name")
    val name: String? = null,
    
    @SerializedName("description")
    val description: String? = null,
    
    @SerializedName("icon")
    val icon: String? = null,
    
    @SerializedName("color")
    val color: String? = null,
    
    @SerializedName("rarity")
    val rarity: String? = null,
    
    @SerializedName("image_url")
    val imageUrl: String? = null
)

data class UserBadge(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("user_id")
    val userId: String? = null,

    @SerializedName("badge_id")
    val badgeId: String? = null,

    @SerializedName("earned_at")
    val earnedAt: String? = null,

    @SerializedName("badge")
    val badge: Badge? = null
)

data class Event(
    @SerializedName("id")
    val id: String? = null,
    
    @SerializedName("title")
    val title: String? = null,
    
    @SerializedName("description")
    val description: String? = null,
    
    @SerializedName("website_url")
    val websiteUrl: String? = null,
    
    @SerializedName("image_url")
    val imageUrl: String? = null,
    
    @SerializedName("date")
    val date: String? = null,
    
    @SerializedName("location")
    val location: String? = null,
    
    @SerializedName("price")
    val price: String? = null,
    
    @SerializedName("is_active")
    val isActive: Boolean = true
)

data class Task(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("title")
    val title: String? = null,

    @SerializedName("description")
    val description: String? = null,

    @SerializedName("instruction")
    val instruction: String? = null,

    @SerializedName("tip")
    val tip: String? = null,

    @SerializedName("example")
    val example: String? = null,

    @SerializedName("points")
    val points: Int = 0,

    @SerializedName("type")
    val type: String? = null,

    @SerializedName("is_active")
    val isActive: Boolean = true
)

data class Level(
    @SerializedName("id")
    val id: String? = null,
    
    @SerializedName("level_number")
    val levelNumber: Int = 1,
    
    @SerializedName("points_required")
    val pointsRequired: Int = 0,
    
    @SerializedName("is_active")
    val isActive: Boolean = true
)

data class UserTask(
    @SerializedName("id")
    val id: String? = null,
    
    @SerializedName("user_id")
    val userId: String? = null,
    
    @SerializedName("task_id")
    val taskId: String? = null,
    
    @SerializedName("status")
    val status: String? = null, // "pending", "approved", "rejected"
    
    @SerializedName("answer")
    val answer: String? = null,
    
    @SerializedName("points_earned")
    val pointsEarned: Int? = null,
    
    @SerializedName("admin_comment")
    val adminComment: String? = null,
    
    @SerializedName("reviewed_by")
    val reviewedBy: String? = null,
    
    @SerializedName("reviewed_at")
    val reviewedAt: String? = null,
    
    @SerializedName("submitted_at")
    val submittedAt: String? = null,
    
    @SerializedName("created_at")
    val createdAt: String? = null,
    
    @SerializedName("updated_at")
    val updatedAt: String? = null
)

data class AppVersion(
    @SerializedName("id")
    val id: String? = null,
    
    @SerializedName("version_code")
    val versionCode: Int = 0,
    
    @SerializedName("version_name")
    val versionName: String? = null,
    
    @SerializedName("update_message")
    val updateMessage: String? = null,
    
    @SerializedName("download_url")
    val downloadUrl: String? = null,
    
    @SerializedName("apk_file_name")
    val apkFileName: String? = null,
    
    @SerializedName("is_required")
    val isRequired: Boolean = false
)

data class Story(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("title")
    val title: String? = null,

    // Картинка для кружка сториса (превью)
    @SerializedName("thumbnail_url")
    val thumbnailUrl: String? = null,

    // Основное изображение/фон при открытии сториса
    @SerializedName("image_url")
    val imageUrl: String? = null,

    // Текст внутри сториса (например, мотивационный текст)
    @SerializedName("text")
    val text: String? = null,

    // Необязательные цвета градиента фона (как строки #RRGGBB)
    @SerializedName("gradient_start")
    val gradientStart: String? = null,

    @SerializedName("gradient_end")
    val gradientEnd: String? = null,

    @SerializedName("is_active")
    val isActive: Boolean = true,

    @SerializedName("created_at")
    val createdAt: String? = null
)

data class UserTaskSubmission(
    @SerializedName("user_id")
    val userId: String,

    @SerializedName("task_id")
    val taskId: String,

    @SerializedName("answer")
    val answer: String,

    @SerializedName("points_earned")
    val pointsEarned: Int,

    @SerializedName("status")
    val status: String = "pending"
)


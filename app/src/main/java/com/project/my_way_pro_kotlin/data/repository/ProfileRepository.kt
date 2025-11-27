package com.project.my_way_pro_kotlin.data.repository

import com.project.my_way_pro_kotlin.data.api.SupabaseApi
import com.project.my_way_pro_kotlin.data.api.models.Level
import com.project.my_way_pro_kotlin.data.api.models.UserBadge
import com.project.my_way_pro_kotlin.data.api.models.UserTask
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepository @Inject constructor(
    private val api: SupabaseApi
) {
    suspend fun getLevels(): Result<List<Level>> {
        return try {
            val response = api.getLevels(
                select = "*",
                order = "points_required.asc",
                isActiveFilter = "eq.true"
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to load levels: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getUserTasks(userId: String): Result<List<UserTask>> {
        return try {
            val response = api.getUserTasks(
                eqFilter = "eq.$userId",
                select = "*"
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to load user tasks: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserBadges(userId: String): Result<List<UserBadge>> {
        return try {
            val response = api.getUserBadges(
                eqFilter = "eq.$userId",
                select = "*,badge:badge_id(*)",
                order = "earned_at.desc"
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to load user badges: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun calculateTotalPoints(userTasks: List<UserTask>): Int {
        return userTasks
            .filter { it.status == "approved" && it.pointsEarned != null }
            .sumOf { it.pointsEarned ?: 0 }
    }
    
    data class LevelProgress(
        val currentLevel: Level?,
        val nextLevel: Level?,
        val currentPoints: Int,
        val progress: Int, // 0-100
        val pointsNeeded: Int
    )
    
    fun calculateLevelProgress(totalPoints: Int, levels: List<Level>): LevelProgress {
        if (levels.isEmpty()) {
            // Default level system
            val defaultLevel = when {
                totalPoints >= 900 -> 10
                totalPoints >= 800 -> 9
                totalPoints >= 700 -> 8
                totalPoints >= 600 -> 7
                totalPoints >= 500 -> 6
                totalPoints >= 400 -> 5
                totalPoints >= 300 -> 4
                totalPoints >= 200 -> 2
                else -> 1
            }
            val nextLevelPoints = when (defaultLevel) {
                10 -> 900
                9 -> 900
                8 -> 800
                7 -> 700
                6 -> 600
                5 -> 500
                4 -> 400
                2 -> 300
                else -> 200
            }
            val currentLevelPoints = when (defaultLevel) {
                10 -> 900
                9 -> 800
                8 -> 700
                7 -> 600
                6 -> 500
                5 -> 400
                4 -> 300
                2 -> 200
                else -> 0
            }
            val pointsNeeded = nextLevelPoints - totalPoints
            val progress = if (nextLevelPoints > currentLevelPoints) {
                ((totalPoints - currentLevelPoints).toFloat() / (nextLevelPoints - currentLevelPoints).toFloat() * 100).toInt().coerceIn(0, 100)
            } else {
                100
            }
            
            return LevelProgress(
                currentLevel = null,
                nextLevel = null,
                currentPoints = totalPoints,
                progress = progress,
                pointsNeeded = pointsNeeded.coerceAtLeast(0)
            )
        }
        
        val sortedLevels = levels.sortedBy { it.pointsRequired }
        
        var currentLevel: Level? = null
        var nextLevel: Level? = null
        
        for (i in sortedLevels.indices) {
            val level = sortedLevels[i]
            if (totalPoints >= level.pointsRequired) {
                currentLevel = level
                if (i + 1 < sortedLevels.size) {
                    nextLevel = sortedLevels[i + 1]
                }
            } else {
                break
            }
        }
        
        if (currentLevel == null && sortedLevels.isNotEmpty()) {
            currentLevel = sortedLevels[0]
            if (sortedLevels.size > 1) {
                nextLevel = sortedLevels[1]
            }
        }
        
        if (nextLevel == null) {
            // Max level
            return LevelProgress(
                currentLevel = currentLevel,
                nextLevel = null,
                currentPoints = totalPoints,
                progress = 100,
                pointsNeeded = 0
            )
        }
        
        val currentLevelPoints = currentLevel?.pointsRequired ?: 0
        val nextLevelPoints = nextLevel.pointsRequired
        val pointsInLevel = totalPoints - currentLevelPoints
        val pointsNeededForNext = nextLevelPoints - currentLevelPoints
        
        val progress = if (pointsNeededForNext > 0) {
            ((pointsInLevel.toFloat() / pointsNeededForNext.toFloat()) * 100).toInt().coerceIn(0, 100)
        } else {
            100
        }
        
        return LevelProgress(
            currentLevel = currentLevel,
            nextLevel = nextLevel,
            currentPoints = totalPoints,
            progress = progress,
            pointsNeeded = (nextLevelPoints - totalPoints).coerceAtLeast(0)
        )
    }
}


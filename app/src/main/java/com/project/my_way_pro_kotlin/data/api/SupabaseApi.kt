package com.project.my_way_pro_kotlin.data.api

import com.project.my_way_pro_kotlin.data.api.models.*
import retrofit2.Response
import retrofit2.http.*

interface SupabaseApi {
    
    // Auth endpoints
    @POST("auth/v1/signup")
    suspend fun signUp(
        @Header("Prefer") prefer: String = "return=representation",
        @Body request: SignUpRequest
    ): Response<AuthResponse>
    
    @POST("auth/v1/token?grant_type=password")
    suspend fun signIn(
        @Body request: SignInRequest
    ): Response<AuthResponse>
    
    @POST("auth/v1/otp")
    suspend fun sendOtp(
        @Body request: OtpRequest
    ): Response<Unit>
    
    @POST("auth/v1/verify")
    suspend fun verifyOtp(
        @Body request: VerifyOtpRequest
    ): Response<AuthResponse>
    
    // User Profile endpoints
    @GET("rest/v1/user_profiles")
    suspend fun getUserProfile(
        @Query("id") eqFilter: String,
        @Query("select") select: String = "*"
    ): Response<List<UserProfile>>
    
    @PATCH("rest/v1/user_profiles")
    suspend fun updateUserProfile(
        @Header("Prefer") prefer: String = "return=representation",
        @Query("id") eqFilter: String,
        @Body profile: UserProfile
    ): Response<List<UserProfile>>
    
    // Habit endpoints
    @GET("rest/v1/habits")
    suspend fun getHabits(
        @Query("user_id") eqFilter: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): Response<List<Habit>>
    
    @POST("rest/v1/habits")
    suspend fun createHabit(
        @Header("Prefer") prefer: String = "return=representation",
        @Body habit: Habit
    ): Response<List<Habit>>
    
    @PATCH("rest/v1/habits")
    suspend fun updateHabit(
        @Header("Prefer") prefer: String = "return=representation",
        @Query("id") eqFilter: String,
        @Body habit: Habit
    ): Response<Habit>
    
    @DELETE("rest/v1/habits")
    suspend fun deleteHabit(
        @Query("id") eqFilter: String
    ): Response<Unit>
    
    // Habit Completion endpoints
    @GET("rest/v1/habit_completions")
    suspend fun getHabitCompletions(
        @Query("habit_id") eqFilter: String,
        @Query("select") select: String = "*"
    ): Response<List<HabitCompletion>>
    
    @POST("rest/v1/habit_completions")
    suspend fun createHabitCompletion(
        @Header("Prefer") prefer: String = "return=representation",
        @Body completion: HabitCompletion
    ): Response<HabitCompletion>
    
    @DELETE("rest/v1/habit_completions")
    suspend fun deleteHabitCompletion(
        @Query("habit_id") habitIdEq: String,
        @Query("completion_date") dateEq: String
    ): Response<Unit>
    
    // Events endpoints
    @GET("rest/v1/events")
    suspend fun getEvents(
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): Response<List<Event>>
    
    // Professions endpoints
    @GET("rest/v1/professions")
    suspend fun getProfessions(
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.asc",
        @Query("is_active") isActiveFilter: String = "eq.true"
    ): Response<List<Profession>>

    // Tasks endpoints
    @GET("rest/v1/tasks")
    suspend fun getTasks(
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.asc",
        @Query("is_active") isActiveFilter: String = "eq.true"
    ): Response<List<Task>>
    
    // Levels endpoints
    @GET("rest/v1/levels")
    suspend fun getLevels(
        @Query("select") select: String = "*",
        @Query("order") order: String = "points_required.asc",
        @Query("is_active") isActiveFilter: String = "eq.true"
    ): Response<List<Level>>

    // Badges endpoints
    @GET("rest/v1/badges")
    suspend fun getBadges(
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.asc"
    ): Response<List<Badge>>

    @GET("rest/v1/user_badges")
    suspend fun getUserBadges(
        @Query("user_id") eqFilter: String,
        @Query("select") select: String = "*,badge:badge_id(*)",
        @Query("order") order: String = "earned_at.desc"
    ): Response<List<UserBadge>>

    // Stories endpoints
    @GET("rest/v1/stories")
    suspend fun getStories(
        @Query("select") select: String = "*",
        // используем id, который точно есть, чтобы не было ошибки, если нет created_at
        @Query("order") order: String = "id.desc"
    ): Response<List<Story>>
    
    // User Tasks endpoints
    @GET("rest/v1/user_tasks")
    suspend fun getUserTasks(
        @Query("user_id") eqFilter: String,
        @Query("select") select: String = "*"
    ): Response<List<UserTask>>

    @POST("rest/v1/user_tasks")
    suspend fun submitUserTask(
        @Header("Prefer") prefer: String = "return=representation",
        @Body submission: UserTaskSubmission
    ): Response<List<UserTask>>
}

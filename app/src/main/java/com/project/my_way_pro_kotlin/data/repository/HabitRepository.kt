package com.project.my_way_pro_kotlin.data.repository

import com.project.my_way_pro_kotlin.data.api.SupabaseApi
import com.project.my_way_pro_kotlin.data.api.models.Habit
import com.project.my_way_pro_kotlin.data.local.database.dao.HabitCompletionDao
import com.project.my_way_pro_kotlin.data.local.database.dao.HabitDao
import com.project.my_way_pro_kotlin.data.local.database.entities.HabitCompletionEntity
import com.project.my_way_pro_kotlin.data.local.database.entities.HabitEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HabitRepository @Inject constructor(
    private val habitDao: HabitDao,
    private val habitCompletionDao: HabitCompletionDao,
    private val api: SupabaseApi
) {
    
    suspend fun syncHabitsFromSupabase(userId: String): Result<Unit> {
        return try {
            val response = api.getHabits(
                eqFilter = "eq.$userId",
                select = "*",
                order = "created_at.desc"
            )
            
            if (response.isSuccessful && response.body() != null) {
                val habits = response.body()!!
                
                // Сохраняем в локальную БД
                habits.forEach { habit ->
                    val entity = HabitEntity(
                        id = habit.id?.toLongOrNull() ?: 0L,
                        userId = habit.userId ?: userId,
                        name = habit.name ?: "",
                        updatedAt = System.currentTimeMillis()
                    )
                    
                    if (entity.id == 0L) {
                        habitDao.insertHabit(entity)
                    } else {
                        habitDao.updateHabit(entity)
                    }
                    
                    // Синхронизируем completion dates
                    habit.completionDates?.forEach { date ->
                        val completion = HabitCompletionEntity(
                            habitId = entity.id,
                            completionDate = date
                        )
                        habitCompletionDao.insertCompletion(completion)
                    }
                }
                
                Result.success(Unit)
            } else {
                Result.failure(Exception("Ошибка загрузки привычек: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getHabitsWithCompletions(userId: String): List<Habit> {
        val entities = habitDao.getHabitsByUserId(userId)
        return entities.map { entity ->
            val completions = habitCompletionDao.getCompletionDatesByHabitId(entity.id)
            Habit(
                id = entity.id.toString(),
                userId = entity.userId,
                name = entity.name,
                completionDates = completions
            )
        }
    }
    
    fun getHabitsFlow(userId: String): Flow<List<HabitEntity>> {
        return habitDao.getHabitsByUserIdFlow(userId)
    }
    
    suspend fun getHabits(userId: String): List<Habit> {
        val entities = habitDao.getHabitsByUserId(userId)
        return entities.map { entity ->
            val completions = habitCompletionDao.getCompletionDatesByHabitId(entity.id)
            Habit(
                id = entity.id.toString(),
                userId = entity.userId,
                name = entity.name,
                completionDates = completions
            )
        }
    }
    
    suspend fun insertHabit(userId: String, name: String): Long {
        val entity = HabitEntity(
            userId = userId,
            name = name
        )
        return habitDao.insertHabit(entity)
    }
    
    suspend fun updateHabit(habit: Habit) {
        val entity = HabitEntity(
            id = habit.id?.toLongOrNull() ?: 0L,
            userId = habit.userId ?: "",
            name = habit.name,
            updatedAt = System.currentTimeMillis()
        )
        habitDao.updateHabit(entity)
    }
    
    suspend fun deleteHabit(habitId: Long) {
        habitCompletionDao.deleteCompletionsByHabitId(habitId)
        habitDao.deleteHabitById(habitId)
    }
    
    suspend fun toggleCompletion(habitId: Long, date: String, isCompleted: Boolean) {
        if (isCompleted) {
            val completion = HabitCompletionEntity(
                habitId = habitId,
                completionDate = date
            )
            habitCompletionDao.insertCompletion(completion)
        } else {
            habitCompletionDao.deleteCompletion(habitId, date)
        }
    }
    
    suspend fun createHabitInSupabase(habit: Habit): retrofit2.Response<List<Habit>> {
        return api.createHabit(habit = habit)
    }
    
    suspend fun deleteHabitFromSupabase(habitId: String): retrofit2.Response<Unit> {
        return api.deleteHabit(eqFilter = "eq.$habitId")
    }
    
    suspend fun createHabitCompletionInSupabase(habitId: String, date: String): retrofit2.Response<com.project.my_way_pro_kotlin.data.api.models.HabitCompletion> {
        val completion = com.project.my_way_pro_kotlin.data.api.models.HabitCompletion(
            id = null,
            habitId = habitId,
            completionDate = date
        )
        return api.createHabitCompletion(completion = completion)
    }
    
    suspend fun deleteHabitCompletionFromSupabase(habitId: String, date: String): retrofit2.Response<Unit> {
        return api.deleteHabitCompletion(
            habitIdEq = "eq.$habitId",
            dateEq = "eq.$date"
        )
    }
}


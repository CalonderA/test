package com.project.my_way_pro_kotlin.data.local.database.dao

import androidx.room.*
import com.project.my_way_pro_kotlin.data.local.database.entities.HabitCompletionEntity
import com.project.my_way_pro_kotlin.data.local.database.entities.HabitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun getHabitsByUserId(userId: String): List<HabitEntity>
    
    @Query("SELECT * FROM habits WHERE userId = :userId ORDER BY createdAt DESC")
    fun getHabitsByUserIdFlow(userId: String): Flow<List<HabitEntity>>
    
    @Query("SELECT * FROM habits WHERE id = :id")
    suspend fun getHabitById(id: Long): HabitEntity?
    
    @Insert
    suspend fun insertHabit(habit: HabitEntity): Long
    
    @Update
    suspend fun updateHabit(habit: HabitEntity)
    
    @Delete
    suspend fun deleteHabit(habit: HabitEntity)
    
    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabitById(id: Long)
    
    @Query("DELETE FROM habits WHERE userId = :userId")
    suspend fun deleteHabitsByUserId(userId: String)
}

@Dao
interface HabitCompletionDao {
    @Query("SELECT completionDate FROM habit_completions WHERE habitId = :habitId")
    suspend fun getCompletionDatesByHabitId(habitId: Long): List<String>
    
    @Insert
    suspend fun insertCompletion(completion: HabitCompletionEntity)
    
    @Query("DELETE FROM habit_completions WHERE habitId = :habitId AND completionDate = :date")
    suspend fun deleteCompletion(habitId: Long, date: String)
    
    @Query("DELETE FROM habit_completions WHERE habitId = :habitId")
    suspend fun deleteCompletionsByHabitId(habitId: Long)
}


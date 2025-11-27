package com.project.my_way_pro_kotlin.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.project.my_way_pro_kotlin.data.local.database.dao.HabitCompletionDao
import com.project.my_way_pro_kotlin.data.local.database.dao.HabitDao
import com.project.my_way_pro_kotlin.data.local.database.entities.HabitCompletionEntity
import com.project.my_way_pro_kotlin.data.local.database.entities.HabitEntity

@Database(
    entities = [HabitEntity::class, HabitCompletionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun habitCompletionDao(): HabitCompletionDao
}


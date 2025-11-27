package com.project.my_way_pro_kotlin.data.local.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String?,
    val imageUrl: String?,
    val dateTime: LocalDateTime,
    val endTime: LocalDateTime? = null,
    val location: String?,
    val latitude: Double?,
    val longitude: Double?,
    val price: Double,
    val participantsCount: Int,
    val isRegistrationOpen: Boolean,
    val organizer: String? = null,
    val category: String? = null,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)

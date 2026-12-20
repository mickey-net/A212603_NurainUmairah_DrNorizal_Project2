package com.example.a212603_NurainUmairah_drnorizal_Lab5.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true)
    val notificationId: Int = 0,

    val userId: Int,

    val title: String,
    val message: String,
    val type: String,

    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
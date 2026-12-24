
package com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "notifications")
data class NotificationEntity(

    @PrimaryKey
    val notificationId: String = UUID.randomUUID().toString(),
    val userId: Int,
    val firebaseUid: String? = null,
    val title: String,
    val message: String,
    val type: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

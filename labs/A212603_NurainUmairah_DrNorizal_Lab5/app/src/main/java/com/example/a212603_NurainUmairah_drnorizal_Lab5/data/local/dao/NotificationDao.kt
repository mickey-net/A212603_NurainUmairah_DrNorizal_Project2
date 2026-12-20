package com.example.a212603_NurainUmairah_drnorizal_Lab5.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.local.entity.NotificationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {

    // Get notifications belonging to a specific user
    @Query("""
        SELECT * FROM notifications
        WHERE userId = :userId
        ORDER BY timestamp DESC
    """)
    fun getAllNotifications(userId: Int): Flow<List<NotificationEntity>>

    // Count unread notifications for a specific user
    @Query("""
        SELECT COUNT(*) FROM notifications
        WHERE userId = :userId AND isRead = 0
    """)
    fun getUnreadCount(userId: Int): Flow<Int>

    // Insert notification
    @Insert
    suspend fun insertNotification(notification: NotificationEntity)

    // Mark notification as read (only its owner)
    @Query("""
        UPDATE notifications
        SET isRead = 1
        WHERE notificationId = :notificationId
        AND userId = :userId
    """)
    suspend fun markAsRead(notificationId: Int, userId: Int)

    // Delete specific notification (only its owner)
    @Query("""
        DELETE FROM notifications
        WHERE notificationId = :notificationId
        AND userId = :userId
    """)
    suspend fun deleteNotification(notificationId: Int, userId: Int)

    // Delete all notifications belonging to a specific user
    @Query("""
        DELETE FROM notifications
        WHERE userId = :userId
    """)
    suspend fun deleteAllNotifications(userId: Int)
}
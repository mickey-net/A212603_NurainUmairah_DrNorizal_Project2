
package com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity.NotificationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {

    @Query("""
       SELECT * FROM notifications
       WHERE userId = :userId
       ORDER BY timestamp DESC
    """)
    fun getAllNotifications(userId: Int): Flow<List<NotificationEntity>>

    @Query("""
       SELECT COUNT(*) FROM notifications
       WHERE userId = :userId AND isRead = 0
    """)
    fun getUnreadCount(userId: Int): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("""
       UPDATE notifications
       SET isRead = 1
       WHERE notificationId = :notificationId
       AND userId = :userId
    """)
    suspend fun markAsRead(notificationId: String, userId: Int)

    @Query("""
       DELETE FROM notifications
       WHERE notificationId = :notificationId
       AND userId = :userId
    """)
    suspend fun deleteNotification(notificationId: String, userId: Int)

    @Query("""
       DELETE FROM notifications
       WHERE userId = :userId
    """)
    suspend fun deleteAllNotifications(userId: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(
        notifications: List<NotificationEntity>
    )

    @Query("""
    DELETE FROM notifications
    WHERE firebaseUid = :firebaseUid
""")
    suspend fun deleteNotificationsByFirebaseUid(firebaseUid: String)

    @Transaction
    suspend fun replaceNotificationsForUser(
        firebaseUid: String,
        notifications: List<NotificationEntity>
    ) {
        deleteNotificationsByFirebaseUid(firebaseUid)

        if (notifications.isNotEmpty()) {
            insertNotifications(notifications)
        }
    }
}

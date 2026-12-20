package com.example.a212603_NurainUmairah_drnorizal_Lab5.data.repository

import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.local.dao.NotificationDao
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.local.entity.NotificationEntity
import kotlinx.coroutines.flow.Flow

class NotificationRepository(
    private val notificationDao: NotificationDao
) {

    fun getAllNotifications(userId: Int): Flow<List<NotificationEntity>> {
        return notificationDao.getAllNotifications(userId)
    }

    fun getUnreadCount(userId: Int): Flow<Int> {
        return notificationDao.getUnreadCount(userId)
    }

    suspend fun insertNotification(
        userId: Int,
        title: String,
        message: String,
        type: String
    ) {
        notificationDao.insertNotification(
            NotificationEntity(
                userId = userId,
                title = title,
                message = message,
                type = type
            )
        )
    }

    suspend fun markAsRead(
        notificationId: Int,
        userId: Int
    ) {
        notificationDao.markAsRead(notificationId, userId)
    }

    suspend fun deleteNotification(
        notificationId: Int,
        userId: Int
    ) {
        notificationDao.deleteNotification(notificationId, userId)
    }

    suspend fun deleteAllNotifications(userId: Int) {
        notificationDao.deleteAllNotifications(userId)
    }
}
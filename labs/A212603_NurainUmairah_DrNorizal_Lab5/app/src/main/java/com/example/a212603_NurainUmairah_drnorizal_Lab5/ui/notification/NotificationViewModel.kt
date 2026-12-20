package com.example.a212603_NurainUmairah_drnorizal_Lab5.ui.notification

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.local.ShareHubDatabase
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.local.entity.NotificationEntity
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.repository.NotificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotificationViewModel(application: Application) :
    AndroidViewModel(application) {

    private val notificationDao =
        ShareHubDatabase.getDatabase(application).notificationDao()

    private val repository =
        NotificationRepository(notificationDao)

    // ID of the currently logged-in user
    private val _currentUserId = MutableStateFlow<Int?>(null)

    fun setCurrentUserId(userId: Int?) {
        _currentUserId.value = userId
    }

    // Notifications belonging to the current user only
    val notifications: StateFlow<List<NotificationEntity>> =
        _currentUserId
            .flatMapLatest { userId ->
                if (userId != null) {
                    repository.getAllNotifications(userId)
                } else {
                    flowOf(emptyList())
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    // Unread count belonging to the current user only
    val unreadCount: StateFlow<Int> =
        _currentUserId
            .flatMapLatest { userId ->
                if (userId != null) {
                    repository.getUnreadCount(userId)
                } else {
                    flowOf(0)
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = 0
            )

    // Add notification for the current user
    fun addNotification(
        title: String,
        message: String,
        type: String
    ) {
        val userId = _currentUserId.value ?: return

        viewModelScope.launch {
            repository.insertNotification(
                userId = userId,
                title = title,
                message = message,
                type = type
            )
        }
    }

    // Mark as read
    fun markAsRead(notificationId: Int) {
        val userId = _currentUserId.value ?: return

        viewModelScope.launch {
            repository.markAsRead(notificationId, userId)
        }
    }

    // Delete one notification
    fun deleteNotification(notificationId: Int) {
        val userId = _currentUserId.value ?: return

        viewModelScope.launch {
            repository.deleteNotification(notificationId, userId)
        }
    }

    // Clear notifications belonging to current user only
    fun deleteAllNotifications() {
        val userId = _currentUserId.value ?: return

        viewModelScope.launch {
            repository.deleteAllNotifications(userId)
        }
    }
}
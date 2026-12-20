package com.example.a212603_NurainUmairah_drnorizal_Project2.ui.notification

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.ShareHubDatabase
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity.NotificationEntity
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository.NotificationRepository
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository.FirestoreNotificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.collect

class NotificationViewModel(application: Application) :
    AndroidViewModel(application) {

    private val notificationDao = ShareHubDatabase.getDatabase(application).notificationDao()
    private val repository = NotificationRepository(notificationDao)
    // ID of the currently logged-in user
    private val _currentUserId = MutableStateFlow<Int?>(null)
    private val _firebaseUid = MutableStateFlow<String?>(null)
    private val firestoreRepository = FirestoreNotificationRepository()

    init {
        viewModelScope.launch {
            combine(_currentUserId, _firebaseUid) { userId, firebaseUid ->
                userId to firebaseUid
            }.flatMapLatest { (userId, firebaseUid) ->

                if (userId != null && firebaseUid != null) {

                    firestoreRepository
                        .getNotifications(firebaseUid, userId)
                        .map { notifications ->
                            firebaseUid to notifications
                        }

                } else {
                    flowOf(null)
                }
            }.collect { result ->
                result?.let { (firebaseUid, notifications) ->

                    repository.syncNotifications(
                        firebaseUid,
                        notifications
                    )
                }
            }
        }
    }

    fun setCurrentUser(userId: Int?, firebaseUid: String?) {
        _currentUserId.value = userId
        _firebaseUid.value = firebaseUid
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
        val firebaseUid = _firebaseUid.value ?: return

        viewModelScope.launch {
            val notification = NotificationEntity(
                userId = userId,
                firebaseUid = firebaseUid,
                title = title,
                message = message,
                type = type
            )

            try {
                // Save to Firestore first
                firestoreRepository.insertNotification(notification)

                // Save the same notification to Room
                repository.insertNotification(notification)

            } catch (e: Exception) {
                android.util.Log.e(
                    "NotificationViewModel",
                    "Failed to save notification",
                    e
                )
            }
        }
    }

    // Mark as read

    fun markAsRead(notificationId: String) {
        val userId = _currentUserId.value ?: return
        val firebaseUid = _firebaseUid.value ?: return

        viewModelScope.launch {
            try {
                firestoreRepository.markAsRead(
                    notificationId,
                    firebaseUid
                )

                repository.markAsRead(
                    notificationId,
                    userId
                )
            } catch (e: Exception) {
                android.util.Log.e(
                    "NotificationViewModel",
                    "Failed to mark notification as read",
                    e
                )
            }
        }
    }

    fun deleteNotification(notificationId: String) {
        val userId = _currentUserId.value ?: return

        viewModelScope.launch {
            try {
                firestoreRepository.deleteNotification(notificationId)

                repository.deleteNotification(
                    notificationId,
                    userId
                )
            } catch (e: Exception) {
                android.util.Log.e(
                    "NotificationViewModel",
                    "Failed to delete notification",
                    e
                )
            }
        }
    }

    // Clear notifications belonging to current user only
    fun deleteAllNotifications() {
        val userId = _currentUserId.value ?: return
        val firebaseUid = _firebaseUid.value ?: return

        viewModelScope.launch {
            try {
                firestoreRepository.deleteAllNotifications(firebaseUid)

                repository.deleteAllNotifications(userId)
            } catch (e: Exception) {
                android.util.Log.e(
                    "NotificationViewModel",
                    "Failed to clear notifications",
                    e
                )
            }
        }
    }
}

package com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository

import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity.NotificationEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import com.google.firebase.firestore.MetadataChanges

class FirestoreNotificationRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val notificationsCollection =
        firestore.collection("notifications")

    // Get notifications belonging to the authenticated Firebase user
    fun getNotifications(
        firebaseUid: String,
        localUserId: Int
    ): Flow<List<NotificationEntity>> = callbackFlow {
        val listener = notificationsCollection
            .whereEqualTo("firebaseUid", firebaseUid)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot == null || snapshot.metadata.isFromCache) {
                    return@addSnapshotListener
                }
                val notifications = snapshot?.documents?.mapNotNull { document ->
                    val notificationId = document.getString("notificationId") ?: document.id
                    val title = document.getString("title") ?: return@mapNotNull null
                    val message = document.getString("message") ?: return@mapNotNull null
                    val type = document.getString("type") ?: return@mapNotNull null

                    NotificationEntity(
                        notificationId = notificationId,
                        userId = localUserId,
                        firebaseUid = firebaseUid,
                        title = title,
                        message = message,
                        type = type,
                        timestamp = document.getLong("timestamp")
                            ?: System.currentTimeMillis(),
                        isRead = document.getBoolean("isRead") ?: false
                    )
                } ?: emptyList()

                trySend(notifications)
            }
        awaitClose {
            listener.remove()
        }
    }

    // Add or update notification using the same UUID as document ID
    suspend fun insertNotification(notification: NotificationEntity) {
        val currentUid = auth.currentUser?.uid
            ?: throw IllegalStateException("User is not authenticated")
        require(notification.firebaseUid == currentUid) {
            "Notification Firebase UID does not match current user"
        }

        val data = mapOf(
            "notificationId" to notification.notificationId,
            "firebaseUid" to currentUid,
            "title" to notification.title,
            "message" to notification.message,
            "type" to notification.type,
            "timestamp" to notification.timestamp,
            "isRead" to notification.isRead
        )

        notificationsCollection
            .document(notification.notificationId)
            .set(data)
            .await()
    }

    // Mark notification as read

    suspend fun markAsRead(notificationId: String, firebaseUid: String) {

        val currentUid = auth.currentUser?.uid
            ?: throw IllegalStateException("User is not authenticated")
        if (currentUid != firebaseUid) {
            throw SecurityException("Invalid user")
        }

        val document = notificationsCollection
            .document(notificationId)
            .get()
            .await()

        if (document.getString("firebaseUid") != firebaseUid) {
            throw SecurityException("You cannot modify this notification")
        }
        document.reference.update("isRead", true).await()
    }


    // Delete one notification
    suspend fun deleteNotification(notificationId: String) {

        val currentUid = auth.currentUser?.uid
            ?: throw IllegalStateException("User is not authenticated")
        val document = notificationsCollection
            .document(notificationId)
            .get()
            .await()
        if (document.getString("firebaseUid") != currentUid) {
            throw SecurityException("You cannot delete this notification")
        }
        document.reference.delete().await()
    }


    // Delete all notifications belonging to the user
    suspend fun deleteAllNotifications(firebaseUid: String) {

        // Verify the currently logged-in Firebase user
        val currentUid = auth.currentUser?.uid
            ?: throw IllegalStateException("User is not authenticated")
        if (currentUid != firebaseUid) {
            throw SecurityException("Invalid user")
        }
        val snapshot = notificationsCollection
            .whereEqualTo("firebaseUid", firebaseUid)
            .get()
            .await()
        val batch = firestore.batch()
        snapshot.documents.forEach { document ->
            batch.delete(document.reference)
        }
        batch.commit().await()
    }
}
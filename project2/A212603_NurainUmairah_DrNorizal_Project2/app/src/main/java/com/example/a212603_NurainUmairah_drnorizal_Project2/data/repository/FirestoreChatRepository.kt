
package com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.collect

class FirestoreChatRepository {

    private val firestoreUserRepository = FirestoreUserRepository()
    private var inboxSyncJob: Job? = null
    private val firestore = FirebaseFirestore.getInstance()
    private val firebaseAuth = FirebaseAuth.getInstance()
    private val chatsCollection = firestore.collection("chats")
    private fun getCurrentUid(): String {
        return firebaseAuth.currentUser?.uid
            ?: throw Exception("User is not authenticated.")
    }

    suspend fun getOrCreateChat(
        otherUserUid: String,
        listingCloudId: String
    ): String {
        val currentUid = getCurrentUid()
        if (currentUid == otherUserUid) {
            throw Exception("You cannot chat with yourself.")
        }

        val existingChat = chatsCollection
            .whereEqualTo("userAUid", currentUid)
            .whereEqualTo("userBUid", otherUserUid)
            .whereEqualTo("listingCloudId", listingCloudId)
            .get()
            .await()

        val reverseChat = chatsCollection
            .whereEqualTo("userAUid", otherUserUid)
            .whereEqualTo("userBUid", currentUid)
            .whereEqualTo("listingCloudId", listingCloudId)
            .get()
            .await()

        val chatDocument = existingChat.documents.firstOrNull()
            ?: reverseChat.documents.firstOrNull()

        if (chatDocument != null) {
            return chatDocument.id
        }

        val chatData = hashMapOf(
            "userAUid" to currentUid,
            "userBUid" to otherUserUid,
            "listingCloudId" to listingCloudId,
            "lastMessage" to "",
            "lastMessageTime" to System.currentTimeMillis()
        )

        return chatsCollection
            .add(chatData)
            .await()
            .id
    }

    fun observeUserChats() = callbackFlow<List<Map<String, Any?>>> {
        val currentUid = getCurrentUid()
        var userAChats = emptyList<Map<String, Any?>>()
        var userBChats = emptyList<Map<String, Any?>>()

        fun emitChats() {
            val allChats = (userAChats + userBChats)
                .distinctBy { it["id"] }
                .sortedByDescending {
                    (it["lastMessageTime"] as? Number)?.toLong() ?: 0L
                }
            trySend(allChats)
        }

        fun convertDocuments(
            documents: List<com.google.firebase.firestore.DocumentSnapshot>
        ): List<Map<String, Any?>> {
            return documents.map { document ->
                mapOf(
                    "id" to document.id,
                    "userAUid" to document.getString("userAUid"),
                    "userBUid" to document.getString("userBUid"),
                    "listingCloudId" to document.getString("listingCloudId"),
                    "lastMessage" to document.getString("lastMessage"),
                    "lastMessageTime" to document.getLong("lastMessageTime")
                )
            }
        }

        val listenerA = chatsCollection
            .whereEqualTo("userAUid", currentUid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                userAChats = convertDocuments(snapshot?.documents ?: emptyList())
                emitChats()
            }

        val listenerB = chatsCollection
            .whereEqualTo("userBUid", currentUid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                userBChats = convertDocuments(snapshot?.documents ?: emptyList())
                emitChats()
            }
        awaitClose {
            listenerA.remove()
            listenerB.remove()
        }
    }

    suspend fun sendMessage(
        firestoreChatId: String,
        text: String
    ): String {
        val currentUid = getCurrentUid()
        val messageText = text.trim()
        if (messageText.isBlank()) {
            throw Exception("Message cannot be empty.")
        }
        val chatDocument = chatsCollection.document(firestoreChatId)
        val messageData = hashMapOf(
            "senderUid" to currentUid,
            "text" to messageText,
            "timestamp" to System.currentTimeMillis(),
            "isRead" to false
        )
        val messageDocument = chatDocument
            .collection("messages")
            .add(messageData)
            .await()

        chatDocument.update(
            mapOf(
                "lastMessage" to messageText,
                "lastMessageTime" to System.currentTimeMillis()
            )
        ).await()
        return messageDocument.id
    }

    fun observeMessages(
        firestoreChatId: String
    ) = callbackFlow<List<Map<String, Any?>>> {
        val listener: ListenerRegistration = chatsCollection
            .document(firestoreChatId)
            .collection("messages")
            .orderBy("timestamp")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val messages = snapshot?.documents?.map { document ->
                    mapOf(
                        "id" to document.id,
                        "senderUid" to document.getString("senderUid"),
                        "text" to document.getString("text"),
                        "timestamp" to document.getLong("timestamp"),
                        "isRead" to document.getBoolean("isRead")
                    )
                } ?: emptyList()

                trySend(messages)
            }
        awaitClose {
            listener.remove()
        }
    }

    suspend fun markMessagesAsRead(
        firestoreChatId: String
    ) {
        val currentUid = getCurrentUid()
        val messages = chatsCollection
            .document(firestoreChatId)
            .collection("messages")
            .whereEqualTo("isRead", false)
            .get()
            .await()

        val batch = firestore.batch()
        messages.documents
            .filter { it.getString("senderUid") != currentUid }
            .forEach { document ->
                batch.update(document.reference, "isRead", true)
            }
        batch.commit().await()
    }
}

package com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository

import android.util.Log
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class FirestoreChatRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val chats = firestore.collection("chats")

    // Same two users always get the same chat ID
    fun chatIdFor(uidA: String, uidB: String) = listOf(uidA, uidB).sorted().joinToString("_")

    suspend fun getUserName(uid: String): String =
        firestore.collection("users").document(uid).get().await()
            .getString("fullName") ?: "User"

    // Not awaited, so it also works offline
    fun createChat(myUid: String, myName: String, otherUid: String, otherName: String) {
        chats.document(chatIdFor(myUid, otherUid))
            .set(
                mapOf(
                    "participants" to listOf(myUid, otherUid).sorted(),
                    "names" to mapOf(myUid to myName, otherUid to otherName)
                ),
                SetOptions.merge()
            )
            .addOnFailureListener { Log.e("ChatSync", "Create chat failed", it) }
    }

    fun sendMessage(
        chatId: String,
        senderUid: String,
        text: String,
        listingCloudId: String?,
        listingTitle: String?,
        onError: (Exception) -> Unit
    ) {
        val time = System.currentTimeMillis()
        val chat = chats.document(chatId)
        firestore.batch()
            .set(
                chat.collection("messages").document(),
                mapOf(
                    "senderUid" to senderUid,
                    "text" to text,
                    "timestamp" to time,
                    "listingCloudId" to listingCloudId,
                    "listingTitle" to listingTitle
                )
            )
            .set(chat, mapOf("lastMessage" to text, "lastMessageTime" to time), SetOptions.merge())
            .commit()
            .addOnFailureListener(onError)
    }

    fun listenChats(uid: String, onChats: (List<DocumentSnapshot>) -> Unit): ListenerRegistration =
        chats.whereArrayContains("participants", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) Log.e("ChatSync", "Chat listener failed", error)
                else if (snapshot != null) onChats(snapshot.documents)
            }

    fun listenMessages(
        chatId: String,
        onError: () -> Unit,
        onMessages: (List<DocumentSnapshot>) -> Unit
    ): ListenerRegistration =
        chats.document(chatId).collection("messages")
            .orderBy("timestamp")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("ChatSync", "Message listener failed", error)
                    onError()
                }
                else if (snapshot != null) onMessages(snapshot.documents)
            }
}
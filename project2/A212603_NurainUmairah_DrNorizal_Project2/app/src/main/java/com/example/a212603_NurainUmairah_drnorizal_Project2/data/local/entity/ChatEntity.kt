
package com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chats")
data class ChatEntity(

    @PrimaryKey(autoGenerate = true)
    val chatId: Int = 0,

    val userAId: Int,
    val userBId: Int,

    val listingId: Int? = null,

    val lastMessage: String = "",

    val lastMessageTime: Long = System.currentTimeMillis(),

    val firestoreChatId: String? = null,

    val userAUid: String? = null,

    val userBUid: String? = null,

    val otherUserName: String? = null
)

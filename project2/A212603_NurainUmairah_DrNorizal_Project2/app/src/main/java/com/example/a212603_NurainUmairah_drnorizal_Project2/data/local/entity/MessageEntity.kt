
package com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = ChatEntity::class,
            parentColumns = ["chatId"],
            childColumns = ["chatId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["chatId"]),
        Index(value = ["listingId"]),
        Index(value = ["firestoreMessageId"], unique = true)
    ]
)
data class MessageEntity(

    @PrimaryKey(autoGenerate = true)
    val messageId: Int = 0,
    val chatId: Int,
    val senderId: Int,
    val text: String,
    val listingId: Int? = null,
    val listingTitle: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val firestoreMessageId: String? = null,
    val senderUid: String? = null
)

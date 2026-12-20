
package com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository

import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.dao.ChatUnreadCount
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity.ChatEntity
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

interface ChatRepository {

    suspend fun getChatBetweenUsers(
        userAId: Int,
        userBId: Int,
        listingId: Int? = null
    ): ChatEntity?

    suspend fun createChat(chat: ChatEntity): Long

    // Get all conversations belonging to a user
    fun getUserChats(userId: Int): Flow<List<ChatEntity>>

    // Observe unread message counts
    fun getUnreadCounts(userId: Int): Flow<List<ChatUnreadCount>>

    // Mark received messages as read
    suspend fun markMessagesAsRead(
        chatId: Int,
        currentUserId: Int
    )

    fun getMessages(chatId: Int): Flow<List<MessageEntity>>

    suspend fun sendMessage(message: MessageEntity)
}

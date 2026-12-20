
package com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository

import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.dao.ChatDao
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.dao.ChatUnreadCount
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity.ChatEntity
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

class OfflineChatRepository(
    private val chatDao: ChatDao
) : ChatRepository {
    override suspend fun getChatBetweenUsers(
        userAId: Int,
        userBId: Int,
        listingId: Int?
    ): ChatEntity? {
        return chatDao.getChatBetweenUsers(
            userAId,
            userBId,
            listingId
        )
    }
    override suspend fun createChat(chat: ChatEntity): Long {
        return chatDao.createChat(chat)
    }
    override fun getUserChats(userId: Int): Flow<List<ChatEntity>> {
        return chatDao.getUserChats(userId)
    }
    override fun getUnreadCounts(
        userId: Int
    ): Flow<List<ChatUnreadCount>> {
        return chatDao.getUnreadCounts(userId)
    }
    override suspend fun markMessagesAsRead(
        chatId: Int,
        currentUserId: Int
    ) {
        chatDao.markMessagesAsRead(chatId, currentUserId)
    }
    override fun getMessages(chatId: Int): Flow<List<MessageEntity>> {
        return chatDao.getMessages(chatId)
    }
    override suspend fun sendMessage(message: MessageEntity) {
        chatDao.sendMessage(message)
    }
}

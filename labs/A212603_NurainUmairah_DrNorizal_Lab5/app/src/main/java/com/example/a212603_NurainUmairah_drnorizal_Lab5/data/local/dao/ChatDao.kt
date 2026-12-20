
package com.example.a212603_NurainUmairah_drnorizal_Lab5.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.local.entity.ChatEntity
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {

    // Create a new conversation
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun createChat(chat: ChatEntity): Long

    @Query("""
    SELECT * FROM chats
    WHERE (userAId = :userAId AND userBId = :userBId)
       OR (userAId = :userBId AND userBId = :userAId)
    LIMIT 1
""")
    suspend fun getChatBetweenUsers(
        userAId: Int,
        userBId: Int
    ): ChatEntity?

    // Get all conversations belonging to a user
    @Query("""
        SELECT * FROM chats
        WHERE userAId = :userId OR userBId = :userId
        ORDER BY lastMessageTime DESC
    """)
    fun getUserChats(userId: Int): Flow<List<ChatEntity>>

    // Get all messages in a conversation
    @Query("""
        SELECT * FROM messages
        WHERE chatId = :chatId
        ORDER BY timestamp ASC
    """)
    fun getMessages(chatId: Int): Flow<List<MessageEntity>>

    // Insert a new message
    @Insert
    suspend fun insertMessage(message: MessageEntity)

    // Update the latest message shown in the inbox
    @Query("""
        UPDATE chats
        SET lastMessage = :message,
            lastMessageTime = :timestamp
        WHERE chatId = :chatId
    """)
    suspend fun updateLastMessage(
        chatId: Int,
        message: String,
        timestamp: Long
    )


    // Observe unread message count for each conversation
    @Query("""
        SELECT chatId, COUNT(*) AS unreadCount
        FROM messages
        WHERE senderId != :userId
        AND isRead = 0
        AND chatId IN (
            SELECT chatId FROM chats
            WHERE userAId = :userId OR userBId = :userId
        )
        GROUP BY chatId
    """)
    fun getUnreadCounts(userId: Int): Flow<List<ChatUnreadCount>>


    // Send message and update conversation preview together
    @Transaction
    suspend fun sendMessage(message: MessageEntity) {
        insertMessage(message)

        updateLastMessage(
            chatId = message.chatId,
            message = message.text,
            timestamp = message.timestamp
        )
    }

    // Mark messages from another user as read
    @Query("""
        UPDATE messages
        SET isRead = 1
        WHERE chatId = :chatId
        AND senderId != :currentUserId
    """)
    suspend fun markMessagesAsRead(
        chatId: Int,
        currentUserId: Int
    )
}

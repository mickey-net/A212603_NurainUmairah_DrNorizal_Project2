
package com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository

import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.dao.ChatDao
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.dao.ChatUnreadCount
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.dao.UserDao
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.dao.ListingDao
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity.ChatEntity
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.Job
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class HybridChatRepository(
    private val chatDao: ChatDao,
    private val userDao: UserDao,
    private val listingDao: ListingDao,
    private val firestoreChatRepository: FirestoreChatRepository,
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance(),
) : ChatRepository {

    private val repositoryScope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO
    )
    private val messageSyncJobs = ConcurrentHashMap<Int, Job>()
    private val firestoreUserRepository = FirestoreUserRepository()
    private var inboxSyncJob: Job? = null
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

        // Check whether a local conversation already exists
        val existingLocalChat = chatDao.getChatBetweenUsers(
            chat.userAId,
            chat.userBId,
            chat.listingId
        )
        // Reuse existing Firestore conversation if already linked
        if (existingLocalChat?.firestoreChatId != null) {
            return existingLocalChat.chatId.toLong()
        }
        // Get both users from Room
        val userA = userDao.getUserById(chat.userAId)
            ?: throw Exception("User A not found.")

        val userB = userDao.getUserById(chat.userBId)
            ?: throw Exception("User B not found.")
        // Get Firebase UIDs
        val userAUid = userA.firebaseUid
            ?: throw Exception("User A is not linked to Firebase.")

        val userBUid = userB.firebaseUid
            ?: throw Exception("User B is not linked to Firebase.")
        // Identify the other participant
        val currentUid = firebaseAuth.currentUser?.uid
            ?: throw Exception("User is not authenticated.")

        val otherUserUid = when (currentUid) {
            userAUid -> userBUid
            userBUid -> userAUid
            else -> throw Exception("Current user is not part of this chat.")
        }

        // Get listing Cloud ID
        val listingId = chat.listingId
            ?: throw Exception("Listing ID is required.")

        val listing = listingDao.getListingById(listingId)
            ?: throw Exception("Listing not found.")

        val listingCloudId = listing.cloudId
            ?: throw Exception("Listing has not been synced to Firestore.")

        // Create or retrieve Firestore conversation
        val firestoreChatId = firestoreChatRepository.getOrCreateChat(
            otherUserUid = otherUserUid,
            listingCloudId = listingCloudId
        )

        // Get the other participant's name
        val otherUserName = if (currentUid == userAUid) {
            userB.fullName
        } else {
            userA.fullName
        }

        // Reuse existing local chat or create a new one
        if (existingLocalChat != null) {
            chatDao.updateChat(
                existingLocalChat.copy(
                    firestoreChatId = firestoreChatId,
                    userAUid = userAUid,
                    userBUid = userBUid,
                    otherUserName = otherUserName
                )
            )
            return existingLocalChat.chatId.toLong()
        }

        val localChat = chat.copy(
            firestoreChatId = firestoreChatId,
            userAUid = userAUid,
            userBUid = userBUid,
            otherUserName = otherUserName
        )
        return chatDao.createChat(localChat)
    }

    override fun getUserChats(
        userId: Int
    ): Flow<List<ChatEntity>> {
        if (inboxSyncJob?.isActive != true) {
            inboxSyncJob = repositoryScope.launch {

                val currentUid = firebaseAuth.currentUser?.uid
                    ?: return@launch
                firestoreChatRepository.observeUserChats()
                    .collect { remoteChats ->
                        remoteChats.forEach { data ->
                            val firestoreId = data["id"] as? String
                                ?: return@forEach
                            val userAUid = data["userAUid"] as? String
                                ?: return@forEach
                            val userBUid = data["userBUid"] as? String
                                ?: return@forEach
                            val otherUid = if (userAUid == currentUid) {
                                userBUid
                            } else {
                                userAUid
                            }
                            val existing = chatDao.getChatByFirestoreId(
                                firestoreId
                            )
                            val otherName = try {
                                firestoreUserRepository.getUserName(otherUid)
                            } catch (e: Exception) {
                                "Unknown User"
                            }
                            val localChat = ChatEntity(
                                chatId = existing?.chatId ?: 0,
                                userAId = if (userAUid == currentUid) userId else 0,
                                userBId = if (userBUid == currentUid) userId else 0,
                                listingId = existing?.listingId,
                                lastMessage = data["lastMessage"] as? String ?: "",
                                lastMessageTime = (data["lastMessageTime"] as? Number)?.toLong() ?: 0L,
                                firestoreChatId = firestoreId,
                                userAUid = userAUid,
                                userBUid = userBUid,
                                otherUserName = otherName
                            )

                            if (existing == null) {
                                chatDao.createChat(localChat)
                            } else {
                                chatDao.updateChat(localChat)
                            }
                        }
                    }
            }
        }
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
        val chat = chatDao.getChatById(chatId)
            ?: throw Exception("Chat not found.")

        val firestoreChatId = chat.firestoreChatId
        // Update Firestore if the chat is synced
        if (firestoreChatId != null) {
            firestoreChatRepository.markMessagesAsRead(
                firestoreChatId
            )
        }
        // Update local Room database
        chatDao.markMessagesAsRead(
            chatId,
            currentUserId
        )
    }

    override fun getMessages(
        chatId: Int
    ): Flow<List<MessageEntity>> {
        repositoryScope.launch {
            val chat = chatDao.getChatById(chatId)
                ?: return@launch
            val firestoreChatId = chat.firestoreChatId
                ?: return@launch
            messageSyncJobs.computeIfAbsent(chatId) {
                repositoryScope.launch {
                    syncFirestoreMessages(chat)
                }
            }
        }
        return chatDao.getMessages(chatId)
    }

    override suspend fun sendMessage(
        message: MessageEntity
    ) {
        val chat = chatDao.getChatById(message.chatId)
            ?: throw Exception("Chat not found.")
        val currentUid = firebaseAuth.currentUser?.uid
            ?: throw Exception("User is not authenticated.")
        val firestoreChatId = chat.firestoreChatId
            ?: throw Exception("Chat is not linked to Firestore.")
        val firestoreMessageId = firestoreChatRepository.sendMessage(
            firestoreChatId = firestoreChatId,
            text = message.text
        )
        val localMessage = message.copy(
            senderUid = currentUid,
            firestoreMessageId = firestoreMessageId
        )
        // Insert locally. Duplicate Firestore IDs will be ignored.
        chatDao.sendMessage(localMessage)
        // Restore listing information if snapshot sync inserted first.
        chatDao.updateMessageListingInfo(
            firestoreMessageId = firestoreMessageId,
            listingId = message.listingId,
            listingTitle = message.listingTitle
        )
    }

    private suspend fun syncFirestoreMessages(
        chat: ChatEntity
    ) {
        val firestoreChatId = chat.firestoreChatId
            ?: return
        val listing = chat.listingId?.let {
            listingDao.getListingById(it)
        }
        firestoreChatRepository.observeMessages(firestoreChatId)
            .collect { messages ->
                messages.forEach { data ->
                    val firestoreMessageId = data["id"] as? String
                        ?: return@forEach

                    val senderUid = data["senderUid"] as? String
                        ?: return@forEach

                    val senderId = when (senderUid) {
                        chat.userAUid -> chat.userAId
                        chat.userBUid -> chat.userBId
                        else -> 0
                    }

                    val text = data["text"] as? String ?: ""
                    val timestamp = (data["timestamp"] as? Number)?.toLong() ?: 0L
                    val isRead = data["isRead"] as? Boolean ?: false
                    val localMessage = MessageEntity(
                        chatId = chat.chatId,
                        senderId = senderId,
                        text = text,
                        listingId = chat.listingId,
                        listingTitle = listing?.title,
                        timestamp = timestamp,
                        isRead = isRead,
                        firestoreMessageId = firestoreMessageId,
                        senderUid = senderUid
                    )
                    // Ignore if this Firestore message already exists.
                    chatDao.insertMessage(localMessage)
                }
            }
    }
}

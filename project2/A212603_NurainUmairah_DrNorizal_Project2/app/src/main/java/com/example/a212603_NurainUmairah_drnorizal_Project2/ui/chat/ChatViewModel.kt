
package com.example.a212603_NurainUmairah_drnorizal_Project2.ui.chat

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.ShareHubDatabase
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity.MessageEntity
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository.ChatRepository
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository.OfflineChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity.ChatEntity
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.dao.ChatUnreadCount
import kotlinx.coroutines.Job
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import android.util.Log
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository.FirestoreChatRepository
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ChatViewModel(application: Application) :
    AndroidViewModel(application) {

    private val database = ShareHubDatabase.getDatabase(application)
    private val repository: ChatRepository =
        OfflineChatRepository(database.chatDao())
    private val _messages = MutableStateFlow<List<MessageEntity>>(emptyList())
    private val _chats = MutableStateFlow<List<ChatEntity>>(emptyList())
    private val _unreadCounts = MutableStateFlow<List<ChatUnreadCount>>(emptyList())
    private val _currentChatId = MutableStateFlow<Int?>(null)
    private val _currentListingId = MutableStateFlow<Int?>(null)
    private val _currentListingTitle = MutableStateFlow<String?>(null)
    private val _chatError = MutableStateFlow("")

    val messages: StateFlow<List<MessageEntity>> = _messages
    val unreadCounts: StateFlow<List<ChatUnreadCount>> = _unreadCounts
    val chats: StateFlow<List<ChatEntity>> = _chats
    private var unreadCountsJob: Job? = null
    private var chatsJob: Job? = null
    private var currentUserId: Int? = null
    private var messagesJob: Job? = null

    private val chatDao = database.chatDao()
    private val userDao = database.userDao()
    private val listingDao = database.listingDao()
    private val cloud = FirestoreChatRepository()
    private var chatListener: ListenerRegistration? = null
    private val messageListeners = mutableMapOf<String, ListenerRegistration>()
    private val mutex = Mutex() // stops the same row being inserted twice
    private var visibleChatId: Int? = null

    fun setVisibleChat(chatId: Int?) {
        visibleChatId = chatId
    }

    fun stopSync() {
        chatListener?.remove()
        chatListener = null
        messageListeners.values.forEach { it.remove() }
        messageListeners.clear()
        chatsJob?.cancel()
        unreadCountsJob?.cancel()
        messagesJob?.cancel()
        _chats.value = emptyList()
        _unreadCounts.value = emptyList()
        _messages.value = emptyList()
        _currentChatId.value = null
        currentUserId = null
    }

    private fun startSync(userId: Int) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        chatListener = cloud.listenChats(uid) { docs ->
            viewModelScope.launch {
                for (doc in docs) {
                    try {
                        val participants = (doc.get("participants") as? List<*>)
                            ?.filterIsInstance<String>() ?: continue
                        val otherUid = participants.firstOrNull { it != uid } ?: continue
                        val names = doc.get("names") as? Map<*, *>
                        val chat = saveChat(
                            doc.id, userId, uid, otherUid,
                            names?.get(otherUid) as? String,
                            doc.getString("lastMessage"),
                            doc.getLong("lastMessageTime")
                        )
                        listenToMessages(doc.id, chat.chatId, userId, uid)
                    } catch (e: Exception) {
                        Log.e("ChatSync", "Failed to save chat", e)
                    }
                }
            }
        }
    }

    private fun listenToMessages(firestoreChatId: String, chatId: Int, userId: Int, uid: String) {
        if (firestoreChatId in messageListeners) return
        messageListeners[firestoreChatId] = cloud.listenMessages(
            firestoreChatId,
            onError = {
                // Remove the dead listener, then try again
                messageListeners.remove(firestoreChatId)?.remove()
                viewModelScope.launch {
                    delay(3_000)
                    if (currentUserId == userId && chatListener != null) {
                        listenToMessages(firestoreChatId, chatId, userId, uid)
                    }
                }
            }
        ) { docs ->
            viewModelScope.launch { saveMessages(chatId, userId, uid, docs) }
        }
    }

    private suspend fun saveChat(
        firestoreChatId: String,
        userId: Int,
        uid: String,
        otherUid: String,
        otherName: String?,
        lastMessage: String? = null,
        lastTime: Long? = null
    ): ChatEntity = mutex.withLock {
        val existing = chatDao.getChatByFirestoreId(firestoreChatId)
        val base = existing ?: ChatEntity(userAId = userId, userBId = 0, lastMessageTime = 0)
        val chat = base.copy(
            userAId = userId,
            userBId = userDao.getUserByFirebaseUid(otherUid)?.id ?: 0, // 0 = not on this phone
            userAUid = uid,
            userBUid = otherUid,
            firestoreChatId = firestoreChatId,
            otherUserName = otherName ?: base.otherUserName,
            lastMessage = lastMessage ?: base.lastMessage,
            lastMessageTime = lastTime ?: base.lastMessageTime
        )
        if (existing == null) {
            chat.copy(chatId = chatDao.createChat(chat).toInt())
        } else {
            chatDao.updateChat(chat)
            chat
        }
    }

    private suspend fun saveMessages(
        chatId: Int,
        userId: Int,
        uid: String,
        docs: List<DocumentSnapshot>
    ) = mutex.withLock {
        for (doc in docs) {
            if (chatDao.getMessageByFirestoreId(doc.id) != null) continue
            val senderUid = doc.getString("senderUid") ?: continue
            chatDao.insertMessage(
                MessageEntity(
                    chatId = chatId,
                    senderId = if (senderUid == uid) userId
                    else userDao.getUserByFirebaseUid(senderUid)?.id ?: 0,
                    senderUid = senderUid,
                    text = doc.getString("text") ?: "",
                    listingId = doc.getString("listingCloudId")
                        ?.let { listingDao.getListingByCloudId(it)?.id },
                    listingTitle = doc.getString("listingTitle"),
                    timestamp = doc.getLong("timestamp") ?: 0L,
                    firestoreMessageId = doc.id
                )
            )
        }
        if (visibleChatId == chatId) chatDao.markMessagesAsRead(chatId, userId)
    }

    override fun onCleared() {
        stopSync()
        super.onCleared()
    }

    fun loadUserChats(userId: Int) {
        stopSync()
        currentUserId = userId
        startSync(userId)
        // Observe user's conversations
        chatsJob?.cancel()
        chatsJob = viewModelScope.launch {
            repository.getUserChats(userId).collect { chatList ->
                _chats.value = chatList
            }
        }
        // Observe unread message counts
        unreadCountsJob?.cancel()
        unreadCountsJob = viewModelScope.launch {
            repository.getUnreadCounts(userId).collect { counts ->
                _unreadCounts.value = counts
            }
        }
    }

    fun openChat(
        currentUserId: Int,
        ownerUid: String?,
        listingId: Int? = null,
        listingTitle: String? = null,
        onChatReady: (Int) -> Unit = {}
    ) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null || ownerUid == null || uid == ownerUid) {
            _chatError.value = "Unable to chat with this user."
            Log.w("ChatSync", "Cannot open chat: uid=$uid ownerUid=$ownerUid")
            return
        }
        this.currentUserId = currentUserId
        viewModelScope.launch {
            try {
                val otherName = cloud.getUserName(ownerUid)
                cloud.createChat(uid, cloud.getUserName(uid), ownerUid, otherName)
                val chat = saveChat(
                    cloud.chatIdFor(uid, ownerUid), currentUserId, uid, ownerUid, otherName
                )
                _currentListingId.value = listingId
                _currentListingTitle.value = listingTitle
                _currentChatId.value = chat.chatId
                repository.markMessagesAsRead(chat.chatId, currentUserId)
                messagesJob?.cancel()
                _messages.value = emptyList()
                onChatReady(chat.chatId)
                messagesJob = viewModelScope.launch {
                    repository.getMessages(chat.chatId).collect { _messages.value = it }
                }
            } catch (e: Exception) {
                Log.e("ChatSync", "Unable to open chat", e)
                _chatError.value = e.message ?: "Unable to load conversation."
            }
        }
    }

    fun openChatFromInbox(
        chat: ChatEntity,
        currentUserId: Int,
        onChatReady: (Int) -> Unit
    ) {
        this.currentUserId = currentUserId
        viewModelScope.launch {
            try {
                // Use the existing conversation directly.
                _currentChatId.value = chat.chatId
                _currentListingId.value = chat.listingId
                _currentListingTitle.value = null
                // Mark incoming messages as read.
                repository.markMessagesAsRead(
                    chatId = chat.chatId,
                    currentUserId = currentUserId
                )
                // Stop observing the previous conversation.
                messagesJob?.cancel()
                // Clear previous messages.
                _messages.value = emptyList()
                onChatReady(chat.chatId)
                // Observe this existing conversation.
                messagesJob = viewModelScope.launch {
                    repository.getMessages(chat.chatId).collect {
                        _messages.value = it
                    }
                }
            } catch (e: Exception) {
                _chatError.value =
                    e.message ?: "Unable to load conversation."
            }
        }
    }

    fun sendMessage(text: String) {
        val chatId = _currentChatId.value
        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (chatId == null || uid == null) {
            _chatError.value = "Conversation is not ready."
            return
        }
        if (text.isBlank()) return
        viewModelScope.launch {
            val firestoreChatId = chatDao.getChatById(chatId)?.firestoreChatId
            if (firestoreChatId == null) {
                _chatError.value = "This is an old local chat."
                return@launch
            }
            val listing = _currentListingId.value?.let { listingDao.getListingById(it) }
            // The message listener saves it into Room
            cloud.sendMessage(
                firestoreChatId, uid, text.trim(),
                listing?.cloudId, _currentListingTitle.value
            ) { e ->
                Log.e("ChatSync", "Send failed", e)
                _chatError.value = e.message ?: "Unable to send message."
            }
        }
    }

    fun clearError() {
        _chatError.value = ""
    }
}

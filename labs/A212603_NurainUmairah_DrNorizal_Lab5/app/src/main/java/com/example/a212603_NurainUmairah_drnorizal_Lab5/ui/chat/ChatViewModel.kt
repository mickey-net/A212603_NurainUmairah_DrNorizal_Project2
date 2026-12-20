
package com.example.a212603_NurainUmairah_drnorizal_Lab5.ui.chat

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.local.ShareHubDatabase
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.local.entity.MessageEntity
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.repository.ChatRepository
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.repository.OfflineChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.local.entity.ChatEntity
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.local.dao.ChatUnreadCount
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class ChatViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository: ChatRepository =
        OfflineChatRepository(
            ShareHubDatabase.getDatabase(application).chatDao()
        )
    private val _messages =
        MutableStateFlow<List<MessageEntity>>(emptyList())
    val messages: StateFlow<List<MessageEntity>> = _messages
    private val _chats =
        MutableStateFlow<List<ChatEntity>>(emptyList())
    private val _unreadCounts =
        MutableStateFlow<List<ChatUnreadCount>>(emptyList())
    val unreadCounts: StateFlow<List<ChatUnreadCount>> = _unreadCounts
    private var unreadCountsJob: Job? = null
    val chats: StateFlow<List<ChatEntity>> = _chats
    private var chatsJob: Job? = null
    private val _currentChatId = MutableStateFlow<Int?>(null)
    private val _currentListingId = MutableStateFlow<Int?>(null)
    val currentListingId: StateFlow<Int?> = _currentListingId
    private val _currentListingTitle = MutableStateFlow<String?>(null)
    val currentListingTitle: StateFlow<String?> = _currentListingTitle
    val currentChatId: StateFlow<Int?> = _currentChatId
    private val _chatError = MutableStateFlow("")
    val chatError: StateFlow<String> = _chatError
    private var currentUserId: Int? = null
    private var messagesJob: Job? = null

    fun loadUserChats(userId: Int) {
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
        ownerId: Int,
        listingId: Int? = null,
        listingTitle: String? = null,
        onChatReady: (Int) -> Unit = {}
    ) {
        if (currentUserId == ownerId) {
            _chatError.value = "You cannot chat with yourself."
            return
        }

        this.currentUserId = currentUserId

        viewModelScope.launch {
            try {
                var chat = repository.getChatBetweenUsers(
                    currentUserId,
                    ownerId
                )

                if (chat == null) {
                    val newChat = ChatEntity(
                        userAId = currentUserId,
                        userBId = ownerId,
                        listingId = listingId
                    )

                    repository.createChat(newChat)

                    chat = repository.getChatBetweenUsers(
                        currentUserId,
                        ownerId
                    )
                }

                if (chat == null) {
                    _chatError.value = "Unable to create conversation."
                    return@launch
                }

                _currentListingId.value = listingId
                _currentListingTitle.value = listingTitle

                // Mark messages from the other user as read
                repository.markMessagesAsRead(
                    chatId = chat.chatId,
                    currentUserId = currentUserId
                )

                _currentChatId.value = chat.chatId
                onChatReady(chat.chatId)

                // Stop observing the previous conversation
                messagesJob?.cancel()

                // Clear previous messages
                _messages.value = emptyList()

                // Observe messages from the current conversation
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

    fun openChatFromInbox(
        chat: ChatEntity,
        currentUserId: Int,
        onChatReady: (Int) -> Unit
    ) {
        val otherUserId = if (chat.userAId == currentUserId) {
            chat.userBId
        } else {
            chat.userAId
        }

        openChat(
            currentUserId = currentUserId,
            ownerId = otherUserId,
            listingId = null,
            listingTitle = null,
            onChatReady = onChatReady
        )
    }


    fun sendMessage(text: String) {
        val chatId = _currentChatId.value
        val senderId = currentUserId

        if (chatId == null || senderId == null) {
            _chatError.value = "Conversation is not ready."
            return
        }

        if (text.isBlank()) return

        viewModelScope.launch {
            try {
                val message = MessageEntity(
                    chatId = chatId,
                    senderId = senderId,
                    text = text.trim(),
                    listingId = _currentListingId.value,
                    listingTitle = _currentListingTitle.value,
                    timestamp = System.currentTimeMillis()
                )

                repository.sendMessage(message)

            } catch (e: Exception) {
                _chatError.value =
                    e.message ?: "Unable to send message."
            }
        }
    }


    fun clearError() {
        _chatError.value = ""
    }
}

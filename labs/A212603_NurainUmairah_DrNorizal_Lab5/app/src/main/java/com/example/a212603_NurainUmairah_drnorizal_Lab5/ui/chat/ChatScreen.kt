
package com.example.a212603_NurainUmairah_drnorizal_Lab5.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.local.dao.ChatUnreadCount
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.local.entity.ChatEntity

@Composable
fun ChatScreen(
    chats: List<ChatEntity>,
    unreadCounts: List<ChatUnreadCount>,
    currentUserId: Int?,
    onBack: () -> Unit,
    onChatClick: (ChatEntity) -> Unit
) {
    PostScaffold(
        title = "Messages",
        onBack = onBack
    ) { padding ->

        if (currentUserId == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Please log in to view messages.",
                    style = MaterialTheme.typography.titleMedium
                )
            }

        } else if (chats.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "💬",
                    style = MaterialTheme.typography.displayLarge
                )

                Text(
                    text = "No conversations yet",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "Your conversations with other users will appear here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = chats,
                    key = { it.chatId }
                ) { chat ->

                    val otherUserId =
                        if (chat.userAId == currentUserId) {
                            chat.userBId
                        } else {
                            chat.userAId
                        }

                    val unreadCount = unreadCounts
                        .firstOrNull { it.chatId == chat.chatId }
                        ?.unreadCount ?: 0

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onChatClick(chat)
                            }
                            .padding(horizontal = 16.dp),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Card(
                                modifier = Modifier.size(48.dp),
                                shape = CircleShape,
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            ) {
                                BoxContent()
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 12.dp)
                            ) {
                                Text(
                                    text = "User #$otherUserId",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = chat.lastMessage.ifBlank {
                                        "Start a conversation"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                    maxLines = 1
                                )
                            }

                            // Show unread dot when messages are unread
                            if (unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = CircleShape
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BoxContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "💬",
            style = MaterialTheme.typography.titleLarge
        )
    }
}

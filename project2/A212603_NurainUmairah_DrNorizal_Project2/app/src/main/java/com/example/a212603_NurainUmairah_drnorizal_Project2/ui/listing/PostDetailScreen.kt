package com.example.a212603_NurainUmairah_drnorizal_Project2.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.Listing
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.PostCategory
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import android.util.Log
import com.google.firebase.auth.FirebaseAuth

/** Opens from "View details" on a PostCard. Shows one listing in full. */
@Composable
fun PostDetailScreen(
    listing: Listing?,
    currentUserId: Int?,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onChatClick: (Listing) -> Unit
) {
    PostScaffold(title = "Post details", onBack = onBack) { padding ->
        if (listing == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Post not found", style = MaterialTheme.typography.titleMedium)
            }
        } else {
            val category = listing.category ?: PostCategory.Free
            val colors = category.colors()
            val typeLine = buildString {
                append(category.label)
                listing.itemType?.let { append(" · ${it.label}") }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = colors.container,
                        contentColor = colors.content
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = listing.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(text = typeLine, style = MaterialTheme.typography.bodySmall)
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SummaryRow("Description", listing.description)
                        if (category == PostCategory.Sell) {
                            SummaryRow("Price", "RM ${listing.price}")
                        }
                        if (listing.pickupTime.isNotBlank()) {
                            val label = if (category == PostCategory.Lend) "Available when" else "Pick-up time"
                            SummaryRow(label, listing.pickupTime)
                        }
                        SummaryRow("Location", listing.location)
                        SummaryRow("Status", listing.statusLabel())
                        // Chat button - only show if the current user is not the owner
                        val myUid = FirebaseAuth.getInstance().currentUser?.uid
                        val isOwner = listing.ownerUid != null && listing.ownerUid == myUid
                        if (currentUserId != null && listing.ownerUid != null && !isOwner) {
                            Button(
                                onClick = { onChatClick(listing) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Chat with Owner")
                            }
                        }
                        if (currentUserId != null && isOwner) {
                            Button(
                                onClick = onDelete,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Text("Delete Listing")
                            }
                        }
                    }
                }
            }
        }
    }
}

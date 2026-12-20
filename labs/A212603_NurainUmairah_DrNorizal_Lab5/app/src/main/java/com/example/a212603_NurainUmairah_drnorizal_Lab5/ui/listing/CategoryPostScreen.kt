package com.example.a212603_NurainUmairah_drnorizal_Lab5.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.items
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.HomeCategory
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.Listing

// ---------------------------------------------------------------- Category history page

/** Opens when a category card on Home is tapped. Shows every post in that category. */
@Composable
fun CategoryPostsScreen(
    category: HomeCategory,
    posts: List<Listing>,
    onBack: () -> Unit,
    onPostClick: (Listing) -> Unit = {}
) {
    PostScaffold(title = category.title, onBack = onBack) { padding ->
        if (posts.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "No posts yet", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Tap + on the home screen to add the first one.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(posts) { post ->
                    PostCard(listing = post, onViewDetails = { onPostClick(post) })
                }
            }
        }
    }
}
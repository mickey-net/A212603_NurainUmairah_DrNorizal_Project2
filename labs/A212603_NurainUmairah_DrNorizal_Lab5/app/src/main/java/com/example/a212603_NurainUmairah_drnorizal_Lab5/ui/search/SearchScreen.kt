
package com.example.a212603_NurainUmairah_drnorizal_Lab5.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.HomeCategory
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.Listing

@Composable
fun SearchScreen(
    posts: List<Listing>,
    onBack: () -> Unit,
    onPostClick: (Listing) -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }

    val filteredPosts = posts.filter { post ->
        val matchesSearch =
            post.title.contains(searchQuery, ignoreCase = true) ||
                    post.description.contains(searchQuery, ignoreCase = true) ||
                    post.location.contains(searchQuery, ignoreCase = true)

        val matchesCategory =
            selectedCategory == "All" ||
                    HomeCategory.valueOf(selectedCategory).matches(post)

        matchesSearch && matchesCategory
    }.asReversed()

    PostScaffold(title = "Explore Listings", onBack = onBack) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = "Find something around your area",
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Search listings") },
                placeholder = {
                    Text("Try food, books, calculator...")
                },
                singleLine = true
            )

            Text(
                text = "Categories",
                style = MaterialTheme.typography.titleSmall
            )

            androidx.compose.foundation.layout.Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == "All",
                    onClick = { selectedCategory = "All" },
                    label = { Text("All") }
                )

                FilterChip(
                    selected = selectedCategory == HomeCategory.FreeFood.name,
                    onClick = {
                        selectedCategory = HomeCategory.FreeFood.name
                    },
                    label = { Text("Food") }
                )

                FilterChip(
                    selected = selectedCategory == HomeCategory.FreeNonFood.name,
                    onClick = {
                        selectedCategory = HomeCategory.FreeNonFood.name
                    },
                    label = { Text("Non-Food") }
                )
            }

            androidx.compose.foundation.layout.Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomeCategory.entries
                    .filter {
                        it != HomeCategory.FreeFood &&
                                it != HomeCategory.FreeNonFood
                    }
                    .forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category.name,
                            onClick = {
                                selectedCategory = category.name
                            },
                            label = { Text(category.title) }
                        )
                    }
            }

            Text(
                text = if (searchQuery.isBlank()) {
                    "Available Listings"
                } else {
                    "Search Results"
                },
                style = MaterialTheme.typography.titleMedium
            )

            if (filteredPosts.isEmpty()) {
                Text(
                    text = "No listings found. Try another keyword or category.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredPosts) { post ->
                        PostCard(
                            listing = post,
                            onViewDetails = {
                                onPostClick(post)
                            }
                        )
                    }
                }
            }
        }
    }
}

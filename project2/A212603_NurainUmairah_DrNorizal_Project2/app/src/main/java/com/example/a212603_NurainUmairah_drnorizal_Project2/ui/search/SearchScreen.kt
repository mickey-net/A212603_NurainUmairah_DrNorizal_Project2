
package com.example.a212603_NurainUmairah_drnorizal_Project2.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.pow
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.HomeCategory
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.Listing

@Composable
fun SearchScreen(
    posts: List<Listing>,
    currentLatitude: Double?,
    currentLongitude: Double?,
    onBack: () -> Unit,
    onPostClick: (Listing) -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    android.util.Log.d(
        "SEARCH_DEBUG",
        "Received posts: ${posts.size} | Titles: ${posts.map { it.title }}"
    )
    val filteredPosts = posts.filter { post ->
        val matchesSearch =
            post.title.contains(searchQuery, ignoreCase = true) ||
                    post.description.contains(searchQuery, ignoreCase = true) ||
                    post.location.contains(searchQuery, ignoreCase = true)
        val matchesCategory =
            selectedCategory == "All" ||
                    HomeCategory.valueOf(selectedCategory).matches(post)
        matchesSearch && matchesCategory
    }.let { filteredList ->

        if (currentLatitude != null && currentLongitude != null) {
            filteredList.sortedBy { post ->

                if (
                    post.pickupLatitude != null &&
                    post.pickupLongitude != null
                ) {
                    calculateDistanceKm(
                        currentLatitude,
                        currentLongitude,
                        post.pickupLatitude,
                        post.pickupLongitude
                    )
                } else {
                    Double.MAX_VALUE
                }
            }
        } else {
            filteredList.asReversed()
        }
    }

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

            Row(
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

            Row(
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
                        android.util.Log.d(
                            "DISTANCE_DEBUG",
                            """
                            Listing: ${post.title}
                            User Latitude: $currentLatitude
                            User Longitude: $currentLongitude
                            Pickup Latitude: ${post.pickupLatitude}
                            Pickup Longitude: ${post.pickupLongitude}
                            """.trimIndent()
                        )
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {

                            Text(
                                text = getDistanceLabel(
                                    currentLatitude = currentLatitude,
                                    currentLongitude = currentLongitude,
                                    pickupLatitude = post.pickupLatitude,
                                    pickupLongitude = post.pickupLongitude
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(end = 4.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )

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
}

private fun calculateDistanceKm(
    startLat: Double,
    startLon: Double,
    endLat: Double,
    endLon: Double
): Double {
    val earthRadiusKm = 6371.0
    val dLat = Math.toRadians(endLat - startLat)
    val dLon = Math.toRadians(endLon - startLon)
    val a = sin(dLat / 2).pow(2.0) +
            cos(Math.toRadians(startLat)) *
            cos(Math.toRadians(endLat)) *
            sin(dLon / 2).pow(2.0)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return earthRadiusKm * c
}

private fun getDistanceLabel(
    currentLatitude: Double?,
    currentLongitude: Double?,
    pickupLatitude: Double?,
    pickupLongitude: Double?
): String {
    if (
        currentLatitude == null ||
        currentLongitude == null ||
        pickupLatitude == null ||
        pickupLongitude == null
    ) {
        return "Distance unavailable"
    }
    val distance = calculateDistanceKm(
        currentLatitude,
        currentLongitude,
        pickupLatitude,
        pickupLongitude
    )
    return if (distance < 1) {
        "${(distance * 1000).toInt()} m away"
    } else {
        String.format("%.1f km away", distance)
    }
}

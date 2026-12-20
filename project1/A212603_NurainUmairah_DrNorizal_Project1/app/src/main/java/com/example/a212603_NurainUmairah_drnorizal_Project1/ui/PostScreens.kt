package com.example.a212603_NurainUmairah_drnorizal_Project1.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.remember
import com.example.a212603_NurainUmairah_drnorizal_Project1.data.HomeCategory
import com.example.a212603_NurainUmairah_drnorizal_Project1.data.ItemType
import com.example.a212603_NurainUmairah_drnorizal_Project1.data.Listing
import com.example.a212603_NurainUmairah_drnorizal_Project1.data.PostCategory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PostScaffold(
    title: String,
    onBack: () -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        content = content
    )
}

// ---------------------------------------------------------------- Free: Food / Non-food

@Composable
fun FreeTypeScreen(
    onTypeSelected: (ItemType) -> Unit,
    onBack: () -> Unit
) {
    PostScaffold(title = "Give for free", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "What are you giving away?",
                style = MaterialTheme.typography.headlineSmall
            )

            val foodColors = HomeCategory.FreeFood.colors()
            val nonFoodColors = HomeCategory.FreeNonFood.colors()

            TypeCard(
                emoji = "🍲",
                title = "Food",
                subtitle = "Cooked meals, groceries, baked goods",
                colors = foodColors,
                onClick = { onTypeSelected(ItemType.Food) }
            )
            TypeCard(
                emoji = "📦",
                title = "Non-food",
                subtitle = "Clothes, furniture, books, household items",
                colors = nonFoodColors,
                onClick = { onTypeSelected(ItemType.NonFood) }
            )
        }
    }
}

@Composable
private fun TypeCard(
    emoji: String,
    title: String,
    subtitle: String,
    colors: CategoryColorPair,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.container,
            contentColor = colors.content
        )
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = emoji, style = MaterialTheme.typography.displayMedium)
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

// ---------------------------------------------------------------- The form

@Composable
fun PostFormScreen(
    draft: Listing,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onPriceChange: (String) -> Unit,
    onPickupTimeChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit
) {
    var attempted by rememberSaveable { mutableStateOf(false) }

    val category = draft.category ?: PostCategory.Free
    val needsPrice = category == PostCategory.Sell
    val needsPickup = category == PostCategory.Free ||
            category == PostCategory.Sell ||
            category == PostCategory.Lend
    val screenTitle = if (draft.itemType != null) {
        "${category.label} · ${draft.itemType.label}"
    } else {
        category.label
    }

    val titleError = attempted && draft.title.isBlank()
    val descError = attempted && draft.description.isBlank()
    val locationError = attempted && draft.location.isBlank()
    val priceError = attempted && needsPrice && draft.price.toDoubleOrNull() == null
    val pickupError = attempted && needsPickup && draft.pickupTime.isBlank()

    PostScaffold(title = screenTitle, onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = category.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )

            if (category == PostCategory.Wanted) {
                Text(
                    text = "Non-food items only. Be specific about what you need.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            OutlinedTextField(
                value = draft.title,
                onValueChange = onTitleChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(if (category == PostCategory.Forum) "Topic" else "Title") },
                isError = titleError,
                supportingText = { if (titleError) Text("Please enter a title") },
                singleLine = true
            )

            OutlinedTextField(
                value = draft.description,
                onValueChange = onDescriptionChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Description") },
                isError = descError,
                supportingText = { if (descError) Text("Please enter a description") },
                minLines = 3
            )

            if (needsPrice) {
                OutlinedTextField(
                    value = draft.price,
                    onValueChange = onPriceChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Price (RM)") },
                    isError = priceError,
                    supportingText = { if (priceError) Text("Please enter a valid price") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            }

            if (needsPickup) {
                OutlinedTextField(
                    value = draft.pickupTime,
                    onValueChange = onPickupTimeChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(if (category == PostCategory.Lend) "Available when" else "Pick-up time")
                    },
                    placeholder = { Text("e.g. Today after 6 pm") },
                    isError = pickupError,
                    supportingText = { if (pickupError) Text("Please enter a time") },
                    singleLine = true
                )
            }

            OutlinedTextField(
                value = draft.location,
                onValueChange = onLocationChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Location") },
                isError = locationError,
                supportingText = { if (locationError) Text("Please enter a location") },
                singleLine = true
            )

            Button(
                onClick = {
                    attempted = true
                    val valid = draft.title.isNotBlank() &&
                            draft.description.isNotBlank() &&
                            draft.location.isNotBlank() &&
                            (!needsPrice || draft.price.toDoubleOrNull() != null) &&
                            (!needsPickup || draft.pickupTime.isNotBlank())
                    if (valid) onSubmit()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Submit")
            }
        }
    }
}

// ---------------------------------------------------------------- Confirmation

@Composable
fun PostSuccessScreen(
    listing: Listing,
    onDone: () -> Unit
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Posted! 🎉",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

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
                    SummaryRow("Category", listing.category?.label ?: "-")
                    listing.itemType?.let { SummaryRow("Type", it.label) }
                    SummaryRow("Title", listing.title)
                    SummaryRow("Description", listing.description)
                    if (listing.category == PostCategory.Sell) {
                        SummaryRow("Price", "RM ${listing.price}")
                    }
                    if (listing.pickupTime.isNotBlank()) {
                        SummaryRow("Pick-up", listing.pickupTime)
                    }
                    SummaryRow("Location", listing.location)
                }
            }

            Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
                Text("Back to home")
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Column {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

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

/**
 * One listing in a Category History page.
 * Collapsed: title, category/type, location and status.
 * Tap to expand: full description, pick-up time and price (Sell only).
 * Uses the same spring + rotating arrow animation as the Lab 3 category cards.
 */
@Composable
fun PostCard(
    listing: Listing,
    modifier: Modifier = Modifier,
    onViewDetails: () -> Unit = {}
) {
    val category = listing.category ?: PostCategory.Free
    val colors = category.colors()
    var expanded by rememberSaveable { mutableStateOf(false) }
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "arrowRotation"
    )

    val typeLine = buildString {
        append(category.label)
        listing.itemType?.let { append(" · ${it.label}") }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .clip(RoundedCornerShape(16.dp))
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.container,
            contentColor = colors.content
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // ---- Always visible (collapsed state) ----
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = listing.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    modifier = Modifier.rotate(arrowRotation)
                )
            }

            Text(text = typeLine, style = MaterialTheme.typography.bodySmall)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "\uD83D\uDCCD ${listing.location}",
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = listing.statusLabel(),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(
                            color = colors.content.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }

            // ---- Extra details (expanded state) ----
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier.padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryRow("Description", listing.description)
                    if (listing.pickupTime.isNotBlank()) {
                        val label = if (category == PostCategory.Lend) "Available when" else "Pick-up time"
                        SummaryRow(label, listing.pickupTime)
                    }
                    if (category == PostCategory.Sell) {
                        SummaryRow("Price", "RM ${listing.price}")
                    }
                    TextButton(
                        onClick = onViewDetails,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("View details")
                    }
                }
            }
        }
    }
}

/**
 * Listing has no status field yet, so the label is worked out from its category.
 * (Add a real status field later if you want Reserved / Collected, etc.)
 */
private fun Listing.statusLabel(): String = when (category) {
    PostCategory.Wanted -> "Looking"
    PostCategory.Forum -> "Open"
    else -> "Available"
}

// ---------------------------------------------------------------- Post detail (screen 6)

/** Opens from "View details" on a PostCard. Shows one listing in full. */
@Composable
fun PostDetailScreen(
    listing: Listing?,
    onBack: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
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
            )
            {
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
                    }
                    Button(
                        onClick = {
                            showDeleteDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Delete Listing")
                    }
                    if (showDeleteDialog) {
                        AlertDialog(
                            onDismissRequest = {
                                showDeleteDialog = false
                            },
                            title = {
                                Text("Delete Listing?")
                            },
                            text = {
                                Text("Are you sure you want to delete this listing?")
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        showDeleteDialog = false
                                        onDelete()
                                    }
                                ) {
                                    Text("Delete")
                                }
                            },
                            dismissButton = {
                                TextButton(
                                    onClick = {
                                        showDeleteDialog = false
                                    }
                                ) {
                                    Text("Cancel")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
package com.example.a212603_NurainUmairah_drnorizal_Lab5

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.text.font.FontWeight
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.HomeCategory
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.Listing

@Composable
fun BottomNavBar(
    onSearchClick: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onChatClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    hasUnreadMessages: Boolean = false,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(70.dp),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavItem("Home", Modifier.weight(1f), selected = true)
            NavItem(
                "Search",
                Modifier.weight(1f),
                onClick = onSearchClick
            )

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .clickable { onAddClick() }
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 28.sp
                )
            }

            NavItem(
                label = "Chat",
                modifier = Modifier.weight(1f),
                onClick = onChatClick,
                showDot = hasUnreadMessages
            )

            NavItem(
                "Profile",
                Modifier.weight(1f),
                onClick = onProfileClick
            )
        }
    }
}

@Composable
fun NavItem(
    label: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    showDot: Boolean = false,
    onClick: () -> Unit = {}
) {
    Box(
        modifier = modifier.clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSecondaryContainer
            }
        )

        if (showDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 12.dp)
                    .size(9.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape
                    )
            )
        }
    }
}

// Task 2: The introductory content is presented inside a Material 3 Card.
@Composable
fun DiscoverCard(
    image: Int,
    title: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxHeight(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = image),
                contentDescription = title,
                modifier = Modifier.size(70.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun LocationSection(
    location: String,
    isEditing: Boolean,
    onLocationChange: (String) -> Unit,
    onEditChange: (Boolean) -> Unit
) {
    var locationError by remember { mutableStateOf(false) }

    if (isEditing) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = location,
                    onValueChange = { newLocation ->
                        onLocationChange(newLocation)
                        locationError = newLocation.isBlank()
                    },
                    modifier = Modifier.weight(1f),
                    label = {
                        Text(
                            text = "Location",
                            color = MaterialTheme.colorScheme.secondary
                        )
                    },
                    isError = locationError,
                    singleLine = true
                )

                Button(
                    onClick = {
                        if (location.isBlank()) {
                            locationError = true
                        } else {
                            locationError = false
                            onEditChange(false)
                        }
                    }
                ) {
                    Text("Save")
                }
            }

            if (locationError) {
                Text(
                    text = "Please input location",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    } else {
        Text(
            text = "📍 $location",
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.clickable { onEditChange(true) }
        )
    }
}

@Composable
fun HomeCategoryCard(
    category: HomeCategory,
    color: Color,
    posts: List<Listing>,
    onCategoryClick: (HomeCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    CategoryCard(
        title = category.title,
        description = category.description,
        color = color,
        count = posts.count { category.matches(it) },
        onClick = { onCategoryClick(category) },
        modifier = modifier
    )
}

// Task 2: Material 3 Card. Tapping it opens the category page.
@Composable
fun CategoryCard(
    title: String,
    description: String,
    color: Color,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = color,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = when (count) {
                        0 -> "No posts yet"
                        1 -> "1 post"
                        else -> "$count posts"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Open $title"
            )
        }
    }
}
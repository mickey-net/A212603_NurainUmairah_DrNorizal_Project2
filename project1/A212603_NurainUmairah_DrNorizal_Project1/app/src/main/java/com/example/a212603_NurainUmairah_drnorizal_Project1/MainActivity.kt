package com.example.a212603_NurainUmairah_drnorizal_Project1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.isSystemInDarkTheme
import com.example.a212603_NurainUmairah_drnorizal_Project1.ui.colors
import com.example.a212603_NurainUmairah_drnorizal_Project1.data.HomeCategory
import com.example.a212603_NurainUmairah_drnorizal_Project1.data.Listing
import com.example.a212603_NurainUmairah_drnorizal_Project1.ui.theme.A212603_NurainUmairah_DrNorizal_Project1Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            A212603_NurainUmairah_DrNorizal_Project1Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) { //access theme
                    ShareHubApp()
                }
            }
        }
    }
}

@Composable
fun ShareHubScreen(
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    posts: List<Listing> = emptyList(),
    onAddClick: () -> Unit = {},
    onCategoryClick: (HomeCategory) -> Unit = {}
) {
    var location by remember { mutableStateOf("Kajang, Selangor") }
    var isEditingLocation by remember { mutableStateOf(false) }
    var isVolunteer by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 10.dp, top = 10.dp, end = 10.dp, bottom = 90.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ShareHub",
                    style = MaterialTheme.typography.displayLarge,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "🔔", fontSize = 26.sp)
                    Text(
                        text = "☰",
                        fontSize = 26.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            LocationSection(
                location = location,
                isEditing = isEditingLocation,
                onLocationChange = { location = it },
                onEditChange = { isEditingLocation = it }
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(label = "All", selected = true)
                FilterChip(label = "Food")
                FilterChip(label = "Non-Food")
            }

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Get started",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.secondary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DiscoverCard(
                    image = R.drawable.gift,
                    title = "See something",
                    modifier = Modifier.weight(1f)
                )
                DiscoverCard(
                    image = R.drawable.donation,
                    title = "Wait... I can give that away?",
                    modifier = Modifier.weight(1f)
                )
                DiscoverCard(
                    image = R.drawable.tips,
                    title = "Things you might not know",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Task 2: A Material 3 Card for the volunteering section.

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 3.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = "Volunteering",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Give a little, help a lot!",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                text = "Interested in volunteering?",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    Text(
                        text = "Be part of a caring community. " +
                                "Small actions can make someone's day better.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )

                    Button(
                        onClick = {
                            isVolunteer = !isVolunteer
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(
                            text = if (isVolunteer) "You're part of the team! 💚"
                            else "Join us →"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Task 2: Category cards use coordinated pastel colours.
            // Task 1: tapping a card navigates to that category's page.
            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HomeCategoryCard(HomeCategory.FreeFood, HomeCategory.FreeFood.colors().container, posts, onCategoryClick, Modifier.weight(1f))
                HomeCategoryCard(HomeCategory.FreeNonFood, HomeCategory.FreeNonFood.colors().container, posts, onCategoryClick, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HomeCategoryCard(HomeCategory.ForSale, HomeCategory.ForSale.colors().container, posts, onCategoryClick, Modifier.weight(1f))
                HomeCategoryCard(HomeCategory.Borrow, HomeCategory.Borrow.colors().container, posts, onCategoryClick, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HomeCategoryCard(HomeCategory.Wanted, HomeCategory.Wanted.colors().container, posts, onCategoryClick, Modifier.weight(1f))
                HomeCategoryCard(HomeCategory.Forum, HomeCategory.Forum.colors().container, posts, onCategoryClick, Modifier.weight(1f))
            }
        }

        BottomNavBar(
            onAddClick = onAddClick,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(8.dp)
        )
    }
}

@Composable
private fun FilterChip(label: String, selected: Boolean = false) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.secondaryContainer
            )
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            color = if (selected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

@Composable
fun BottomNavBar(
    onAddClick: () -> Unit = {},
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
            NavItem("Search", Modifier.weight(1f))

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

            NavItem("Chat", Modifier.weight(1f))
            NavItem("Profile", Modifier.weight(1f))
        }
    }
}

@Composable
fun NavItem(
    label: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSecondaryContainer
            }
        )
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
private fun HomeCategoryCard(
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

@Preview(
    name = "ShareHub - Light Mode",
    showBackground = true
)
@Composable
fun ShareHubLightPreview() {
    A212603_NurainUmairah_DrNorizal_Project1Theme(darkTheme = false) {
        ShareHubScreen(isDarkTheme = false)
    }
}

@Preview(
    name = "ShareHub - Dark Mode",
    showBackground = true
)
@Composable
fun ShareHubDarkPreview() {
    A212603_NurainUmairah_DrNorizal_Project1Theme(darkTheme = true) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            ShareHubScreen(isDarkTheme = true)
        }
    }
}
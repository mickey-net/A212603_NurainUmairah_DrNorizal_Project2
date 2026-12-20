package com.example.a212603_NurainUmairah_drnorizal_Project2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.IconButton
import com.example.a212603_NurainUmairah_drnorizal_Project2.ui.colors
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.HomeCategory
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.Listing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.horizontalScroll
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.width
import com.example.a212603_NurainUmairah_drnorizal_Project2.ui.*
import com.example.a212603_NurainUmairah_drnorizal_Project2.ui.components.LocationSection
import com.example.a212603_NurainUmairah_drnorizal_Project2.ui.theme.A212603_NurainUmairah_DrNorizal_Lab5Theme

@Composable
fun ShareHubScreen(
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    posts: List<Listing> = emptyList(),
    isLoggedIn: Boolean = false,
    locationMessage: String? = null,
    isCommunityMember: Boolean = false,
    hasUnreadMessages: Boolean = false, // ADD THIS
    onJoinCommunityClick: () -> Unit = {},
    onLoginRequired: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onChatClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onCategoryClick: (HomeCategory) -> Unit = {},
    isLoadingLocation: Boolean = false,
    currentLocation: String = "Kajang, Selangor",
    onUseCurrentLocationClick: () -> Unit = {}
){
    var location by remember(currentLocation) {
        mutableStateOf(currentLocation)
    }
    var isEditingLocation by remember { mutableStateOf(false) }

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
                    IconButton(
                        onClick = onNotificationClick
                    ) {
                        Text(
                            text = "🔔",
                            fontSize = 26.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            LocationSection(
                location = location,
                isEditing = isEditingLocation,
                isLoading = isLoadingLocation,
                locationMessage = locationMessage,
                onLocationChange = { location = it },
                onEditChange = { isEditingLocation = it },
                onUseCurrentLocation = onUseCurrentLocationClick
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Get started",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.secondary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DiscoverCard(
                    image = R.drawable.gift,
                    title = "See Something?",
                    description = "Have extra food or unused items? Share them instead of letting them go to waste!",
                    modifier = Modifier.width(230.dp),
                    colorPair = if (isDarkTheme)
                        CategoryColorPair(DeepPeach, PastelPeach)
                    else
                        CategoryColorPair(PastelPeach, DeepPeach)
                )

                DiscoverCard(
                    image = R.drawable.donation,
                    title = "Give It Away!",
                    description = "Your unused items could become someone else's treasure. Share with your community!",
                    modifier = Modifier.width(230.dp),
                    colorPair = if (isDarkTheme)
                        CategoryColorPair(DeepMint, PastelMint)
                    else
                        CategoryColorPair(PastelMint, DeepMint)
                )

                DiscoverCard(
                    image = R.drawable.tips,
                    title = "Did You Know?",
                    description = "Food waste in landfills releases methane, a greenhouse gas that contributes to climate change.",
                    modifier = Modifier.width(230.dp),
                    colorPair = if (isDarkTheme)
                        CategoryColorPair(DeepLavender, PastelLavender)
                    else
                        CategoryColorPair(PastelLavender, DeepLavender)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Task 2: A Material 3 Card for the volunteering section.

            JoinCommunityCard(
                isLoggedIn = isLoggedIn,
                isJoined = isCommunityMember,
                onJoinClick = {
                    if (isLoggedIn) {
                        onJoinCommunityClick()
                    } else {
                        onLoginRequired()
                    }
                }
            )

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
            onSearchClick = onSearchClick,
            hasUnreadMessages = hasUnreadMessages,
            onAddClick = onAddClick,
            onChatClick = onChatClick,
            onProfileClick = onProfileClick,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(8.dp)
        )
    }
}

@Composable
private fun DiscoverCard(
    colorPair: CategoryColorPair,
    image: Int,
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    var isFlipped by remember { mutableStateOf(false) }

    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        label = "Card Flip Animation"
    )

    Card(
        modifier = modifier
            .height(150.dp)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clickable {
                isFlipped = !isFlipped
            },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorPair.container
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        if (rotation <= 90f) {

            // FRONT SIDE
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = image),
                    contentDescription = title,
                    modifier = Modifier.size(75.dp),
                    contentScale = ContentScale.Fit
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Tap to discover →",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

        } else {

            // BACK SIDE
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        rotationY = 180f
                    }
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "",
                    fontSize = 25.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = description,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Tap to flip back ↩",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun JoinCommunityCard(
    isLoggedIn: Boolean,
    isJoined: Boolean,
    onJoinClick: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (isJoined) 180f else 0f,
        animationSpec = spring(
            dampingRatio = 0.75f,
            stiffness = 160f
        ),
        label = "communityFlip"
    )

    val containerColor by animateColorAsState(
        targetValue = if (isJoined) {
            PastelMint
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        label = "communityColor"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12 * density
            },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            if (rotation <= 90f) {

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "SHAREHUB COMMUNITY 🌱",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Column {
                        Text(
                            "Good things happen when we share.",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            "Join us and make a little difference.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = onJoinClick
                    ) {
                        Text(
                            if (isLoggedIn) "Join Us ✨"
                            else "Login to Join ✨"
                        )
                    }
                }
            } else {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationY = 180f
                        },
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "WELCOME TO SHAREHUB 🌿",
                        style = MaterialTheme.typography.labelLarge,
                        color = DeepMint
                    )
                    Column {
                        Text(
                            "You're one of us!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = DeepMint
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "Let's share more and waste less together.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DeepMint
                        )
                    }
                    Text(
                        "✓ ACTIVE COMMUNITY MEMBER",
                        style = MaterialTheme.typography.labelMedium,
                        color = DeepMint
                    )
                }
            }
        }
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

@Preview(
    name = "ShareHub - Light Mode",
    showBackground = true
)
@Composable
fun ShareHubLightPreview() {
    A212603_NurainUmairah_DrNorizal_Lab5Theme(darkTheme = false) {
        ShareHubScreen(isDarkTheme = false)
    }
}

@Preview(
    name = "ShareHub - Dark Mode",
    showBackground = true
)
@Composable
fun ShareHubDarkPreview() {
    A212603_NurainUmairah_DrNorizal_Lab5Theme(darkTheme = true) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            ShareHubScreen(isDarkTheme = true)
        }
    }
}
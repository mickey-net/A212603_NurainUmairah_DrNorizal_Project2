package com.example.a212603_drnorizal_lab3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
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
import androidx.compose.ui.draw.rotate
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
import com.example.a212603_drnorizal_lab3.ui.theme.A212603_DrNorizal_Lab3Theme
import com.example.a212603_drnorizal_lab3.ui.theme.CategoryBlue
import com.example.a212603_drnorizal_lab3.ui.theme.CategoryLavender
import com.example.a212603_drnorizal_lab3.ui.theme.CategoryMint
import com.example.a212603_drnorizal_lab3.ui.theme.CategoryPeach
import com.example.a212603_drnorizal_lab3.ui.theme.CategoryText
import com.example.a212603_drnorizal_lab3.ui.theme.CategoryYellow
import com.example.a212603_drnorizal_lab3.ui.theme.PoppinsFont
import androidx.compose.foundation.isSystemInDarkTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            A212603_DrNorizal_Lab3Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) { //access theme
                    ShareHubScreen()
                }
            }
        }
    }
}

@Composable
fun ShareHubScreen(
    isDarkTheme: Boolean = isSystemInDarkTheme()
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
                    containerColor = Color(0xFFE5F5E9)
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
                                .background(Color(0xFFC8EBD3)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = "Volunteering",
                                tint = Color(0xFF187A45),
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
                                color = Color(0xFF184D32)
                            )

                            Text(
                                text = "Interested in volunteering?",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF456451)
                            )
                        }
                    }

                    Text(
                        text = "Be part of a caring community. " +
                                "Small actions can make someone's day better.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF456451)
                    )

                    Button(
                        onClick = {
                            isVolunteer = !isVolunteer
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF187A45)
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
            // Task 3: Each card expands when tapped.
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                CategoryCard(
                    title = "Free food",
                    description = "Share or discover food that is available for free.",
                    color = CategoryMint,
                    modifier = Modifier.weight(1f)
                )
                CategoryCard(
                    title = "Free non-food",
                    description = "Share useful items that are no longer needed.",
                    color = CategoryBlue,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                CategoryCard(
                    title = "For sale",
                    description = "Find affordable second-hand or other listed items.",
                    color = CategoryYellow,
                    modifier = Modifier.weight(1f)
                )
                CategoryCard(
                    title = "Borrow",
                    description = "Find items that can be borrowed from the community.",
                    color = CategoryLavender,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Keep the fifth category full-width to balance the two-column layout.
            CategoryCard(
                title = "Wanted",
                description = "Post or discover items that people are looking for.",
                color = CategoryPeach,
                modifier = Modifier.fillMaxWidth()
            )
        }

        BottomNavBar(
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
fun BottomNavBar(modifier: Modifier = Modifier) {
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

// Task 2: Material 3 Card. Task 3: Expand/collapse animation.
@Composable
fun CategoryCard(
    title: String,
    description: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f, //arrow pusing 180 degree
        label = "categoryArrowRotation"
    )

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = color,
            contentColor = CategoryText
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize( //perubahan kotak
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
                .clickable { expanded = !expanded }
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontFamily = PoppinsFont
                )

                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse category" else "Expand category",
                    modifier = Modifier.rotate(arrowRotation)
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Preview(
    name = "ShareHub - Light Mode",
    showBackground = true
)
@Composable
fun ShareHubLightPreview() {
    A212603_DrNorizal_Lab3Theme(darkTheme = false) {
        ShareHubScreen(isDarkTheme = false)
    }
}

@Preview(
    name = "ShareHub - Dark Mode",
    showBackground = true
)
@Composable
fun ShareHubDarkPreview() {
    A212603_DrNorizal_Lab3Theme(darkTheme = true) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            ShareHubScreen(isDarkTheme = true)
        }
    }
}

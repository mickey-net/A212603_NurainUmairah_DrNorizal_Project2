package com.example.a212603_drnorizal_lab2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.*
import androidx.compose.foundation.clickable
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.tooling.preview.Preview

val PoppinsFont = FontFamily( Font(R.font.poppins) )
//cannot change value
// variable can change value

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { // initialize interface when start
        super.onCreate(savedInstanceState) // pastikan dah complete before display
        setContent { // starts building UI
            MaterialTheme { // style
                ShareHubScreen() // call custom screen
            }
        }
    }
}


@Composable
fun ShareHubScreen() {

    // mutable and save data
    var location by remember { mutableStateOf("Kajang, Selangor") }
    var isEditing by remember { mutableStateOf(false) }
    var isVolunteer by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ShareHub",
                    fontSize = 32.sp,
                    fontFamily = PoppinsFont,
                    fontStyle = FontStyle.Italic,
                    color = Color(0xFF008000)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row( horizontalArrangement = Arrangement.spacedBy(12.dp) )
                    {
                        Text("🔔", fontSize = 26.sp)
                        Text( "☰", fontSize = 26.sp, color = Color(0xFF266A5E) )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            LocationSection( //func in parent
                location = location,
                isEditing = isEditing,
                onLocationChange = { location = it },
                onEditChange = { isEditing = it }
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row( horizontalArrangement = Arrangement.spacedBy(12.dp))
            {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF008000))
                        .padding(horizontal = 24.dp, vertical = 10.dp)
                ) { Text("All", color = Color.White) }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFE9F1E7))
                        .padding(horizontal = 24.dp, vertical = 10.dp)
                ) { Text("Food") }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFE9F1E7))
                        .padding(horizontal = 24.dp, vertical = 10.dp)
                ) { Text("Non-Food") }
            }

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Get started",
                fontSize = 26.sp,
                fontFamily = PoppinsFont
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row( horizontalArrangement = Arrangement.spacedBy(10.dp) )
            {
                DiscoverCard(
                    image = R.drawable.gift,
                    title = "See something",
                    modifier = Modifier.weight(1f)
                )
                DiscoverCard(
                    image = R.drawable.donation,
                    title = "Wait..I can give that away?",
                    modifier = Modifier.weight(1f)
                )
                DiscoverCard(
                    image = R.drawable.tips,
                    title = "Things might not know",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF2EB72E))
            ) {
                var volunteerMessage by remember { mutableStateOf("") }
                Column( modifier = Modifier.padding(12.dp) )
                {
                    Text(
                        text = if (isVolunteer) "Thanks for supporting ShareHub!" else "Interested in volunteering?",
                        color = Color.White,
                        fontFamily = PoppinsFont
                    )
                    Button(
                        onClick = { isVolunteer = true },
                        colors = ButtonDefaults.buttonColors( containerColor = Color(0xFF1D701D) )
                    ) {
                        Text(
                            text = if (isVolunteer) "Joined" else "Yes",
                            color = Color.White,
                            fontFamily = PoppinsFont
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text( text = volunteerMessage, color = Color(0xFF92DA92) )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row( horizontalArrangement = Arrangement.spacedBy(12.dp))
            {
                CategoryBox(
                    "Free food",
                    Color(0xFFDFF1E2),
                    Modifier.weight(1f)
                )

                CategoryBox(
                    "Free non-food",
                    Color(0xFFFFE6D6),
                    Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row( horizontalArrangement = Arrangement.spacedBy(12.dp) )
            {
                CategoryBox(
                    "For sale",
                    Color(0xFFDCEEFF),
                    Modifier.weight(1f) // sediakan satu ruang f : float
                )
                CategoryBox(
                    "Borrow",
                    Color(0xFFEDE4FF),
                    Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            CategoryBox(
                "Wanted",
                Color(0xFFFFF5C9),
                Modifier.fillMaxWidth(0.5f)
            )

        }

        BottomNavBar(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-8).dp) //gerakkan ke atas
                .padding(8.dp)
        )
    }
}

@Composable
fun BottomNavBar(modifier: Modifier = Modifier) {

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(70.dp)
            .shadow(10.dp, RoundedCornerShape(30.dp))
            .clip(RoundedCornerShape(30.dp))
            .background(Color(0xFFF0F0F0))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        NavItem("Home", Modifier.weight(1f), selected = true)
        NavItem("Search", Modifier.weight(1f))

        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Color(0xFF1D701D)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "+",
                color = Color.White,
                fontSize = 28.sp
            )
        }
        NavItem("Chat", Modifier.weight(1f))
        NavItem("Profile", Modifier.weight(1f))
    }
}

@Composable
fun NavItem(
    label: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontFamily = PoppinsFont,
            color = if (selected) Color(0xFF2E7D62) else Color(0xFF555555)
        )
    }
}

@Composable
fun DiscoverCard(
    image: Int,
    title: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(130.dp)
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF5F2EA))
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
            fontSize = 13.sp,
            fontFamily = PoppinsFont,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp
        )
    }
}

@Composable
fun LocationSection( //child - stateless and reusable
    location: String,
    isEditing: Boolean,
    onLocationChange: (String) -> Unit,
    onEditChange: (Boolean) -> Unit
) {

    var locationError by remember { mutableStateOf(true) }

    if (isEditing) {

        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = location,
                    onValueChange = {
                        onLocationChange(it)
                        locationError = false // clear error when user types
                    },
                    modifier = Modifier.weight(1f),
                    isError = locationError
                )

                Button(
                    onClick = {
                        if (location.isBlank()) {
                            locationError = true
                        } else {
                            locationError = false
                            onEditChange(false)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF008000)
                    )
                ) {
                    Text("Save")
                }
            }

            if (locationError) {
                Text(
                    text = "Please input location",
                    color = Color.Red,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

    } else {

        Text(
            text = "📍 $location",
            modifier = Modifier.clickable {
                onEditChange(true)
            }
        )
    }
}

@Composable
fun CategoryBox(
    title: String,
    color: Color,
    modifier: Modifier
) {
    Box(
        modifier = modifier
            .height(60.dp)
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text( text = title, fontSize = 18.sp )
    }
}
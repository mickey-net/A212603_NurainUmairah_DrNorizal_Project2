package com.example.a212603_NurainUmairah_drnorizal_Lab5.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.HomeCategory
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.ItemType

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
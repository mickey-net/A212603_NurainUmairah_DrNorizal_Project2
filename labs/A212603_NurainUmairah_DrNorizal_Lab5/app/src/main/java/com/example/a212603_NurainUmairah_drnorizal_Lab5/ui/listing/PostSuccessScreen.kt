package com.example.a212603_NurainUmairah_drnorizal_Lab5.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.Listing
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.PostCategory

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
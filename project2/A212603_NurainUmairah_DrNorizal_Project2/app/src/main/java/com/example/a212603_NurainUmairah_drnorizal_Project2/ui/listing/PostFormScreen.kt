package com.example.a212603_NurainUmairah_drnorizal_Project2.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository.PickupLocationResult
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.Listing
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.PostCategory
import androidx.compose.material3.Checkbox
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import android.util.Log

@Composable
fun PostFormScreen(
    draft: Listing,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onPriceChange: (String) -> Unit,
    onPickupTimeChange: (String) -> Unit,
    pickupSearchResults: List<PickupLocationResult>,
    isSearchingPickupLocation: Boolean,
    onSearchPickupLocation: (String) -> Unit,
    onPickupLocationSelected: (PickupLocationResult) -> Unit,
    onClearPickupSearchResults: () -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit
) {
    Log.d("PILIHAN", "this is pilihan")
    var attempted by rememberSaveable { mutableStateOf(false) }
    var hasAgreed by rememberSaveable { mutableStateOf(false) }
    var pickupSearchQuery by rememberSaveable {
        mutableStateOf("")
    }
    val category = draft.category ?: PostCategory.Free
    Log.d("SHAREHUB_CATEGORY", "Category: $category")
    Log.d("SHAREHUB_CATEGORY", "Item Type: ${draft.itemType}")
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
    val priceError = attempted && needsPrice && draft.price <= 0f
    val pickupError = attempted && needsPickup && draft.pickupTime.isBlank()
    val pickupLocationError = attempted &&
            needsPickup &&
            (draft.pickupLatitude == null || draft.pickupLongitude == null)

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
                    value = if (draft.price == 0f) "" else if (draft.price % 1f == 0f) draft.price.toInt().toString() else draft.price.toString(),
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

            if (needsPickup) {
                Text(
                    text = "Pickup Location",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "Search and select the exact location where the item can be collected.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )

                OutlinedTextField(
                    value = pickupSearchQuery,
                    onValueChange = {
                        pickupSearchQuery = it
                        onClearPickupSearchResults()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Search pickup address") },
                    placeholder = { Text("e.g. Dengkil, Selangor") },
                    singleLine = true
                )

                Button(
                    onClick = {
                        onSearchPickupLocation(pickupSearchQuery)
                    },
                    enabled = pickupSearchQuery.isNotBlank() &&
                            !isSearchingPickupLocation,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Search Location")
                }

                if (isSearchingPickupLocation) {
                    CircularProgressIndicator()
                    Text("Searching for locations...")
                }

                if (pickupSearchResults.isNotEmpty()) {
                    Text(
                        text = "Select your pickup location:",
                        style = MaterialTheme.typography.titleSmall
                    )

                    pickupSearchResults.forEach { result ->
                        Button(
                            onClick = {
                                onPickupLocationSelected(result)
                                pickupSearchQuery = result.address
                                onClearPickupSearchResults()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(result.address)
                        }
                    }
                }

                if (draft.pickupAddress.isNotBlank()) {
                    Text(
                        text = "Selected pickup location:",
                        style = MaterialTheme.typography.titleSmall
                    )

                    Text(
                        text = draft.pickupAddress,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (pickupLocationError) {
                    Text(
                        text = "Please search and select a valid pickup location.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = hasAgreed,
                    onCheckedChange = { hasAgreed = it }
                )

                Text(
                    text = "I confirm that the information provided is accurate and the item is safe and appropriate to share.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Button(
                onClick = {
                    attempted = true
                    val valid = draft.title.isNotBlank() &&
                            draft.description.isNotBlank() &&
                            draft.location.isNotBlank() &&
                            (!needsPrice || draft.price > 0f) &&
                            (!needsPickup || draft.pickupTime.isNotBlank()) &&
                            (!needsPickup || (
                                    draft.pickupLatitude != null &&
                                            draft.pickupLongitude != null
                                    )) &&
                            hasAgreed
                    if (valid) onSubmit()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Submit")
            }
        }
    }
}
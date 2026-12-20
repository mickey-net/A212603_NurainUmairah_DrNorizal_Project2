package com.example.a212603_NurainUmairah_drnorizal_Project2.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.Listing
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.PostCategory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostScaffold(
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

@Composable
fun SummaryRow(label: String, value: String) {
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

/**
 * Listing has no status field yet, so the label is worked out from its category.
 * (Add a real status field later if you want Reserved / Collected, etc.)
 */
fun Listing.statusLabel(): String = when (category) {
    PostCategory.Wanted -> "Looking"
    PostCategory.Forum -> "Open"
    else -> "Available"
}
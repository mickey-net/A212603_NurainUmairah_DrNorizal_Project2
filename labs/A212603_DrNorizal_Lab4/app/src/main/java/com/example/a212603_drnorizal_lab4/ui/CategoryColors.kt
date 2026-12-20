package com.example.a212603_drnorizal_lab4.ui

import androidx.compose.ui.graphics.Color
import com.example.a212603_drnorizal_lab4.data.PostCategory
import com.example.a212603_drnorizal_lab4.ui.theme.CategoryBlue
import com.example.a212603_drnorizal_lab4.ui.theme.CategoryLavender
import com.example.a212603_drnorizal_lab4.ui.theme.CategoryMint
import com.example.a212603_drnorizal_lab4.ui.theme.CategoryPeach
import com.example.a212603_drnorizal_lab4.ui.theme.CategoryYellow

/** Same pastel colours as the home screen category cards (used by the bottom sheet). */
fun PostCategory.color(): Color = when (this) {
    PostCategory.Free -> CategoryMint
    PostCategory.Sell -> CategoryYellow
    PostCategory.Lend -> CategoryLavender
    PostCategory.Wanted -> CategoryPeach
    PostCategory.Forum -> CategoryBlue
}

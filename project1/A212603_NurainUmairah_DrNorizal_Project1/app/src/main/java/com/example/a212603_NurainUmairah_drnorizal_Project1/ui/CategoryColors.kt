package com.example.a212603_NurainUmairah_drnorizal_Project1.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.a212603_NurainUmairah_drnorizal_Project1.data.HomeCategory
import com.example.a212603_NurainUmairah_drnorizal_Project1.data.PostCategory

// Warna Pastel Pilihan Anda (Sesuai sebagai Container di Light Mode / Content di Dark Mode)
val PastelMint = Color(0xFFDFF1E2) //0xFFDFF1E2
val PastelBlue = Color(0xFFDCEEFF)
val PastelYellow = Color(0xFFFFF5C9)
val PastelLavender = Color(0xFFEDE4FF)
val PastelPeach = Color(0xFFFFE6D6)

// Pasangan Warna Gelap (Untuk Teks di Light Mode / Container di Dark Mode)
val DeepMint = Color(0xFF134E2B)
val DeepBlue = Color(0xFF0B466E)
val DeepYellow = Color(0xFF5C4800)
val DeepLavender = Color(0xFF3E2278)
val DeepPeach = Color(0xFF6B2D0B)

@Immutable
data class CategoryColorPair(
    val container: Color,
    val content: Color
)

@Immutable
data class ShareHubCategoryColors(
    val freeFood: CategoryColorPair,
    val freeNonFood: CategoryColorPair,
    val forSale: CategoryColorPair,
    val borrow: CategoryColorPair,
    val wanted: CategoryColorPair,
    val forum: CategoryColorPair
)

// 1. Light Mode: Latar belakang pastel lembut + teks warna pekat yang sepadan
val LightCategoryColors = ShareHubCategoryColors(
    freeFood = CategoryColorPair(container = PastelMint, content = DeepMint),
    freeNonFood = CategoryColorPair(container = PastelBlue, content = DeepBlue),
    forSale = CategoryColorPair(container = PastelYellow, content = DeepYellow),
    borrow = CategoryColorPair(container = PastelLavender, content = DeepLavender),
    wanted = CategoryColorPair(container = PastelPeach, content = DeepPeach),
    forum = CategoryColorPair(container = Color(0xFFECEEF2), content = Color(0xFF2B303A))
)

// 2. Dark Mode: Latar belakang gelap pekat + teks menggunakan warna pastel asal anda
val DarkCategoryColors = ShareHubCategoryColors(
    freeFood = CategoryColorPair(container = DeepMint, content = PastelMint),
    freeNonFood = CategoryColorPair(container = DeepBlue, content = PastelBlue),
    forSale = CategoryColorPair(container = DeepYellow, content = PastelYellow),
    borrow = CategoryColorPair(container = DeepLavender, content = PastelLavender),
    wanted = CategoryColorPair(container = DeepPeach, content = PastelPeach),
    forum = CategoryColorPair(container = Color(0xFF32363F), content = Color(0xFFE2E5EC))
)

val LocalCategoryColors = staticCompositionLocalOf { LightCategoryColors }

@Composable
@ReadOnlyComposable
fun HomeCategory.colors(): CategoryColorPair {
    val palette = LocalCategoryColors.current
    return when (this) {
        HomeCategory.FreeFood -> palette.freeFood
        HomeCategory.FreeNonFood -> palette.freeNonFood
        HomeCategory.ForSale -> palette.forSale
        HomeCategory.Borrow -> palette.borrow
        HomeCategory.Wanted -> palette.wanted
        HomeCategory.Forum -> palette.forum
    }
}

@Composable
@ReadOnlyComposable
fun PostCategory.colors(): CategoryColorPair = when (this) {
    PostCategory.Free -> HomeCategory.FreeFood.colors()
    PostCategory.Sell -> HomeCategory.ForSale.colors()
    PostCategory.Lend -> HomeCategory.Borrow.colors()
    PostCategory.Wanted -> HomeCategory.Wanted.colors()
    PostCategory.Forum -> HomeCategory.Forum.colors()
}

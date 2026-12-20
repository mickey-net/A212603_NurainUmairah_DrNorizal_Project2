package com.example.a212603_NurainUmairah_drnorizal_Project2.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.a212603_NurainUmairah_drnorizal_Project2.R

// Must stay ABOVE Typography: top-level vals are initialised top to bottom.
val PoppinsFont = FontFamily(Font(R.font.poppins))

// Material's default sizes/weights, used only for the styles you did not customise.
private val MaterialDefaults = Typography()

val Typography = Typography(
    // ---- your original five styles (unchanged) ----
    displayLarge = TextStyle(
        fontFamily = PoppinsFont,
        fontWeight = FontWeight.Normal,
        fontSize = 32.sp
    ),
    displayMedium = TextStyle(
        fontFamily = PoppinsFont,
        fontWeight = FontWeight.Normal,
        fontSize = 26.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = PoppinsFont,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = PoppinsFont,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp
    ),
    bodySmall = TextStyle(
        fontFamily = PoppinsFont,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),

    // ---- the rest: Material defaults, but in Poppins so every screen matches ----
    displaySmall = MaterialDefaults.displaySmall.copy(fontFamily = PoppinsFont),
    headlineLarge = MaterialDefaults.headlineLarge.copy(fontFamily = PoppinsFont),
    headlineMedium = MaterialDefaults.headlineMedium.copy(fontFamily = PoppinsFont),
    headlineSmall = MaterialDefaults.headlineSmall.copy(fontFamily = PoppinsFont),
    titleLarge = MaterialDefaults.titleLarge.copy(fontFamily = PoppinsFont),
    titleMedium = MaterialDefaults.titleMedium.copy(fontFamily = PoppinsFont),
    titleSmall = MaterialDefaults.titleSmall.copy(fontFamily = PoppinsFont),
    labelLarge = MaterialDefaults.labelLarge.copy(fontFamily = PoppinsFont),
    labelMedium = MaterialDefaults.labelMedium.copy(fontFamily = PoppinsFont),
    labelSmall = MaterialDefaults.labelSmall.copy(fontFamily = PoppinsFont)
)
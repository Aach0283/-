package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

// Rounded friendly Arabic display font (Baloo Bhaijaan 2)
val SouqDisplayFont = FontFamily(
    Font(R.font.baloo_bhaijaan_2, FontWeight.Normal),
    Font(R.font.baloo_bhaijaan_2, FontWeight.Medium),
    Font(R.font.baloo_bhaijaan_2, FontWeight.SemiBold),
    Font(R.font.baloo_bhaijaan_2, FontWeight.Bold)
)

// Warm readable Arabic body font (Tajawal)
val SouqBodyFont = FontFamily(
    Font(R.font.tajawal, FontWeight.Normal),
    Font(R.font.tajawal, FontWeight.Medium),
    Font(R.font.tajawal, FontWeight.SemiBold),
    Font(R.font.tajawal, FontWeight.Bold)
)

val SouqTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = SouqDisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 42.sp,
        color = SouqInk
    ),
    headlineMedium = TextStyle(
        fontFamily = SouqDisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 34.sp,
        color = SouqInk
    ),
    headlineSmall = TextStyle(
        fontFamily = SouqDisplayFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 30.sp,
        color = SouqInk
    ),
    titleLarge = TextStyle(
        fontFamily = SouqDisplayFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
        color = SouqInk
    ),
    titleMedium = TextStyle(
        fontFamily = SouqBodyFont,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        color = SouqInk
    ),
    titleSmall = TextStyle(
        fontFamily = SouqBodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = SouqInk
    ),
    bodyLarge = TextStyle(
        fontFamily = SouqBodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        color = SouqInk
    ),
    bodyMedium = TextStyle(
        fontFamily = SouqBodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp,
        color = SouqInkSoft
    ),
    labelLarge = TextStyle(
        fontFamily = SouqDisplayFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 20.sp,
        color = SouqInk
    ),
    labelMedium = TextStyle(
        fontFamily = SouqBodyFont,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = SouqInk
    ),
    labelSmall = TextStyle(
        fontFamily = SouqBodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = SouqInkSoft
    )
)

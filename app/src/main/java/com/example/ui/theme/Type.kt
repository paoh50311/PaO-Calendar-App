package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val PadaukFontFamily = FontFamily(
    Font(R.font.padauk, FontWeight.Normal),
    Font(R.font.padauk, FontWeight.Medium),
    Font(R.font.padauk, FontWeight.Bold)
)

val DisplayFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

private val Deep3DShadow = Shadow(
    color = Color(0x40000000),
    offset = Offset(1.5f, 2.5f),
    blurRadius = 3.5f
)

private val Soft3DShadow = Shadow(
    color = Color(0x2E000000),
    offset = Offset(1f, 1.8f),
    blurRadius = 2.4f
)

private val Micro3DShadow = Shadow(
    color = Color(0x22000000),
    offset = Offset(0.8f, 1.2f),
    blurRadius = 1.6f
)

val AppTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.25).sp,
        shadow = Deep3DShadow
    ),
    headlineMedium = TextStyle(
        fontFamily = PadaukFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 34.sp,
        shadow = Deep3DShadow
    ),
    headlineSmall = TextStyle(
        fontFamily = PadaukFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 30.sp,
        shadow = Deep3DShadow
    ),
    titleLarge = TextStyle(
        fontFamily = PadaukFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 28.sp,
        shadow = Soft3DShadow
    ),
    titleMedium = TextStyle(
        fontFamily = PadaukFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        shadow = Soft3DShadow
    ),
    titleSmall = TextStyle(
        fontFamily = PadaukFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 22.sp,
        shadow = Micro3DShadow
    ),
    bodyLarge = TextStyle(
        fontFamily = PadaukFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 24.sp,
        shadow = Micro3DShadow
    ),
    bodyMedium = TextStyle(
        fontFamily = PadaukFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        shadow = Micro3DShadow
    ),
    bodySmall = TextStyle(
        fontFamily = PadaukFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = PadaukFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        shadow = Micro3DShadow
    ),
    labelMedium = TextStyle(
        fontFamily = PadaukFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        shadow = Micro3DShadow
    ),
    labelSmall = TextStyle(
        fontFamily = PadaukFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp
    )
)

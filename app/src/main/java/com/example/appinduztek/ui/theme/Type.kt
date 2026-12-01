package com.example.appinduztek.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/*
 * Escala tipográfica basada en la de Material 3, con títulos más firmes.
 * Si más adelante agregas una fuente propia (res/font), basta con cambiar
 * AppFontFamily y toda la app la usará.
 */
private val AppFontFamily = FontFamily.SansSerif

private val base = Typography()

val AppTypography = Typography(
    displayLarge = base.displayLarge.copy(fontFamily = AppFontFamily),
    displayMedium = base.displayMedium.copy(fontFamily = AppFontFamily),
    displaySmall = base.displaySmall.copy(fontFamily = AppFontFamily),

    headlineLarge = base.headlineLarge.copy(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.25).sp
    ),
    headlineMedium = base.headlineMedium.copy(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Bold
    ),
    headlineSmall = base.headlineSmall.copy(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.SemiBold
    ),

    titleLarge = base.titleLarge.copy(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.SemiBold
    ),
    titleMedium = base.titleMedium.copy(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.SemiBold
    ),
    titleSmall = base.titleSmall.copy(fontFamily = AppFontFamily),

    bodyLarge = base.bodyLarge.copy(fontFamily = AppFontFamily),
    bodyMedium = base.bodyMedium.copy(fontFamily = AppFontFamily),
    bodySmall = base.bodySmall.copy(fontFamily = AppFontFamily),

    labelLarge = base.labelLarge.copy(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.SemiBold
    ),
    labelMedium = base.labelMedium.copy(fontFamily = AppFontFamily),
    labelSmall = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
)

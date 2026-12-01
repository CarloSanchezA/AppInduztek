package com.example.appinduztek.ui.theme

import androidx.compose.ui.graphics.Color

/*
 * Paleta de marca AppInduztek.
 *
 * - Primario: azul industrial (derivado del #0D6EFD original, oscurecido
 *   en modo claro para cumplir contraste AA sobre fondos blancos).
 * - Secundario: ámbar "eléctrico", para acentos y advertencias suaves.
 * - Terciario: verde azulado, para información complementaria.
 *
 * Los nombres siguen los roles de Material 3. Las pantallas NUNCA deben usar
 * estos valores directamente: siempre MaterialTheme.colorScheme.* o
 * MaterialTheme.extendedColors.* para que funcionen en claro y oscuro.
 */

// ---------- Modo claro ----------
internal val PrimaryLight = Color(0xFF0A58CA)
internal val OnPrimaryLight = Color(0xFFFFFFFF)
internal val PrimaryContainerLight = Color(0xFFD8E6FF)
internal val OnPrimaryContainerLight = Color(0xFF001A41)

internal val SecondaryLight = Color(0xFF7A5900)
internal val OnSecondaryLight = Color(0xFFFFFFFF)
internal val SecondaryContainerLight = Color(0xFFFFDEA0)
internal val OnSecondaryContainerLight = Color(0xFF261900)

internal val TertiaryLight = Color(0xFF006A60)
internal val OnTertiaryLight = Color(0xFFFFFFFF)
internal val TertiaryContainerLight = Color(0xFF9EF2E4)
internal val OnTertiaryContainerLight = Color(0xFF00201C)

internal val ErrorLight = Color(0xFFBA1A1A)
internal val OnErrorLight = Color(0xFFFFFFFF)
internal val ErrorContainerLight = Color(0xFFFFDAD6)
internal val OnErrorContainerLight = Color(0xFF410002)

internal val BackgroundLight = Color(0xFFF8F9FF)
internal val OnBackgroundLight = Color(0xFF191C20)
internal val SurfaceLight = Color(0xFFF8F9FF)
internal val OnSurfaceLight = Color(0xFF191C20)
internal val SurfaceVariantLight = Color(0xFFDFE2EB)
internal val OnSurfaceVariantLight = Color(0xFF43474E)
internal val OutlineLight = Color(0xFF73777F)
internal val OutlineVariantLight = Color(0xFFC3C6CF)
internal val InverseSurfaceLight = Color(0xFF2E3036)
internal val InverseOnSurfaceLight = Color(0xFFEFF0F7)
internal val InversePrimaryLight = Color(0xFFADC6FF)

internal val SurfaceContainerLowestLight = Color(0xFFFFFFFF)
internal val SurfaceContainerLowLight = Color(0xFFF2F3FA)
internal val SurfaceContainerLight = Color(0xFFECEEF4)
internal val SurfaceContainerHighLight = Color(0xFFE6E8EE)
internal val SurfaceContainerHighestLight = Color(0xFFE1E2E8)

// ---------- Modo oscuro ----------
internal val PrimaryDark = Color(0xFFADC6FF)
internal val OnPrimaryDark = Color(0xFF002E69)
internal val PrimaryContainerDark = Color(0xFF004494)
internal val OnPrimaryContainerDark = Color(0xFFD8E2FF)

internal val SecondaryDark = Color(0xFFF6BE3B)
internal val OnSecondaryDark = Color(0xFF402D00)
internal val SecondaryContainerDark = Color(0xFF5C4200)
internal val OnSecondaryContainerDark = Color(0xFFFFDEA0)

internal val TertiaryDark = Color(0xFF82D5C8)
internal val OnTertiaryDark = Color(0xFF003731)
internal val TertiaryContainerDark = Color(0xFF005048)
internal val OnTertiaryContainerDark = Color(0xFF9EF2E4)

internal val ErrorDark = Color(0xFFFFB4AB)
internal val OnErrorDark = Color(0xFF690005)
internal val ErrorContainerDark = Color(0xFF93000A)
internal val OnErrorContainerDark = Color(0xFFFFDAD6)

internal val BackgroundDark = Color(0xFF111318)
internal val OnBackgroundDark = Color(0xFFE1E2E9)
internal val SurfaceDark = Color(0xFF111318)
internal val OnSurfaceDark = Color(0xFFE1E2E9)
internal val SurfaceVariantDark = Color(0xFF43474E)
internal val OnSurfaceVariantDark = Color(0xFFC3C6CF)
internal val OutlineDark = Color(0xFF8D9199)
internal val OutlineVariantDark = Color(0xFF43474E)
internal val InverseSurfaceDark = Color(0xFFE1E2E9)
internal val InverseOnSurfaceDark = Color(0xFF2E3036)
internal val InversePrimaryDark = Color(0xFF0A58CA)

internal val SurfaceContainerLowestDark = Color(0xFF0C0E13)
internal val SurfaceContainerLowDark = Color(0xFF191C20)
internal val SurfaceContainerDark = Color(0xFF1D2024)
internal val SurfaceContainerHighDark = Color(0xFF282A2F)
internal val SurfaceContainerHighestDark = Color(0xFF33353A)

// ---------- Colores semánticos extra (éxito / advertencia) ----------
internal val SuccessLight = Color(0xFF1B6D2F)
internal val OnSuccessLight = Color(0xFFFFFFFF)
internal val SuccessContainerLight = Color(0xFFA6F4AE)
internal val OnSuccessContainerLight = Color(0xFF002108)

internal val WarningLight = Color(0xFF8A5100)
internal val OnWarningLight = Color(0xFFFFFFFF)
internal val WarningContainerLight = Color(0xFFFFDCBE)
internal val OnWarningContainerLight = Color(0xFF2C1600)

internal val SuccessDark = Color(0xFF8BD793)
internal val OnSuccessDark = Color(0xFF003913)
internal val SuccessContainerDark = Color(0xFF00531E)
internal val OnSuccessContainerDark = Color(0xFFA6F4AE)

internal val WarningDark = Color(0xFFFFB870)
internal val OnWarningDark = Color(0xFF4A2800)
internal val WarningContainerDark = Color(0xFF693C00)
internal val OnWarningContainerDark = Color(0xFFFFDCBE)

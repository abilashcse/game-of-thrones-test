package com.abilash.gotcharacters.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val GotBlack = Color(0xFF0D0D0D)
val GotCharcoal = Color(0xFF1A1A1A)
val GotDarkGrey = Color(0xFF2A2A2A)
val GotGold = Color(0xFFD4A843)
val GotBrightGold = Color(0xFFE8C868)
val GotDimGold = Color(0xFF8B7539)
val GotCrimson = Color(0xFF8B0000)
val GotBloodRed = Color(0xFFC41E3A)
val GotIceBlue = Color(0xFF5B9BD5)
val GotSilver = Color(0xFFB0B0B0)
val GotParchment = Color(0xFFE8DCC8)
val GotSteel = Color(0xFF4A4A4A)

private val GotColorScheme = darkColorScheme(
    primary = GotGold,
    onPrimary = GotBlack,
    primaryContainer = GotDimGold,
    onPrimaryContainer = GotParchment,
    secondary = GotCrimson,
    onSecondary = GotParchment,
    secondaryContainer = GotDarkGrey,
    onSecondaryContainer = GotSilver,
    tertiary = GotIceBlue,
    onTertiary = GotBlack,
    background = GotBlack,
    onBackground = GotParchment,
    surface = GotCharcoal,
    onSurface = GotParchment,
    surfaceVariant = GotDarkGrey,
    onSurfaceVariant = GotSilver,
    error = GotBloodRed,
    onError = GotParchment,
    outline = GotDimGold,
    outlineVariant = GotSteel,
)

private val GotTypography = Typography(
    displayLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        letterSpacing = 2.sp,
    ),
    headlineLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        letterSpacing = 1.5.sp,
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        letterSpacing = 1.sp,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        letterSpacing = 0.5.sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        letterSpacing = 0.5.sp,
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        letterSpacing = 0.3.sp,
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        letterSpacing = 0.2.sp,
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        letterSpacing = 0.2.sp,
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        letterSpacing = 1.sp,
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        letterSpacing = 1.5.sp,
    ),
)

@Composable
fun GOTTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GotColorScheme,
        typography = GotTypography,
        content = content,
    )
}

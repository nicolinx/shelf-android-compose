package com.nicodemus.shelf.core.designsystem

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

internal val Teal10 = Color(0xFF0A3C40)
internal val Teal20 = Color(0xFF124A4F)
internal val Teal40 = Color(0xFF1B5E63)
internal val Teal80 = Color(0xFF9BCFD3)
internal val Teal90 = Color(0xFFD3EBEC)

internal val Amber10 = Color(0xFF472A00)
internal val Amber20 = Color(0xFF5C3B00)
internal val Amber40 = Color(0xFF7A4E1D)
internal val Amber80 = Color(0xFFF0BE7A)
internal val Amber90 = Color(0xFFFCEBC8)

internal val LightColorScheme = lightColorScheme(
    primary = Teal40,
    onPrimary = Color.White,
    primaryContainer = Teal90,
    onPrimaryContainer = Teal10,
    secondary = Color(0xFF4A6363),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCE8E8),
    onSecondaryContainer = Color(0xFF05201F),
    tertiary = Amber40,
    onTertiary = Color.White,
    tertiaryContainer = Amber90,
    onTertiaryContainer = Amber20,
    background = Color(0xFFF6F9F9),
    onBackground = Color(0xFF14211F),
    surface = Color(0xFFF6F9F9),
    onSurface = Color(0xFF14211F),
    surfaceVariant = Color(0xFFDAE5E4),
    onSurfaceVariant = Color(0xFF4A5B59),
    outline = Color(0xFF6F7F7D),
    outlineVariant = Color(0xFFC5D3D2),
    surfaceBright = Color(0xFFF6F9F9),
    surfaceDim = Color(0xFFD6DDDD),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF0F5F5),
    surfaceContainer = Color(0xFFEAF0F0),
    surfaceContainerHigh = Color(0xFFE4EBEA),
    surfaceContainerHighest = Color(0xFFDEE6E5),
    inverseSurface = Color(0xFF2B3231),
    inverseOnSurface = Color(0xFFECF2F1),
    inversePrimary = Teal80
)

internal val DarkColorScheme = darkColorScheme(
    primary = Teal80,
    onPrimary = Color(0xFF00363A),
    primaryContainer = Teal20,
    onPrimaryContainer = Teal90,
    secondary = Color(0xFFB0CCCC),
    onSecondary = Color(0xFF1B3535),
    secondaryContainer = Color(0xFF324B4B),
    onSecondaryContainer = Color(0xFFCCE8E8),
    tertiary = Amber80,
    onTertiary = Amber10,
    tertiaryContainer = Color(0xFF673F0A),
    onTertiaryContainer = Amber90,
    background = Color(0xFF0E1514),
    onBackground = Color(0xFFDDE4E3),
    surface = Color(0xFF0E1514),
    onSurface = Color(0xFFDDE4E3),
    surfaceVariant = Color(0xFF3F4948),
    onSurfaceVariant = Color(0xFFBFC9C8),
    outline = Color(0xFF899392),
    outlineVariant = Color(0xFF3F4948),
    surfaceBright = Color(0xFF343B3A),
    surfaceDim = Color(0xFF0E1514),
    surfaceContainerLowest = Color(0xFF090F0F),
    surfaceContainerLow = Color(0xFF161D1D),
    surfaceContainer = Color(0xFF1A2121),
    surfaceContainerHigh = Color(0xFF242B2B),
    surfaceContainerHighest = Color(0xFF2F3636),
    inverseSurface = Color(0xFFDDE4E3),
    inverseOnSurface = Color(0xFF2B3231),
    inversePrimary = Teal40
)

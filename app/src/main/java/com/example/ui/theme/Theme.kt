package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.AppThemeMode

@Immutable
data class CrownPalette(
    val isDarkMode: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val diamondTint: Color,
    val surfaceElevated: Color,
    val cardBg: Color,
    val cardBorder: Color,
    val navBg: Color,
    val navSelectedBg: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val gold: Color,
    val goldBright: Color,
    val goldDark: Color
)

private val ClassicRoyalPalette = CrownPalette(
    isDarkMode = false,
    bgTop = ClassicBgTop,
    bgMid = ClassicBgMid,
    bgBottom = ClassicBgBottom,
    diamondTint = ClassicDiamondTint,
    surfaceElevated = ClassicSurface,
    cardBg = ClassicCard,
    cardBorder = ClassicCardBorder,
    navBg = ClassicNavBg,
    navSelectedBg = ClassicNavSelected,
    textPrimary = ClassicTextPrimary,
    textSecondary = ClassicTextSecondary,
    gold = CrownGold,
    goldBright = CrownGoldBright,
    goldDark = CrownGoldDark
)

private val DarkObsidianPalette = CrownPalette(
    isDarkMode = true,
    bgTop = DarkBgTop,
    bgMid = DarkBgMid,
    bgBottom = DarkBgBottom,
    diamondTint = DarkDiamondTint,
    surfaceElevated = DarkSurface,
    cardBg = DarkCard,
    cardBorder = DarkCardBorder,
    navBg = DarkNavBg,
    navSelectedBg = DarkNavSelected,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    gold = CrownGold,
    goldBright = CrownGoldBright,
    goldDark = CrownGoldDark
)

val LocalCrownPalette = staticCompositionLocalOf { ClassicRoyalPalette }

private val ClassicColorScheme = darkColorScheme(
    primary = CrownGold,
    onPrimary = Color(0xFF1F1500),
    secondary = EmeraldGem,
    onSecondary = Color.White,
    tertiary = TrophyPurple,
    background = ClassicBgMid,
    onBackground = ClassicTextPrimary,
    surface = ClassicSurface,
    onSurface = ClassicTextPrimary,
    surfaceVariant = ClassicCard,
    onSurfaceVariant = ClassicTextSecondary,
    outline = ClassicCardBorder,
    error = CheckRed
)

private val DarkRoyalColorScheme = darkColorScheme(
    primary = CrownGold,
    onPrimary = Color(0xFF1F1500),
    secondary = EmeraldGem,
    onSecondary = Color.White,
    tertiary = TrophyPurple,
    background = DarkBgMid,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkCard,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkCardBorder,
    error = CheckRed
)

@Composable
fun CrownChessTheme(
    themeMode: AppThemeMode = AppThemeMode.CLASSIC,
    content: @Composable () -> Unit
) {
    val isDark = themeMode == AppThemeMode.DARK
    val palette = if (isDark) DarkObsidianPalette else ClassicRoyalPalette
    val colorScheme = if (isDark) DarkRoyalColorScheme else ClassicColorScheme

    CompositionLocalProvider(LocalCrownPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

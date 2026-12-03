package com.nutricore.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.nutricore.app.domain.model.ThemeMode

private val LightColors = lightColorScheme(
    primary = RoyalBlue,
    onPrimary = Color.White,
    primaryContainer = IceBlueContainer,
    onPrimaryContainer = OnIceBlueContainer,
    secondary = RosePink,
    onSecondary = Color.White,
    secondaryContainer = SoftPinkContainer,
    onSecondaryContainer = OnSoftPinkContainer,
    tertiary = VividRubyRed,
    onTertiary = Color.White,
    tertiaryContainer = SoftRedContainer,
    onTertiaryContainer = OnSoftRedContainer,
    background = PorcelainBackground,
    onBackground = DeepNavyInk,
    surface = PureWhite,
    onSurface = DeepNavyInk,
    surfaceVariant = SoftSlateSurface,
    onSurfaceVariant = MutedSlateInk,
    outline = HairlineBorder,
    outlineVariant = HairlineBorder.copy(alpha = 0.7f),
    error = CrimsonRed,
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkCardSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextMuted,
    outline = DarkOutline,
    outlineVariant = DarkOutline.copy(alpha = 0.65f),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A)
)

@Composable
fun NutriCoreTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = NutriCoreTypography,
        content = content
    )
}

package com.mohammed.notes.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalConfiguration

private val DarkColorScheme = darkColorScheme(
    primary = Mint,
    onPrimary = Ink,
    primaryContainer = MintContainer,
    onPrimaryContainer = OnMintContainer,
    inversePrimary = RoyalInk,
    secondary = OnInkMuted,
    onSecondary = Ink,
    secondaryContainer = NightSurfaceVariant,
    onSecondaryContainer = OnInk,
    tertiary = Saffron,
    onTertiary = Ink,
    tertiaryContainer = Saffron,
    onTertiaryContainer = Ink,
    background = NightBackground,
    onBackground = OnInk,
    surface = InkRaised,
    onSurface = OnInk,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = OnInkMuted,
    surfaceContainerLowest = NightContainerLowest,
    surfaceContainerLow = NightContainerLow,
    surfaceContainer = InkRaised,
    surfaceContainerHigh = NightContainerHigh,
    surfaceContainerHighest = NightContainerHighest,
    surfaceBright = NightContainerHighest,
    surfaceDim = NightContainerLowest,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
    scrim = Color.Black,
    inverseSurface = OnInk,
    inverseOnSurface = Ink,
)

private val LightColorScheme = lightColorScheme(
    primary = RoyalInk,
    onPrimary = Color.White,
    primaryContainer = RoyalInkContainer,
    onPrimaryContainer = OnRoyalInkContainer,
    inversePrimary = Mint,
    secondary = PaperInkMuted,
    onSecondary = PaperSurface,
    secondaryContainer = PaperContainerHigh,
    onSecondaryContainer = Ink,
    tertiary = SaffronText,
    onTertiary = Color.White,
    tertiaryContainer = Saffron,
    onTertiaryContainer = Ink,
    background = PaperBackground,
    onBackground = Ink,
    surface = PaperSurface,
    onSurface = Ink,
    surfaceVariant = PaperSurface,
    onSurfaceVariant = PaperInkMuted,
    surfaceContainerLowest = PaperSurface,
    surfaceContainerLow = PaperBackground,
    surfaceContainer = PaperContainer,
    surfaceContainerHigh = PaperContainerHigh,
    surfaceContainerHighest = PaperContainerHighest,
    surfaceBright = PaperSurface,
    surfaceDim = PaperContainerHighest,
    outline = PaperOutline,
    outlineVariant = PaperOutlineVariant,
    error = ErrorLight,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
    scrim = Color.Black,
    inverseSurface = Ink,
    inverseOnSurface = OnInk,
)

private val ColorScheme.isLight: Boolean
    get() = background.luminance() > 0.5f

/** The brand colour that is legible *as text or an icon* on the current background. */
val ColorScheme.accent: Color
    get() = primary

/** Fill of the brand panel at the top of each screen: always dark, always [OnInk] text. */
val ColorScheme.inkPanel: Color
    get() = if (isLight) Ink else InkRaised

/**
 * The page colour of an open note: a pale wash of its ink in light, a deep one in dark, so
 * long-form text keeps the scheme's own contrast while the page still belongs to its card.
 */
fun ColorScheme.notePage(id: Int?): Color =
    if (id == null) background else lerp(background, noteInk(id), if (isLight) 0.38f else 0.16f)

/**
 * Material 3 exposes no `onSurfaceDisabled` role in this version, so disabled content is
 * derived from the muted content role at the documented 38% alpha.
 */
val ColorScheme.disabledContent: Color
    get() = onSurfaceVariant.copy(alpha = 0.38f)

/**
 * The palette is the app's identity, so it is never handed to Material You extraction.
 * Switching schemes is animated by [ThemeRevealHost], not by interpolating tokens here.
 */
@Composable
fun NotesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Same size ladder for both locales; Arabic swaps in its own metrics (no
    // letter-spacing, taller leading). A locale change recreates the activity.
    val locale = LocalConfiguration.current.locales[0]
    val typography = remember(locale) {
        if (locale.language == "ar") Typography.forArabic else Typography
    }

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = typography,
        shapes = NotesShapes,
        content = content
    )
}

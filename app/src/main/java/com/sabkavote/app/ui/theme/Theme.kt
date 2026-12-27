package com.sabkavote.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BrandSaffron = Color(0xFFC2410C)
val BrandSaffronBright = Color(0xFFFB923C)
val LikeEmerald = Color(0xFF047857)
val LikeEmeraldBright = Color(0xFF34D399)
val DislikeRose = Color(0xFFBE123C)
val DislikeRoseBright = Color(0xFFFB7185)
val AutoIndigo = Color(0xFF4338CA)
val AutoIndigoBright = Color(0xFFA5B4FC)

private val LightColors = lightColorScheme(
    primary = BrandSaffron,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFEDD5),
    onPrimaryContainer = Color(0xFF7C2D12),
    secondary = AutoIndigo,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E7FF),
    onSecondaryContainer = Color(0xFF312E81),
    tertiary = LikeEmerald,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD1FAE5),
    onTertiaryContainer = Color(0xFF064E3B),
    error = DislikeRose,
    onError = Color.White,
    errorContainer = Color(0xFFFFE4E6),
    onErrorContainer = Color(0xFF881337),
    background = Color(0xFFFAF7F2),
    onBackground = Color(0xFF181615),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF181615),
    surfaceVariant = Color(0xFFF3EEE6),
    onSurfaceVariant = Color(0xFF5C5349),
    outline = Color(0xFFDFD6C7),
    outlineVariant = Color(0xFFA89C8A),
)

private val DarkColors = darkColorScheme(
    primary = BrandSaffronBright,
    onPrimary = Color(0xFF1A0F08),
    primaryContainer = Color(0xFF3A2114),
    onPrimaryContainer = Color(0xFFFFEDD5),
    secondary = AutoIndigoBright,
    onSecondary = Color(0xFF141736),
    secondaryContainer = Color(0xFF1F2347),
    onSecondaryContainer = Color(0xFFE0E7FF),
    tertiary = LikeEmeraldBright,
    onTertiary = Color(0xFF062118),
    tertiaryContainer = Color(0xFF0C2E24),
    onTertiaryContainer = Color(0xFFD1FAE5),
    error = DislikeRoseBright,
    onError = Color(0xFF250910),
    errorContainer = Color(0xFF38131D),
    onErrorContainer = Color(0xFFFFE4E6),
    background = Color(0xFF0F1115),
    onBackground = Color(0xFFF4F1EC),
    surface = Color(0xFF171B22),
    onSurface = Color(0xFFF4F1EC),
    surfaceVariant = Color(0xFF1F2530),
    onSurfaceVariant = Color(0xFFA6B0C2),
    outline = Color(0xFF303949),
    outlineVariant = Color(0xFF54617A),
)

@Composable
fun SabkaVoteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}

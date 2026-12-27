package com.sabkavote.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Meta Astryx-inspired precision neutral tokens with a single refined accent
object AstryxTokens {
    // Obsidian dark canvas (default editorial dark-first mode)
    val CanvasDark = Color(0xFF0A0B0E)
    val SurfaceDark = Color(0xFF13151B)
    val SurfaceElevatedDark = Color(0xFF1B1E27)
    val HairlineDark = Color(0x1FFFFFFF) // 12% crisp white hairline
    val HairlineStrongDark = Color(0x33FFFFFF)
    val TextPrimaryDark = Color(0xFFF5F6FA)
    val TextSecondaryDark = Color(0xFFA0A6B8)

    // Light crisp neutral fallback
    val CanvasLight = Color(0xFFF6F7F9)
    val SurfaceLight = Color(0xFFFFFFFF)
    val SurfaceElevatedLight = Color(0xFFEEF0F4)
    val HairlineLight = Color(0x140A0B0E)
    val TextPrimaryLight = Color(0xFF0E1015)
    val TextSecondaryLight = Color(0xFF5D6372)

    // Focused single brand accent + semantic vote accents
    val Accent = Color(0xFF6366F1)       // Astryx electric indigo
    val AccentSoft = Color(0x286366F1)
    val Like = Color(0xFF10B981)         // Emerald
    val LikeSoft = Color(0x2810B981)
    val Dislike = Color(0xFFF43F5E)      // Coral Rose
    val DislikeSoft = Color(0x28F43F5E)
    val VerifyBlue = Color(0xFF38BDF8)   // Crisp verified badge
}

private val AstryxDarkScheme = darkColorScheme(
    primary = AstryxTokens.Accent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF202247),
    onPrimaryContainer = Color(0xFFE0E2FF),
    secondary = AstryxTokens.VerifyBlue,
    onSecondary = Color(0xFF06202C),
    secondaryContainer = Color(0xFF132635),
    onSecondaryContainer = Color(0xFFCFF2FF),
    tertiary = AstryxTokens.Like,
    onTertiary = Color(0xFF032318),
    tertiaryContainer = Color(0xFF0B2E22),
    onTertiaryContainer = Color(0xFFBDF8DE),
    error = AstryxTokens.Dislike,
    onError = Color.White,
    errorContainer = Color(0xFF3B131E),
    onErrorContainer = Color(0xFFFFD8DF),
    background = AstryxTokens.CanvasDark,
    onBackground = AstryxTokens.TextPrimaryDark,
    surface = AstryxTokens.SurfaceDark,
    onSurface = AstryxTokens.TextPrimaryDark,
    surfaceVariant = AstryxTokens.SurfaceElevatedDark,
    onSurfaceVariant = AstryxTokens.TextSecondaryDark,
    outline = AstryxTokens.HairlineDark,
    outlineVariant = AstryxTokens.HairlineStrongDark,
)

private val AstryxLightScheme = lightColorScheme(
    primary = Color(0xFF4F46E5),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = Color(0xFF1E1B4B),
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    tertiary = Color(0xFF059669),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD1FAE5),
    onTertiaryContainer = Color(0xFF064E3B),
    error = Color(0xFFE11D48),
    onError = Color.White,
    errorContainer = Color(0xFFFFE4E6),
    onErrorContainer = Color(0xFF881337),
    background = AstryxTokens.CanvasLight,
    onBackground = AstryxTokens.TextPrimaryLight,
    surface = AstryxTokens.SurfaceLight,
    onSurface = AstryxTokens.TextPrimaryLight,
    surfaceVariant = AstryxTokens.SurfaceElevatedLight,
    onSurfaceVariant = AstryxTokens.TextSecondaryLight,
    outline = AstryxTokens.HairlineLight,
    outlineVariant = Color(0x280A0B0E),
)

@Composable
fun SabkaVoteTheme(
    darkTheme: Boolean = true, // Dark-first Astryx visual language
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) AstryxDarkScheme else AstryxLightScheme,
        content = content,
    )
}

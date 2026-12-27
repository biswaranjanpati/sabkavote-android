package com.sabkavote.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Clean crisp light palette matching the uploaded reference design
object VoteTokens {
    val Bg = Color(0xFFFFFFFF)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceMuted = Color(0xFFF3F5F9)
    val SurfaceInput = Color(0xFFF6F7FB)
    val Border = Color(0xFFE5E9F0)
    val BorderStrong = Color(0xFFD0D7E2)

    val TextPrimary = Color(0xFF101828)
    val TextSecondary = Color(0xFF667085)
    val TextTertiary = Color(0xFF98A2B3)

    val Blue = Color(0xFF1D63ED)
    val BlueSoft = Color(0xFFEAF1FF)
    val VerifiedBlue = Color(0xFF1D9BF0)

    val Like = Color(0xFF189E4A)
    val LikeSolid = Color(0xFF1E9B4B)
    val LikeSoft = Color(0xFFE6F6EC)

    val Dislike = Color(0xFFE03E3E)
    val DislikeSolid = Color(0xFFE54848)
    val DislikeSoft = Color(0xFFFDECEC)

    val Gold = Color(0xFFF5B700)
    val Silver = Color(0xFFC0C7D2)
    val Bronze = Color(0xFFCD8B5B)
}

private val LightVoteScheme = lightColorScheme(
    primary = VoteTokens.Blue,
    onPrimary = Color.White,
    primaryContainer = VoteTokens.BlueSoft,
    onPrimaryContainer = VoteTokens.Blue,
    secondary = VoteTokens.VerifiedBlue,
    onSecondary = Color.White,
    secondaryContainer = VoteTokens.SurfaceMuted,
    onSecondaryContainer = VoteTokens.TextPrimary,
    tertiary = VoteTokens.Like,
    onTertiary = Color.White,
    tertiaryContainer = VoteTokens.LikeSoft,
    onTertiaryContainer = VoteTokens.Like,
    error = VoteTokens.Dislike,
    onError = Color.White,
    errorContainer = VoteTokens.DislikeSoft,
    onErrorContainer = VoteTokens.Dislike,
    background = VoteTokens.Bg,
    onBackground = VoteTokens.TextPrimary,
    surface = VoteTokens.Surface,
    onSurface = VoteTokens.TextPrimary,
    surfaceVariant = VoteTokens.SurfaceMuted,
    onSurfaceVariant = VoteTokens.TextSecondary,
    outline = VoteTokens.Border,
    outlineVariant = VoteTokens.BorderStrong,
)

@Composable
fun SabkaVoteTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightVoteScheme,
        content = content,
    )
}

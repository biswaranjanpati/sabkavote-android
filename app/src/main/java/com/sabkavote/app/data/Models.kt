package com.sabkavote.app.data

import androidx.compose.ui.graphics.Color
import kotlin.math.abs

data class VotePage(
    val id: String,
    val title: String,
    val handle: String,
    val description: String,
    val category: String,
    val avatarColor: String,
    val ownerId: String,
    val ownerName: String,
    val isPublic: Boolean,
    val isAutoVoterPage: Boolean,
    val originPageId: String,
    val originPageTitle: String,
    val likes: Int,
    val dislikes: Int,
    val totalVotes: Int,
    val score: Int,
    val spawnedPages: Int,
    val createdAt: String,
    val updatedAt: String,
)

data class PlatformStats(
    val totalPages: Int = 0,
    val autoVoterPages: Int = 0,
    val totalVotes: Int = 0,
    val totalLikes: Int = 0,
    val totalDislikes: Int = 0,
)

data class VoteResponse(
    val page: VotePage,
    val vote: Int,
    val autoPageCreated: Boolean,
    val myVoterPage: VotePage?,
    val stats: PlatformStats?,
)

data class PageDetailResponse(
    val page: VotePage,
    val spawnedPagesList: List<VotePage>,
)

data class MeStateResponse(
    val myVoterPage: VotePage?,
    val votes: Map<String, Int>,
)

enum class PageFilterTab(val label: String) {
    ALL("Sab Pages"),
    CREATOR("Creator"),
    AUTO_VOTER("Auto-Voter"),
    MINE("Mere Pages"),
}

enum class PageSortOption(val key: String, val label: String) {
    TRENDING("trending", "Top Score"),
    MOST_VOTED("mostVoted", "Most Voted"),
    CONTROVERSIAL("controversial", "Takkar"),
    NEWEST("newest", "Naye Pages"),
}

val ALL_CATEGORIES = listOf(
    "All", "People", "Ideas", "Memes", "Food", "City", "Tech", "Creators", "Auto-Voter"
)

val CREATE_CATEGORIES = listOf(
    "People", "Ideas", "Memes", "Food", "City", "Tech", "Creators"
)

val AVATAR_COLORS = listOf(
    "saffron" to (Color(0xFFF97316) to Color(0xFFEA580C)),
    "emerald" to (Color(0xFF10B981) to Color(0xFF047857)),
    "cobalt" to (Color(0xFF3B82F6) to Color(0xFF1D4ED8)),
    "rose" to (Color(0xFFF43F5E) to Color(0xFFBE123C)),
    "amber" to (Color(0xFFF59E0B) to Color(0xFFB45309)),
    "teal" to (Color(0xFF14B8A6) to Color(0xFF0F766E)),
    "indigo" to (Color(0xFF6366F1) to Color(0xFF4338CA)),
    "coral" to (Color(0xFFFB7185) to Color(0xFFE11D48)),
)

fun avatarGradientFor(key: String): Pair<Color, Color> =
    AVATAR_COLORS.firstOrNull { it.first == key }?.second ?: AVATAR_COLORS.first().second

fun formatCount(value: Int): String {
    val n = abs(value)
    val sign = if (value < 0) "-" else ""
    return when {
        n >= 10_000_000 -> "${sign}${String.format(if (n >= 100_000_000) "%.0f" else "%.1f", n / 10_000_000.0)}Cr"
        n >= 100_000 -> "${sign}${String.format(if (n >= 1_000_000) "%.0f" else "%.1f", n / 100_000.0)}L"
        n >= 1_000 -> "${sign}${String.format(if (n >= 10_000) "%.0f" else "%.1f", n / 1_000.0)}K"
        else -> "$value"
    }
}

fun getInitials(title: String): String {
    val words = title.replace(Regex("[^a-zA-Z0-9\\s]"), " ")
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
    return when {
        words.isEmpty() -> "SV"
        words.size == 1 -> words[0].take(2).uppercase()
        else -> "${words[0][0]}${words[1][0]}".uppercase()
    }
}

fun slugifyHandle(raw: String): String = raw
    .lowercase()
    .replace(Regex("[^a-z0-9]+"), "-")
    .trim('-')
    .take(44)

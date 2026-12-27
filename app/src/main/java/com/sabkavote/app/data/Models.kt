package com.sabkavote.app.data

import androidx.compose.ui.graphics.Color
import com.sabkavote.app.R
import java.net.URLEncoder
import kotlin.math.abs

data class VotePage(
    val id: String,
    val title: String,
    val handle: String,
    val age: Int = 0,
    val city: String = "",
    val hometown: String = "",
    val jobRole: String = "",
    val company: String = "",
    val photoKey: String = "",
    val photoUrl: String = "",
    val verified: Boolean = false,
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
) {
    val displayHeadline: String
        get() = if (age > 0) "$title, $age" else title

    val jobDisplay: String
        get() = listOf(jobRole, company).filter { it.isNotBlank() }.joinToString(" · ")
            .ifBlank { category }

    val homeDisplay: String
        get() = city.ifBlank { hometown }.ifBlank { "India" }

    val searchQueryCore: String
        get() = listOf(title, company.ifBlank { jobRole }, city.substringBefore(","))
            .filter { it.isNotBlank() }
            .joinToString(" ")

    val googleSearchUrl: String
        get() = "https://www.google.com/search?q=${encode(searchQueryCore)}"

    val facebookSearchUrl: String
        get() = "https://www.facebook.com/search/top?q=${encode("$title ${city.substringBefore(",")}".trim())}"

    val linkedinSearchUrl: String
        get() = "https://www.linkedin.com/search/results/all/?keywords=${encode("$title ${jobRole}".trim())}"

    val instagramSearchUrl: String
        get() = "https://www.google.com/search?q=${encode("site:instagram.com $title ${city.substringBefore(",")}".trim())}"
}

private fun encode(s: String): String = URLEncoder.encode(s, "UTF-8")

fun portraitDrawableFor(photoKey: String): Int? = when (photoKey) {
    "profile_aarav" -> R.drawable.profile_aarav
    "profile_meera" -> R.drawable.profile_meera
    "profile_rohan" -> R.drawable.profile_rohan
    "profile_ananya" -> R.drawable.profile_ananya
    "profile_kabir" -> R.drawable.profile_kabir
    "profile_priya" -> R.drawable.profile_priya
    else -> null
}

val PORTRAIT_PRESETS = listOf(
    "profile_aarav" to "Look 1",
    "profile_meera" to "Look 2",
    "profile_rohan" to "Look 3",
    "profile_ananya" to "Look 4",
    "profile_kabir" to "Look 5",
    "profile_priya" to "Look 6",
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

enum class AppViewMode(val label: String) {
    FEED("Feed"),
    GRID("Directory"),
}

enum class PageFilterTab(val label: String) {
    ALL("Sab"),
    CREATOR("Creators"),
    AUTO_VOTER("Auto-Voters"),
    MINE("Mere"),
}

enum class PageSortOption(val key: String, val label: String) {
    TRENDING("trending", "Top"),
    MOST_VOTED("mostVoted", "Popular"),
    CONTROVERSIAL("controversial", "Takkar"),
    NEWEST("newest", "New"),
}

val CREATE_CATEGORIES = listOf(
    "People", "Design", "Tech", "Food", "Medical", "Architecture", "Creator"
)

val AVATAR_COLORS = listOf(
    "indigo" to (Color(0xFF6366F1) to Color(0xFF3730A3)),
    "emerald" to (Color(0xFF10B981) to Color(0xFF065F46)),
    "cobalt" to (Color(0xFF3B82F6) to Color(0xFF1E3A8A)),
    "rose" to (Color(0xFFF43F5E) to Color(0xFF881337)),
    "amber" to (Color(0xFFF59E0B) to Color(0xFF92400E)),
    "teal" to (Color(0xFF14B8A6) to Color(0xFF115E59)),
    "saffron" to (Color(0xFFF97316) to Color(0xFF9A3412)),
    "coral" to (Color(0xFFFB7185) to Color(0xFFBE123C)),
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

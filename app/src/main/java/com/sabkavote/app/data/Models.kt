package com.sabkavote.app.data

import androidx.compose.ui.graphics.Color
import com.sabkavote.app.R
import java.net.URLEncoder
import kotlin.math.abs
import kotlin.math.roundToInt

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
    val likePct: Int
        get() {
            val t = likes + dislikes
            return if (t == 0) 50 else ((likes.toFloat() / t.toFloat()) * 100f).roundToInt()
        }

    val jobDisplay: String
        get() = listOf(jobRole, company).filter { it.isNotBlank() }.joinToString(" · ")
            .ifBlank { category }

    val homeDisplay: String
        get() = city.ifBlank { hometown }.ifBlank { "India" }

    val websiteDisplay: String
        get() = "${handle.replace("-", "")}.in"

    val interests: List<String>
        get() = when (category) {
            "Design" -> listOf("UI/UX", "Typography", "Cafes", "Photography")
            "Tech" -> listOf("Systems", "Open Source", "Startups", "Coffee")
            "Food" -> listOf("Roasting", "Street Food", "Travel", "Baking")
            "Medical" -> listOf("Public Health", "Running", "Reading", "Music")
            "Architecture" -> listOf("Urbanism", "Green Cities", "Sketching", "Cycling")
            "Auto-Voter" -> listOf("Community", "Travel", "Stories", "Tech")
            else -> listOf("People", "Ideas", "Community", "India")
        }

    val searchQueryCore: String
        get() = listOf(title, company.ifBlank { jobRole }, city.substringBefore(","))
            .filter { it.isNotBlank() }
            .joinToString(" ")

    val googleSearchUrl: String
        get() = "https://www.google.com/search?q=${encode(searchQueryCore)}"

    val facebookSearchUrl: String
        get() = "https://www.facebook.com/search/top?q=${encode("$title ${city.substringBefore(",")}".trim())}"

    val linkedinSearchUrl: String
        get() = "https://www.linkedin.com/search/results/all/?keywords=${encode("$title $jobRole".trim())}"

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
    "profile_ananya" to "Ananya",
    "profile_aarav" to "Aarav",
    "profile_meera" to "Meera",
    "profile_rohan" to "Rohan",
    "profile_kabir" to "Kabir",
    "profile_priya" to "Priya",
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

enum class BottomTab { HOME, EXPLORE, LEADERBOARD, PROFILE }
enum class HomeFeedTab(val label: String) { FOR_YOU("For You"), TRENDING("Trending"), NEW("New") }
enum class LeaderboardTab(val label: String) { MOST_LIKED("Most Liked"), TRENDING("Trending"), RISING("Rising") }
enum class AnalyticsRange(val label: String) { D7("7D"), D30("30D"), D90("90D"), ALL("All") }

val EXPLORE_CHIPS = listOf("All", "Creators", "Designers", "Builders", "Auto-Voters")

val CREATE_CATEGORIES = listOf(
    "Creator", "Design", "Tech", "Food", "Medical", "Architecture", "People"
)

val AVATAR_COLORS = listOf(
    "blue" to (Color(0xFF1D63ED) to Color(0xFF0F3DA8)),
    "emerald" to (Color(0xFF189E4A) to Color(0xFF0C612B)),
    "rose" to (Color(0xFFE03E3E) to Color(0xFF991B1B)),
    "amber" to (Color(0xFFF59E0B) to Color(0xFFB45309)),
    "teal" to (Color(0xFF14B8A6) to Color(0xFF0F766E)),
    "indigo" to (Color(0xFF6366F1) to Color(0xFF3730A3)),
)

fun avatarGradientFor(key: String): Pair<Color, Color> =
    AVATAR_COLORS.firstOrNull { it.first == key }?.second ?: AVATAR_COLORS.first().second

fun formatCount(value: Int): String {
    val n = abs(value)
    val sign = if (value < 0) "-" else ""
    return when {
        n >= 10_000_000 -> "${sign}${String.format(if (n >= 100_000_000) "%.0f" else "%.1f", n / 10_000_000.0)}Cr"
        n >= 100_000 -> "${sign}${String.format(if (n >= 1_000_000) "%.0f" else "%.1f", n / 100_000.0)}L"
        n >= 1_000 -> "${sign}${String.format(java.util.Locale.US, "%,d", value)}"
        else -> "$value"
    }
}

fun formatCompactCount(value: Int): String {
    val n = abs(value)
    val sign = if (value < 0) "-" else ""
    return when {
        n >= 10_000_000 -> "${sign}${String.format("%.1f", n / 10_000_000.0)}Cr"
        n >= 100_000 -> "${sign}${String.format("%.1f", n / 100_000.0)}L"
        n >= 1_000 -> "${sign}${String.format("%.1f", n / 1_000.0)}K"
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
    .replace(Regex("[^a-z0-9]+"), "_")
    .trim('_')
    .take(40)

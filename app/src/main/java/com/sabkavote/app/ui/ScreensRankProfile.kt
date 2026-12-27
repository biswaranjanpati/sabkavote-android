package com.sabkavote.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabkavote.app.data.AnalyticsRange
import com.sabkavote.app.data.LeaderboardTab
import com.sabkavote.app.data.VotePage
import com.sabkavote.app.data.formatCount
import com.sabkavote.app.ui.theme.VoteTokens

@Composable
fun LeaderboardScreen(
    pages: List<VotePage>,
    activeTab: LeaderboardTab,
    onSelectTab: (LeaderboardTab) -> Unit,
    onOpenProfile: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = VoteTokens.TextPrimary, modifier = Modifier.size(26.dp))
            Text(
                text = "Leaderboard",
                color = VoteTokens.TextPrimary,
                fontSize = 25.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            LeaderboardTab.entries.forEach { tab ->
                val selected = activeTab == tab
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelectTab(tab) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = tab.label,
                        color = if (selected) VoteTokens.Blue else VoteTokens.TextSecondary,
                        fontSize = 14.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(vertical = 10.dp),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .background(if (selected) VoteTokens.Blue else Color.Transparent)
                    )
                }
            }
        }
        HorizontalDivider(color = VoteTokens.Border)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        ) {
            itemsIndexed(pages, key = { _, p -> p.id }) { idx, page ->
                val rank = idx + 1
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenProfile(page.id) }
                        .padding(vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Gold / Silver / Bronze rank medal badges
                    Box(
                        modifier = Modifier
                            .size(width = 24.dp, height = 28.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                when (rank) {
                                    1 -> VoteTokens.Gold
                                    2 -> VoteTokens.Silver
                                    3 -> VoteTokens.Bronze
                                    else -> Color.Transparent
                                }
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "$rank",
                            color = if (rank <= 3) Color.White else VoteTokens.TextSecondary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                        )
                    }

                    ProfileAvatar(page = page, size = 46.dp)

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = page.title,
                                color = VoteTokens.TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (page.verified) {
                                Icon(Icons.Rounded.Verified, contentDescription = null, tint = VoteTokens.VerifiedBlue, modifier = Modifier.size(15.dp))
                            }
                        }
                        Text(
                            text = page.jobRole.ifBlank { page.category },
                            color = VoteTokens.TextSecondary,
                            fontSize = 12.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${page.likePct}%",
                            color = if (page.likePct >= 50) VoteTokens.Like else VoteTokens.Dislike,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "${formatCount(page.totalVotes)} votes",
                            color = VoteTokens.TextSecondary,
                            fontSize = 11.5.sp,
                        )
                    }
                }
                HorizontalDivider(color = VoteTokens.Border.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
fun ProfileDetailScreen(
    page: VotePage,
    spawnedPages: List<VotePage>,
    myVote: Int,
    isSaved: Boolean,
    isOwnProfileView: Boolean,
    isOwner: Boolean,
    showBack: Boolean,
    onBack: () -> Unit,
    onVote: (Int) -> Unit,
    onToggleSave: () -> Unit,
    onShare: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenMyVotes: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var activeSubTab by remember { mutableStateOf("About") }
    var menuOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState()),
    ) {
        // Top Action Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showBack) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = VoteTokens.TextPrimary)
                }
            } else {
                Spacer(Modifier.width(48.dp))
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onToggleSave) {
                    Icon(
                        imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Save",
                        tint = if (isSaved) VoteTokens.Blue else VoteTokens.TextPrimary,
                    )
                }
                IconButton(onClick = onShare) {
                    Icon(Icons.Outlined.Share, contentDescription = "Share", tint = VoteTokens.TextPrimary)
                }
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Rounded.MoreHoriz, contentDescription = "More", tint = VoteTokens.TextPrimary)
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        if (isOwner || isOwnProfileView) {
                            DropdownMenuItem(
                                text = { Text("Edit Profile") },
                                onClick = { menuOpen = false; onEdit() },
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("My Votes") },
                            onClick = { menuOpen = false; onOpenMyVotes() },
                        )
                        DropdownMenuItem(
                            text = { Text("Analytics") },
                            onClick = { menuOpen = false; onOpenAnalytics() },
                        )
                        if (isOwner) {
                            DropdownMenuItem(
                                text = { Text("Delete", color = VoteTokens.Dislike) },
                                onClick = { menuOpen = false; onDelete() },
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Large Circular Avatar + Name + @handle + Role
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                ProfileAvatar(page = page, size = 84.dp)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = page.title,
                            color = VoteTokens.TextPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        if (page.verified) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = VoteTokens.VerifiedBlue, modifier = Modifier.size(19.dp))
                        }
                    }
                    Text("@${page.handle}", color = VoteTokens.TextSecondary, fontSize = 13.5.sp)
                    Text(page.jobDisplay, color = VoteTokens.TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }

            // Location + Website link row
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = VoteTokens.TextSecondary, modifier = Modifier.size(16.dp))
                    Text(page.homeDisplay, color = VoteTokens.TextSecondary, fontSize = 13.sp)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.clickable { onOpenUrl(page.googleSearchUrl) },
                ) {
                    Icon(Icons.Rounded.Link, contentDescription = null, tint = VoteTokens.Blue, modifier = Modifier.size(16.dp))
                    Text(page.websiteDisplay, color = VoteTokens.Blue, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }

            // Bio
            Text(
                text = page.description,
                color = VoteTokens.TextPrimary,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )

            // 4-Column Stats Row (matching mockup!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                LikeRatingPill(percent = page.likePct, subtitle = "Like Rating")
                StatCol(formatCount(page.totalVotes), "Total Votes", VoteTokens.TextPrimary)
                StatCol(formatCount(page.likes), "Likes", VoteTokens.Like)
                StatCol(formatCount(page.dislikes), "Dislikes", VoteTokens.Dislike)
            }

            // Quick shortcuts on own Profile tab (My Votes + My Profile Analytics)
            if (isOwnProfileView) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        onClick = onOpenMyVotes,
                        modifier = Modifier.weight(1f).height(42.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = VoteTokens.SurfaceMuted,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(Icons.Outlined.CheckBox, contentDescription = null, tint = VoteTokens.TextPrimary, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("My Votes", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = VoteTokens.TextPrimary)
                        }
                    }
                    Surface(
                        onClick = onOpenAnalytics,
                        modifier = Modifier.weight(1f).height(42.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = VoteTokens.BlueSoft,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(Icons.Rounded.BarChart, contentDescription = null, tint = VoteTokens.Blue, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Analytics", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = VoteTokens.Blue)
                        }
                    }
                }
            }

            // Solid vibrant Like & Dislike action buttons (matches mockup!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = { onVote(1) },
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (myVote == 1) Color(0xFF137A39) else VoteTokens.LikeSolid,
                        contentColor = Color.White,
                    ),
                ) {
                    Icon(Icons.Rounded.ThumbUp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Like", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Button(
                    onClick = { onVote(-1) },
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (myVote == -1) Color(0xFFC22D2D) else VoteTokens.DislikeSolid,
                        contentColor = Color.White,
                    ),
                ) {
                    Icon(Icons.Rounded.ThumbDown, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Dislike", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // About | Voters | Verify tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
        ) {
            listOf("About", "Voters", "Verify").forEach { tab ->
                val selected = activeSubTab == tab
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { activeSubTab = tab },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = tab,
                        color = if (selected) VoteTokens.Blue else VoteTokens.TextSecondary,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(vertical = 10.dp),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .background(if (selected) VoteTokens.Blue else Color.Transparent)
                    )
                }
            }
        }
        HorizontalDivider(color = VoteTokens.Border)

        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (activeSubTab) {
                "About" -> {
                    Text("Interests", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = VoteTokens.TextPrimary)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        page.interests.forEach { tag ->
                            Surface(color = VoteTokens.SurfaceMuted, shape = CircleShape) {
                                Text(
                                    text = tag,
                                    color = VoteTokens.TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }
                    if (page.isAutoVoterPage && page.originPageTitle.isNotBlank()) {
                        Surface(
                            color = VoteTokens.BlueSoft,
                            shape = RoundedCornerShape(12.dp),
                            onClick = { if (page.originPageId.isNotBlank()) onOpenProfile(page.originPageId) },
                        ) {
                            Text(
                                text = "Auto-created when voting on ${page.originPageTitle}",
                                color = VoteTokens.Blue,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                }
                "Voters" -> {
                    Text("Auto-Created Voter Pages (${spawnedPages.size})", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = VoteTokens.TextPrimary)
                    if (spawnedPages.isEmpty()) {
                        Text("Be the first to vote and automatically spin up your profile here!", color = VoteTokens.TextSecondary, fontSize = 13.5.sp)
                    } else {
                        spawnedPages.forEach { sp ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenProfile(sp.id) }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                ProfileAvatar(page = sp, size = 44.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(sp.title, fontWeight = FontWeight.Bold, color = VoteTokens.TextPrimary)
                                    Text(sp.homeDisplay, fontSize = 12.sp, color = VoteTokens.TextSecondary)
                                }
                                LikeRatingPill(percent = sp.likePct)
                            }
                        }
                    }
                }
                "Verify" -> {
                    Text("Verify Identity Online", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = VoteTokens.TextPrimary)
                    listOf(
                        "Google Search" to page.googleSearchUrl,
                        "Facebook Search" to page.facebookSearchUrl,
                        "LinkedIn Search" to page.linkedinSearchUrl,
                        "Instagram Search" to page.instagramSearchUrl,
                    ).forEach { (label, url) ->
                        Surface(
                            onClick = { onOpenUrl(url) },
                            shape = RoundedCornerShape(12.dp),
                            color = VoteTokens.SurfaceMuted,
                            border = BorderStroke(1.dp, VoteTokens.Border),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(label, fontWeight = FontWeight.SemiBold, color = VoteTokens.TextPrimary)
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = VoteTokens.Blue, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun StatCol(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = color, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
        Text(label, color = VoteTokens.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun MyVotesScreen(
    pages: List<VotePage>,
    myVotes: Map<String, Int>,
    voteTimes: Map<String, String>,
    savedIds: Set<String>,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit,
) {
    var mode by remember { mutableStateOf("Voted") }
    val shown = if (mode == "Voted") {
        pages.filter { (myVotes[it.id] ?: 0) != 0 }
    } else {
        pages.filter { savedIds.contains(it.id) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconButton(onClick = onBack, modifier = Modifier.offset(x = (-10).dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = VoteTokens.TextPrimary)
            }
            Icon(Icons.Outlined.CheckBox, contentDescription = null, tint = VoteTokens.TextPrimary)
            Text("My Votes", fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, color = VoteTokens.TextPrimary)
        }

        // Voted | Saved rounded pill switch
        Surface(
            color = VoteTokens.SurfaceMuted,
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                listOf("Voted", "Saved").forEach { tab ->
                    val selected = mode == tab
                    Surface(
                        onClick = { mode = tab },
                        color = if (selected) Color.White else Color.Transparent,
                        shape = CircleShape,
                        shadowElevation = if (selected) 2.dp else 0.dp,
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = tab,
                                color = if (selected) VoteTokens.TextPrimary else VoteTokens.TextSecondary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(shown, key = { it.id }) { page ->
                val v = myVotes[page.id] ?: 0
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenProfile(page.id) }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ProfileAvatar(page = page, size = 48.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(page.title, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, color = VoteTokens.TextPrimary)
                        if (mode == "Voted") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = if (v == 1) Icons.Rounded.ThumbUp else Icons.Rounded.ThumbDown,
                                    contentDescription = null,
                                    tint = if (v == 1) VoteTokens.Like else VoteTokens.Dislike,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "${if (v == 1) "Liked" else "Disliked"} · ${voteTimes[page.id] ?: "Recently"}",
                                    color = VoteTokens.TextSecondary,
                                    fontSize = 12.5.sp,
                                )
                            }
                        } else {
                            Text("${page.likePct}% Like · ${page.homeDisplay}", color = VoteTokens.TextSecondary, fontSize = 12.5.sp)
                        }
                    }
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = VoteTokens.TextSecondary)
                }
                HorizontalDivider(color = VoteTokens.Border.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
fun AnalyticsScreen(
    profile: VotePage,
    activeRange: AnalyticsRange,
    onSelectRange: (AnalyticsRange) -> Unit,
    onBack: () -> Unit,
) {
    val multiplier = when (activeRange) {
        AnalyticsRange.D7 -> 0.25f
        AnalyticsRange.D30 -> 1f
        AnalyticsRange.D90 -> 2.1f
        AnalyticsRange.ALL -> 3.0f
    }
    val likes = (profile.likes * multiplier).toInt().coerceAtLeast(1)
    val dislikes = (profile.dislikes * multiplier).toInt().coerceAtLeast(1)
    val total = likes + dislikes
    val pct = ((likes.toFloat() / total.toFloat()) * 100f).toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            IconButton(onClick = onBack, modifier = Modifier.offset(x = (-10).dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = VoteTokens.TextPrimary)
            }
            Icon(Icons.Rounded.BarChart, contentDescription = null, tint = VoteTokens.TextPrimary)
            Text("My Profile Analytics", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = VoteTokens.TextPrimary)
        }

        // 7D | 30D | 90D | All selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(VoteTokens.SurfaceMuted)
                .padding(4.dp),
        ) {
            AnalyticsRange.entries.forEach { range ->
                val selected = range == activeRange
                Surface(
                    onClick = { onSelectRange(range) },
                    color = if (selected) VoteTokens.Blue else Color.Transparent,
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = range.label,
                            color = if (selected) Color.White else VoteTokens.TextSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                        )
                    }
                }
            }
        }

        // Donut Ring + Summary Stats Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            border = BorderStroke(1.dp, VoteTokens.Border),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Box(modifier = Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(120.dp)) {
                        val stroke = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                        drawArc(
                            color = Color(0xFFE9EDF3),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = stroke,
                        )
                        drawArc(
                            color = VoteTokens.Like,
                            startAngle = -90f,
                            sweepAngle = (pct / 100f) * 360f,
                            useCenter = false,
                            style = stroke,
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$pct%", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = VoteTokens.TextPrimary)
                        Text("Like Rating", fontSize = 11.sp, color = VoteTokens.TextSecondary)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    MetricLine(Icons.Rounded.ThumbUp, VoteTokens.Like, "${formatCount(likes)} Likes")
                    MetricLine(Icons.Rounded.ThumbDown, VoteTokens.Dislike, "${formatCount(dislikes)} Dislikes")
                    MetricLine(Icons.Rounded.Groups, VoteTokens.TextSecondary, "${formatCount(total)} Total Votes")
                }
            }
        }

        // Votes Trend Dual-Line Chart Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            border = BorderStroke(1.dp, VoteTokens.Border),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Votes Trend", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = VoteTokens.TextPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LegendDot(VoteTokens.Like, "Likes")
                        LegendDot(VoteTokens.Dislike, "Dislikes")
                    }
                }

                val likePoints = listOf(80f, 128f, 114f, 152f, 140f, 178f, 195f, 224f, 212f, 258f, 265f, 290f)
                val dislikePoints = listOf(22f, 34f, 28f, 45f, 39f, 62f, 54f, 70f, 64f, 92f, 88f, 98f)

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp),
                ) {
                    val w = size.width
                    val h = size.height
                    val maxVal = 310f

                    // Subtle horizontal gridlines
                    for (i in 0..3) {
                        val y = h * (i / 3f)
                        drawLine(
                            color = Color(0xFFECEFF4),
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }

                    fun drawSeries(values: List<Float>, lineColor: Color) {
                        val linePath = Path()
                        val fillPath = Path()
                        values.forEachIndexed { i, v ->
                            val x = w * (i.toFloat() / (values.size - 1))
                            val y = h - (v / maxVal) * h
                            if (i == 0) {
                                linePath.moveTo(x, y)
                                fillPath.moveTo(x, h)
                                fillPath.lineTo(x, y)
                            } else {
                                linePath.lineTo(x, y)
                                fillPath.lineTo(x, y)
                            }
                        }
                        fillPath.lineTo(w, h)
                        fillPath.close()
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                listOf(lineColor.copy(alpha = 0.22f), Color.Transparent)
                            ),
                        )
                        drawPath(
                            path = linePath,
                            color = lineColor,
                            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }

                    drawSeries(dislikePoints, VoteTokens.Dislike)
                    drawSeries(likePoints, VoteTokens.Like)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    listOf("1 Dec", "8 Dec", "15 Dec", "22 Dec", "30 Dec").forEach { d ->
                        Text(d, fontSize = 11.sp, color = VoteTokens.TextSecondary)
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun MetricLine(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    text: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Text(text, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = VoteTokens.TextPrimary)
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, fontSize = 11.5.sp, color = VoteTokens.TextSecondary, fontWeight = FontWeight.Medium)
    }
}

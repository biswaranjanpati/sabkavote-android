package com.sabkavote.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabkavote.app.data.BottomTab
import com.sabkavote.app.data.VotePage
import com.sabkavote.app.data.avatarGradientFor
import com.sabkavote.app.data.formatCompactCount
import com.sabkavote.app.data.getInitials
import com.sabkavote.app.data.portraitDrawableFor
import com.sabkavote.app.ui.theme.VoteTokens

@Composable
fun BrandMarkLogo(
    size: Dp = 28.dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(VoteTokens.Blue),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = "SabkaVote",
            tint = Color.White,
            modifier = Modifier.size(size * 0.66f),
        )
    }
}

@Composable
fun ProfileAvatar(
    page: VotePage,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier,
) {
    val drawable = portraitDrawableFor(page.photoKey)
    if (drawable != null) {
        Image(
            painter = painterResource(drawable),
            contentDescription = page.title,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .border(1.dp, VoteTokens.Border, CircleShape),
        )
    } else {
        val (c1, c2) = avatarGradientFor(page.avatarColor)
        Box(
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(c1, c2))),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = getInitials(page.title),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.34f).sp,
            )
        }
    }
}

@Composable
fun LikeRatingPill(
    percent: Int,
    subtitle: String = "Like",
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = VoteTokens.LikeSoft,
        shape = RoundedCornerShape(10.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "$percent%",
                color = VoteTokens.Like,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                lineHeight = 15.sp,
            )
            Text(
                text = subtitle,
                color = VoteTokens.Like,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 11.sp,
            )
        }
    }
}

/**
 * Large clean editorial portrait card for the Home feed (matches reference mockup).
 * No drag-to-swipe — crisp tap-to-vote soft green Like / soft red Dislike pill buttons right inside!
 */
@Composable
fun HomeHeroPhotoCard(
    page: VotePage,
    myVote: Int,
    onOpenProfile: () -> Unit,
    onVote: (Int) -> Unit,
) {
    val drawable = portraitDrawableFor(page.photoKey)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(445.dp)
            .clickable { onOpenProfile() },
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFFE9EDF3),
        border = BorderStroke(1.dp, VoteTokens.Border),
        shadowElevation = 2.dp,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (drawable != null) {
                Image(
                    painter = painterResource(drawable),
                    contentDescription = page.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                val (c1, c2) = avatarGradientFor(page.avatarColor)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(listOf(c1, c2))),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = getInitials(page.title),
                        color = Color.White,
                        fontSize = 72.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }

            // Smooth bottom dark gradient for sharp readable text
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color(0x8810141C),
                                Color(0xDD10141C),
                            )
                        )
                    )
            )

            // Top-right crisp white pill badge ("86% Like")
            Surface(
                color = Color.White.copy(alpha = 0.94f),
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "${page.likePct}%",
                        color = VoteTokens.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 19.sp,
                    )
                    Text(
                        text = "Like",
                        color = VoteTokens.TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 12.sp,
                    )
                }
            }

            // Subtle auto-voter tag top-left
            if (page.isAutoVoterPage) {
                Surface(
                    color = VoteTokens.Blue.copy(alpha = 0.9f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp),
                ) {
                    Text(
                        text = "Auto-Voter",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            // Bottom overlay: Name, Role, Location + Like / Dislike pill buttons
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = page.title,
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (page.verified) {
                            Icon(
                                Icons.Rounded.Verified,
                                contentDescription = "Verified",
                                tint = VoteTokens.VerifiedBlue,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                    Text(
                        text = page.jobDisplay,
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            Icons.Rounded.LocationOn,
                            contentDescription = "Location",
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = page.homeDisplay,
                            color = Color.White.copy(alpha = 0.86f),
                            fontSize = 13.sp,
                            maxLines = 1,
                        )
                    }
                }

                // Soft green Like + soft red Dislike pill buttons with live counts
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CardVotePill(
                        modifier = Modifier.weight(1f),
                        label = "Like",
                        count = formatCompactCount(page.likes),
                        selected = myVote == 1,
                        icon = Icons.Rounded.ThumbUp,
                        softBg = VoteTokens.LikeSoft,
                        solidBg = VoteTokens.LikeSolid,
                        accent = VoteTokens.Like,
                        onClick = { onVote(1) },
                    )
                    CardVotePill(
                        modifier = Modifier.weight(1f),
                        label = "Dislike",
                        count = formatCompactCount(page.dislikes),
                        selected = myVote == -1,
                        icon = Icons.Rounded.ThumbDown,
                        softBg = VoteTokens.DislikeSoft,
                        solidBg = VoteTokens.DislikeSolid,
                        accent = VoteTokens.Dislike,
                        onClick = { onVote(-1) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CardVotePill(
    modifier: Modifier = Modifier,
    label: String,
    count: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    softBg: Color,
    solidBg: Color,
    accent: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) solidBg else softBg,
        shadowElevation = 2.dp,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 12.dp),
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (selected) Color.White else accent,
                modifier = Modifier.size(19.dp),
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = label,
                color = if (selected) Color.White else VoteTokens.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = count,
                color = if (selected) Color.White.copy(alpha = 0.9f) else accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun VoteBottomNavBar(
    currentTab: BottomTab,
    onSelectTab: (BottomTab) -> Unit,
    onCreateClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .background(Color.White)
            .navigationBarsPadding(),
    ) {
        HorizontalDivider(color = VoteTokens.Border, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            NavItem(
                label = "Home",
                selected = currentTab == BottomTab.HOME,
                icon = if (currentTab == BottomTab.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
                onClick = { onSelectTab(BottomTab.HOME) },
            )
            NavItem(
                label = "Explore",
                selected = currentTab == BottomTab.EXPLORE,
                icon = if (currentTab == BottomTab.EXPLORE) Icons.Rounded.Search else Icons.Outlined.Search,
                onClick = { onSelectTab(BottomTab.EXPLORE) },
            )
            // Center rounded-square "+" create button matching mockup
            Surface(
                onClick = onCreateClick,
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFB5BDC9),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Rounded.Add,
                        contentDescription = "Create Profile",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            NavItem(
                label = "Leaderboard",
                selected = currentTab == BottomTab.LEADERBOARD,
                icon = if (currentTab == BottomTab.LEADERBOARD) Icons.Rounded.BarChart else Icons.Outlined.BarChart,
                onClick = { onSelectTab(BottomTab.LEADERBOARD) },
            )
            NavItem(
                label = "Profile",
                selected = currentTab == BottomTab.PROFILE,
                icon = if (currentTab == BottomTab.PROFILE) Icons.Rounded.Person else Icons.Outlined.Person,
                onClick = { onSelectTab(BottomTab.PROFILE) },
            )
        }
    }
}

@Composable
private fun NavItem(
    label: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    val tint = if (selected) VoteTokens.Blue else VoteTokens.TextSecondary
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(23.dp))
        Text(
            text = label,
            color = tint,
            fontSize = 10.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        )
    }
}

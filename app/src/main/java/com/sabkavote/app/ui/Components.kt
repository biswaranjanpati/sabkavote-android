package com.sabkavote.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SubdirectoryArrowRight
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.sabkavote.app.data.VotePage
import com.sabkavote.app.data.avatarGradientFor
import com.sabkavote.app.data.formatCount
import com.sabkavote.app.data.getInitials
import com.sabkavote.app.data.portraitDrawableFor
import com.sabkavote.app.ui.theme.AstryxTokens
import kotlin.math.roundToInt

@Composable
fun ProfilePortrait(
    page: VotePage,
    modifier: Modifier = Modifier,
) {
    val drawableRes = portraitDrawableFor(page.photoKey)
    if (drawableRes != null) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = page.title,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    } else {
        val (c1, c2) = avatarGradientFor(page.avatarColor)
        Box(
            modifier = modifier.background(Brush.linearGradient(listOf(c1, c2))),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = getInitials(page.title),
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

@Composable
fun AvatarBadge(page: VotePage, size: Dp = 44.dp) {
    val drawableRes = portraitDrawableFor(page.photoKey)
    val shape = RoundedCornerShape(size * 0.28f)
    if (drawableRes != null) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = page.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(shape)
                .border(1.dp, Color.White.copy(alpha = 0.18f), shape),
        )
    } else {
        val (c1, c2) = avatarGradientFor(page.avatarColor)
        Box(
            modifier = Modifier
                .size(size)
                .clip(shape)
                .background(Brush.linearGradient(listOf(c1, c2))),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = getInitials(page.title),
                color = Color.White,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

/**
 * Meta Astryx Public Ballot Dossier Card.
 * Built for identity verification & public reputation voting (no dating/swipe metaphors).
 */
@Composable
fun PehchaanBallotCard(
    page: VotePage,
    myVote: Int,
    isMine: Boolean,
    isBusy: Boolean,
    onOpenDetail: () -> Unit,
    onOpenOrigin: (String) -> Unit,
    onVote: (Int) -> Unit,
    onOpenUrl: (String) -> Unit,
    onShare: () -> Unit,
) {
    val total = page.likes + page.dislikes
    val likePct = if (total == 0) 50 else ((page.likes.toFloat() / total) * 100f).roundToInt()
    val dislikePct = 100 - likePct
    val likeRatio = if (total == 0) 0.5f else page.likes.toFloat() / total.toFloat()

    val borderColor = when {
        isMine -> AstryxTokens.Accent.copy(alpha = 0.55f)
        page.isAutoVoterPage -> Color(0xFF818CF8).copy(alpha = 0.30f)
        else -> AstryxTokens.HairlineDark
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenDetail() },
        shape = RoundedCornerShape(20.dp),
        color = AstryxTokens.SurfaceDark,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 1. Identity Header: Square editorial portrait + Name + Job + Home + Trust Score
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AvatarBadge(page = page, size = 68.dp)

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = page.title,
                            color = AstryxTokens.TextPrimaryDark,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (page.verified) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Verified Identity",
                                tint = AstryxTokens.VerifyBlue,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                    }

                    Text(
                        text = "@${page.handle} · ${page.category}",
                        color = AstryxTokens.TextSecondaryDark,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(top = 2.dp),
                    ) {
                        Icon(
                            Icons.Rounded.Work,
                            contentDescription = "Job",
                            tint = AstryxTokens.VerifyBlue,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = page.jobDisplay,
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            Icons.Rounded.Home,
                            contentDescription = "Home",
                            tint = Color(0xFFFCD34D),
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = if (page.hometown.isNotBlank() && page.hometown != page.homeDisplay) {
                                "${page.homeDisplay} · Ghar: ${page.hometown.substringBefore(",")}"
                            } else {
                                page.homeDisplay
                            },
                            color = AstryxTokens.TextSecondaryDark,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Public Trust / Approval Index badge
                Surface(
                    color = if (total == 0) AstryxTokens.SurfaceElevatedDark
                    else if (likePct >= 50) AstryxTokens.LikeSoft else AstryxTokens.DislikeSoft,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (total == 0) AstryxTokens.HairlineDark
                        else if (likePct >= 50) AstryxTokens.Like.copy(alpha = 0.4f)
                        else AstryxTokens.Dislike.copy(alpha = 0.4f),
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = if (total == 0) "—" else "$likePct%",
                            color = if (total == 0) AstryxTokens.TextSecondaryDark
                            else if (likePct >= 50) AstryxTokens.Like else AstryxTokens.Dislike,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "Score",
                            color = AstryxTokens.TextSecondaryDark,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            // 2. Viral Auto-Voter Chain Badge (shows the recursive concept instantly!)
            if (page.isAutoVoterPage || isMine || page.spawnedPages > 0) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    if (page.isAutoVoterPage) {
                        Surface(
                            color = AstryxTokens.AccentSoft,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, AstryxTokens.Accent.copy(alpha = 0.35f)),
                            modifier = Modifier.clickable(enabled = page.originPageId.isNotBlank()) {
                                onOpenOrigin(page.originPageId)
                            },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.SubdirectoryArrowRight,
                                    contentDescription = null,
                                    tint = Color(0xFFA5B4FC),
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = if (page.originPageTitle.isNotBlank()) {
                                        "Auto-page · voted on ${page.originPageTitle}"
                                    } else {
                                        "Auto-Voter Page"
                                    },
                                    color = Color(0xFFC7D2FE),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                    if (page.spawnedPages > 0) {
                        Surface(
                            color = AstryxTokens.SurfaceElevatedDark,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, AstryxTokens.Like.copy(alpha = 0.3f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = AstryxTokens.Like,
                                    modifier = Modifier.size(12.dp),
                                )
                                Text(
                                    text = "+${page.spawnedPages} voter page${if (page.spawnedPages > 1) "s" else ""}",
                                    color = AstryxTokens.Like,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                    if (isMine) {
                        Surface(
                            color = AstryxTokens.AccentSoft,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = "Aapka Page",
                                color = Color(0xFFE0E7FF),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            // 3. Bio / Statement
            Text(
                text = page.description,
                color = Color.White.copy(alpha = 0.84f),
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            // 4. Public Footprint / Verification Strip
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Verify:",
                    color = AstryxTokens.TextSecondaryDark,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
                FootprintChip("Google") { onOpenUrl(page.googleSearchUrl) }
                FootprintChip("Facebook") { onOpenUrl(page.facebookSearchUrl) }
                FootprintChip("LinkedIn") { onOpenUrl(page.linkedinSearchUrl) }
                FootprintChip("Instagram") { onOpenUrl(page.instagramSearchUrl) }
            }

            HorizontalDivider(color = AstryxTokens.HairlineDark)

            // 5. Public Ballot Ratio Bar + Crisp Counts
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = if (total == 0) "No votes yet" else "$likePct% Pasand · ${formatCount(page.likes)}",
                        color = AstryxTokens.Like,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (total == 0) "Pehla vote dalo" else "$dislikePct% Na Pasand · ${formatCount(page.dislikes)}",
                        color = AstryxTokens.Dislike,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(AstryxTokens.SurfaceElevatedDark),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(likeRatio.coerceAtLeast(0.02f))
                            .height(6.dp)
                            .background(AstryxTokens.Like)
                    )
                    Box(
                        modifier = Modifier
                            .weight((1f - likeRatio).coerceAtLeast(0.02f))
                            .height(6.dp)
                            .background(AstryxTokens.Dislike)
                    )
                }
            }

            // 6. Tactile Ballot Action Buttons (Like + Dislike with LIVE counts + Share)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BallotButton(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.ThumbUp,
                    label = "Pasand",
                    count = formatCount(page.likes),
                    active = myVote == 1,
                    enabled = !isBusy,
                    accent = AstryxTokens.Like,
                    softBg = AstryxTokens.LikeSoft,
                    onClick = { onVote(1) },
                )

                BallotButton(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.ThumbDown,
                    label = "Na Pasand",
                    count = formatCount(page.dislikes),
                    active = myVote == -1,
                    enabled = !isBusy,
                    accent = AstryxTokens.Dislike,
                    softBg = AstryxTokens.DislikeSoft,
                    onClick = { onVote(-1) },
                )

                Surface(
                    onClick = onShare,
                    modifier = Modifier.size(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = AstryxTokens.SurfaceElevatedDark,
                    border = BorderStroke(1.dp, AstryxTokens.HairlineStrongDark),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Share,
                            contentDescription = "Share profile",
                            tint = AstryxTokens.TextSecondaryDark,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BallotButton(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    count: String,
    active: Boolean,
    enabled: Boolean,
    accent: Color,
    softBg: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (active) accent else softBg,
        border = BorderStroke(
            width = 1.dp,
            color = if (active) accent else accent.copy(alpha = 0.35f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (active) Color.White else accent,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                color = if (active) Color.White else accent,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            Spacer(Modifier.width(5.dp))
            Surface(
                color = if (active) Color.Black.copy(alpha = 0.2f) else accent.copy(alpha = 0.16f),
                shape = CircleShape,
            ) {
                Text(
                    text = count,
                    color = if (active) Color.White else accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                )
            }
        }
    }
}

@Composable
private fun FootprintChip(
    label: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = AstryxTokens.SurfaceElevatedDark,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, AstryxTokens.HairlineDark),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = label,
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Icon(
                Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = null,
                tint = AstryxTokens.VerifyBlue,
                modifier = Modifier.size(11.dp),
            )
        }
    }
}

/**
 * Compact Astryx Directory Grid Card (square portrait + reputation metrics).
 */
@Composable
fun AstryxDirectoryCard(
    page: VotePage,
    onClick: () -> Unit,
) {
    val total = page.likes + page.dislikes
    val likePct = if (total == 0) 50 else ((page.likes.toFloat() / total) * 100f).roundToInt()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = AstryxTokens.SurfaceDark,
        border = BorderStroke(1.dp, AstryxTokens.HairlineDark),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(12.dp)),
            ) {
                ProfilePortrait(page = page, modifier = Modifier.fillMaxSize())
                Surface(
                    color = if (page.isAutoVoterPage) AstryxTokens.Accent else Color.Black.copy(alpha = 0.68f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                ) {
                    Text(
                        text = if (page.isAutoVoterPage) "Auto" else "$likePct%",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = page.title,
                        color = Color.White,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (page.verified) {
                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = AstryxTokens.VerifyBlue, modifier = Modifier.size(13.dp))
                    }
                }
                Text(
                    text = page.jobRole.ifBlank { page.category },
                    color = AstryxTokens.TextSecondaryDark,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = page.homeDisplay.substringBefore(","),
                    color = Color(0xFFFCD34D).copy(alpha = 0.9f),
                    fontSize = 10.5.sp,
                    maxLines = 1,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "👍 ${formatCount(page.likes)}",
                    color = AstryxTokens.Like,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "👎 ${formatCount(page.dislikes)}",
                    color = AstryxTokens.Dislike,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

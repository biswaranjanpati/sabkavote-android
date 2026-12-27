package com.sabkavote.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabkavote.app.data.VotePage
import com.sabkavote.app.data.avatarGradientFor
import com.sabkavote.app.data.formatCount
import com.sabkavote.app.data.getInitials
import com.sabkavote.app.data.portraitDrawableFor
import com.sabkavote.app.ui.theme.AstryxTokens
import kotlinx.coroutines.launch
import kotlin.math.abs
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
                fontSize = 64.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

@Composable
fun AvatarBadge(page: VotePage, size: Dp = 44.dp) {
    val drawableRes = portraitDrawableFor(page.photoKey)
    if (drawableRes != null) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = page.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
        )
    } else {
        val (c1, c2) = avatarGradientFor(page.avatarColor)
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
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

@Composable
fun PehchaanSwipeDeck(
    current: VotePage,
    next: VotePage?,
    myVote: Int,
    onSwipeVote: (VotePage, Int) -> Unit,
    onOpenDetail: (VotePage) -> Unit,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val swipeThresholdPx = with(density) { 110.dp.toPx() }
    val flyDistancePx = with(density) { 520.dp.toPx() }

    val offsetX = remember(current.id) { Animatable(0f) }
    val offsetY = remember(current.id) { Animatable(0f) }

    LaunchedEffect(current.id) {
        offsetX.snapTo(0f)
        offsetY.snapTo(0f)
    }

    val dragProgress = (offsetX.value / swipeThresholdPx).coerceIn(-1f, 1f)
    val likeAlpha = dragProgress.coerceAtLeast(0f)
    val dislikeAlpha = (-dragProgress).coerceAtLeast(0f)
    val nextCardScale = 0.94f + 0.06f * abs(dragProgress)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // Behind card for true Tinder stack depth
        if (next != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = nextCardScale
                        scaleY = nextCardScale
                        translationY = (1f - abs(dragProgress)) * 18f
                        alpha = 0.72f + 0.28f * abs(dragProgress)
                    },
            ) {
                PehchaanCardContent(
                    page = next,
                    myVote = 0,
                    likeStampAlpha = 0f,
                    dislikeStampAlpha = 0f,
                    onOpenDetail = {},
                    onOpenUrl = {},
                )
            }
        }

        // Foreground interactive card
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
                .graphicsLayer {
                    rotationZ = offsetX.value / 28f
                }
                .pointerInput(current.id) {
                    detectDragGestures(
                        onDragEnd = {
                            scope.launch {
                                when {
                                    offsetX.value > swipeThresholdPx -> {
                                        offsetX.animateTo(flyDistancePx, tween(210))
                                        onSwipeVote(current, 1)
                                    }
                                    offsetX.value < -swipeThresholdPx -> {
                                        offsetX.animateTo(-flyDistancePx, tween(210))
                                        onSwipeVote(current, -1)
                                    }
                                    else -> {
                                        launch { offsetX.animateTo(0f, spring(dampingRatio = 0.7f)) }
                                        launch { offsetY.animateTo(0f, spring(dampingRatio = 0.7f)) }
                                    }
                                }
                            }
                        },
                        onDragCancel = {
                            scope.launch {
                                launch { offsetX.animateTo(0f, spring()) }
                                launch { offsetY.animateTo(0f, spring()) }
                            }
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                offsetX.snapTo(offsetX.value + dragAmount.x)
                                offsetY.snapTo(offsetY.value + dragAmount.y * 0.35f)
                            }
                        },
                    )
                },
        ) {
            PehchaanCardContent(
                page = current,
                myVote = myVote,
                likeStampAlpha = likeAlpha,
                dislikeStampAlpha = dislikeAlpha,
                onOpenDetail = { onOpenDetail(current) },
                onOpenUrl = onOpenUrl,
            )
        }
    }
}

@Composable
private fun PehchaanCardContent(
    page: VotePage,
    myVote: Int,
    likeStampAlpha: Float,
    dislikeStampAlpha: Float,
    onOpenDetail: () -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    val total = page.likes + page.dislikes
    val likePct = if (total == 0) 50 else ((page.likes.toFloat() / total) * 100).roundToInt()

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onOpenDetail() },
        shape = RoundedCornerShape(28.dp),
        color = AstryxTokens.SurfaceDark,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        shadowElevation = 8.dp,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Full-bleed human portrait photo
            ProfilePortrait(page = page, modifier = Modifier.fillMaxSize())

            // Top subtle readability scrim
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.6f), Color.Transparent)
                        )
                    )
            )

            // Bottom editorial Astryx scrim
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color(0xCC0A0B0E),
                                Color(0xFA0A0B0E),
                            )
                        )
                    )
            )

            // Top floating Astryx pill strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = Color.Black.copy(alpha = 0.58f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (likePct >= 50) AstryxTokens.Like else AstryxTokens.Dislike)
                        )
                        Text(
                            text = if (total == 0) "Naya Profile" else "$likePct% Pasand",
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                if (page.isAutoVoterPage) {
                    Surface(
                        color = AstryxTokens.Accent.copy(alpha = 0.88f),
                        shape = CircleShape,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = "Auto-Voter",
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                } else if (page.spawnedPages > 0) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.58f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, AstryxTokens.Like.copy(alpha = 0.65f)),
                    ) {
                        Text(
                            text = "+${page.spawnedPages} page spawned",
                            color = AstryxTokens.Like,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            // Drag Stamps (Tinder style!)
            if (likeStampAlpha > 0.05f) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 24.dp, top = 76.dp)
                        .rotate(-14f)
                        .alpha(likeStampAlpha),
                    color = AstryxTokens.Like.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(3.dp, AstryxTokens.Like),
                ) {
                    Text(
                        text = "PASAND",
                        color = AstryxTokens.Like,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
            }

            if (dislikeStampAlpha > 0.05f) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 24.dp, top = 76.dp)
                        .rotate(14f)
                        .alpha(dislikeStampAlpha),
                    color = AstryxTokens.Dislike.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(3.dp, AstryxTokens.Dislike),
                ) {
                    Text(
                        text = "NA PASAND",
                        color = AstryxTokens.Dislike,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
            }

            // Bottom Human Identity (Pehchaan) Overlay
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Name + Age + Verified badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = page.displayHeadline,
                        color = Color.White,
                        fontSize = 27.sp,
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
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                // Handle + origin chain
                Text(
                    text = if (page.isAutoVoterPage && page.originPageTitle.isNotBlank()) {
                        "@${page.handle} · Voted on ${page.originPageTitle}"
                    } else {
                        "@${page.handle} · ${page.category}"
                    },
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                // Ghar (Home / City) & Job Profile
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Icon(
                            Icons.Rounded.Work,
                            contentDescription = "Job",
                            tint = AstryxTokens.VerifyBlue,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = page.jobDisplay,
                            color = Color.White.copy(alpha = 0.94f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Icon(
                            Icons.Rounded.Home,
                            contentDescription = "Home",
                            tint = Color(0xFFFCD34D),
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = if (page.hometown.isNotBlank() && page.hometown != page.homeDisplay) {
                                "${page.homeDisplay} · Home: ${page.hometown.substringBefore(",")}"
                            } else {
                                page.homeDisplay
                            },
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // 1-Tap Public Identity Verification Links (Google, Facebook, LinkedIn, Insta)
                Row(
                    modifier = Modifier.padding(top = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    VerifyChip("Google") { onOpenUrl(page.googleSearchUrl) }
                    VerifyChip("Facebook") { onOpenUrl(page.facebookSearchUrl) }
                    VerifyChip("LinkedIn") { onOpenUrl(page.linkedinSearchUrl) }
                    VerifyChip("Insta") { onOpenUrl(page.instagramSearchUrl) }
                }

                // Sleek sentiment ratio strip
                val likeRatio = if (total == 0) 0.5f else page.likes.toFloat() / total.toFloat()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f)),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(likeRatio.coerceAtLeast(0.02f))
                            .height(5.dp)
                            .background(AstryxTokens.Like)
                    )
                    Box(
                        modifier = Modifier
                            .weight((1f - likeRatio).coerceAtLeast(0.02f))
                            .height(5.dp)
                            .background(AstryxTokens.Dislike)
                    )
                }

                if (myVote != 0) {
                    Text(
                        text = if (myVote == 1) "✓ Aapne Pasand kiya" else "✕ Aapne Na Pasand kiya",
                        color = if (myVote == 1) AstryxTokens.Like else AstryxTokens.Dislike,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun VerifyChip(
    label: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = Color.White.copy(alpha = 0.12f),
        shape = CircleShape,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Icon(
                Icons.Rounded.Public,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(11.dp),
            )
            Text(
                text = label,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

// Big tactile bottom dock with LIVE Like & Dislike COUNTS right below the Tinder card!
@Composable
fun BottomVoteDock(
    page: VotePage,
    myVote: Int,
    onRewind: () -> Unit,
    onDislike: () -> Unit,
    onInfo: () -> Unit,
    onLike: () -> Unit,
    onShare: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Top,
    ) {
        SmallDockButton(
            icon = Icons.Rounded.Replay,
            label = "Back",
            tint = Color(0xFFFBBF24),
            onClick = onRewind,
        )

        BigVoteButton(
            icon = Icons.Rounded.ThumbDown,
            label = "Dislike",
            countText = formatCount(page.dislikes),
            active = myVote == -1,
            accent = AstryxTokens.Dislike,
            onClick = onDislike,
        )

        SmallDockButton(
            icon = Icons.Rounded.Info,
            label = "Pehchaan",
            tint = AstryxTokens.VerifyBlue,
            onClick = onInfo,
        )

        BigVoteButton(
            icon = Icons.Rounded.ThumbUp,
            label = "Like",
            countText = formatCount(page.likes),
            active = myVote == 1,
            accent = AstryxTokens.Like,
            onClick = onLike,
        )

        SmallDockButton(
            icon = Icons.Rounded.Share,
            label = "Share",
            tint = AstryxTokens.Accent,
            onClick = onShare,
        )
    }
}

@Composable
private fun BigVoteButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    countText: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Surface(
            onClick = onClick,
            modifier = Modifier.size(64.dp),
            shape = CircleShape,
            color = if (active) accent else AstryxTokens.SurfaceElevatedDark,
            border = BorderStroke(
                width = if (active) 0.dp else 1.8.dp,
                color = if (active) accent else accent.copy(alpha = 0.65f),
            ),
            shadowElevation = 6.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = "$label ($countText)",
                    tint = if (active) Color.White else accent,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
        Surface(
            color = accent.copy(alpha = 0.16f),
            shape = CircleShape,
        ) {
            Text(
                text = countText,
                color = accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
private fun SmallDockButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.padding(top = 10.dp),
    ) {
        Surface(
            onClick = onClick,
            modifier = Modifier.size(44.dp),
            shape = CircleShape,
            color = AstryxTokens.SurfaceElevatedDark,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
            }
        }
        Text(
            text = label,
            color = AstryxTokens.TextSecondaryDark,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

// Sleek 2-column Astryx Explore Grid Card
@Composable
fun AstryxGridCard(
    page: VotePage,
    onClick: () -> Unit,
) {
    val total = page.likes + page.dislikes
    val likePct = if (total == 0) 50 else ((page.likes.toFloat() / total) * 100).roundToInt()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(248.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        color = AstryxTokens.SurfaceDark,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.11f)),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ProfilePortrait(page = page, modifier = Modifier.fillMaxSize())
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color(0xEC0A0B0E))
                        )
                    )
            )
            // Top badge
            Surface(
                color = if (page.isAutoVoterPage) AstryxTokens.Accent.copy(alpha = 0.9f) else Color.Black.copy(alpha = 0.6f),
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
            ) {
                Text(
                    text = if (page.isAutoVoterPage) "Auto" else "$likePct%",
                    color = Color.White,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = page.displayHeadline,
                        color = Color.White,
                        fontSize = 14.sp,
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
                    text = page.homeDisplay.substringBefore(","),
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 2.dp),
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
}

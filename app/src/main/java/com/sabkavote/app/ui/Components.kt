package com.sabkavote.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sabkavote.app.data.VotePage
import com.sabkavote.app.data.avatarGradientFor
import com.sabkavote.app.data.formatCount
import com.sabkavote.app.data.getInitials
import kotlin.math.roundToInt

@Composable
fun AvatarBadge(
    page: VotePage,
    size: Dp = 48.dp,
) {
    val (c1, c2) = avatarGradientFor(page.avatarColor)
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(Brush.linearGradient(listOf(c1, c2))),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = getInitials(page.title),
            color = Color.White,
            style = if (size >= 56.dp) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

@Composable
fun ScoreBadge(score: Int) {
    val scheme = MaterialTheme.colorScheme
    val (bg, fg) = when {
        score > 0 -> scheme.tertiaryContainer to scheme.tertiary
        score < 0 -> scheme.errorContainer to scheme.error
        else -> scheme.surfaceVariant to scheme.onSurfaceVariant
    }
    Surface(
        color = bg,
        shape = CircleShape,
    ) {
        Text(
            text = if (score > 0) "+${formatCount(score)}" else formatCount(score),
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun SentimentBar(likes: Int, dislikes: Int) {
    val total = likes + dislikes
    val likeFraction = if (total == 0) 0.5f else likes.toFloat() / total.toFloat()
    val likePct = if (total == 0) 50 else (likeFraction * 100f).roundToInt()
    val dislikePct = 100 - likePct
    val scheme = MaterialTheme.colorScheme

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (total == 0) "No votes yet" else "$likePct% Pasand",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = scheme.tertiary,
            )
            Text(
                text = if (total == 0) "Pehla vote do!" else "$dislikePct% Na Pasand",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = scheme.error,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(scheme.surfaceVariant),
        ) {
            if (likeFraction > 0f) {
                Box(
                    modifier = Modifier
                        .weight(likeFraction.coerceAtLeast(0.01f))
                        .height(8.dp)
                        .background(scheme.tertiary)
                )
            }
            val dFraction = 1f - likeFraction
            if (dFraction > 0f) {
                Box(
                    modifier = Modifier
                        .weight(dFraction.coerceAtLeast(0.01f))
                        .height(8.dp)
                        .background(scheme.error)
                )
            }
        }
    }
}

@Composable
fun VotePageCard(
    page: VotePage,
    myVote: Int,
    isMine: Boolean,
    isBusy: Boolean,
    onOpenDetail: () -> Unit,
    onOpenOrigin: (String) -> Unit,
    onVote: (Int) -> Unit,
    onShare: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val borderColor = when {
        isMine -> scheme.primary.copy(alpha = 0.65f)
        page.isAutoVoterPage -> scheme.secondary.copy(alpha = 0.45f)
        else -> scheme.outline
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenDetail() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.surface),
        border = BorderStroke(1.2.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AvatarBadge(page = page)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = page.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "@${page.handle} · ${page.category}",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
                ScoreBadge(score = page.score)
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (page.isAutoVoterPage) {
                    Surface(
                        color = scheme.secondaryContainer,
                        shape = CircleShape,
                        modifier = Modifier.clickable(enabled = page.originPageId.isNotEmpty()) {
                            onOpenOrigin(page.originPageId)
                        },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = scheme.secondary,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = "Auto-Voter",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = scheme.secondary,
                            )
                        }
                    }
                }
                if (isMine) {
                    Surface(
                        color = scheme.primaryContainer,
                        shape = CircleShape,
                    ) {
                        Text(
                            text = "Aapka Page",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = scheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
                if (page.spawnedPages > 0) {
                    Surface(
                        color = scheme.tertiaryContainer,
                        shape = CircleShape,
                    ) {
                        Text(
                            text = "+${formatCount(page.spawnedPages)} auto-page${if (page.spawnedPages > 1) "s" else ""}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = scheme.tertiary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            Text(
                text = page.description,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            SentimentBar(likes = page.likes, dislikes = page.dislikes)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                VoteActionButton(
                    modifier = Modifier.weight(1f),
                    label = "Pasand ${formatCount(page.likes)}",
                    selected = myVote == 1,
                    enabled = !isBusy,
                    activeColor = scheme.tertiary,
                    activeContent = scheme.onTertiary,
                    icon = Icons.Rounded.ThumbUp,
                    onClick = { onVote(1) },
                )
                VoteActionButton(
                    modifier = Modifier.weight(1f),
                    label = "Na Pasand ${formatCount(page.dislikes)}",
                    selected = myVote == -1,
                    enabled = !isBusy,
                    activeColor = scheme.error,
                    activeContent = scheme.onError,
                    icon = Icons.Rounded.ThumbDown,
                    onClick = { onVote(-1) },
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${formatCount(page.totalVotes)} votes",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = onShare,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Share", style = MaterialTheme.typography.labelMedium)
                    }
                    TextButton(
                        onClick = onOpenDetail,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    ) {
                        Text("Open", style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.width(2.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun VoteActionButton(
    modifier: Modifier = Modifier,
    label: String,
    selected: Boolean,
    enabled: Boolean,
    activeColor: Color,
    activeContent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    OutlinedButton(
        modifier = modifier.height(42.dp),
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = 1.2.dp,
            color = if (selected) activeColor else scheme.outlineVariant,
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) activeColor else scheme.surfaceVariant,
            contentColor = if (selected) activeContent else scheme.onSurface,
        ),
        contentPadding = PaddingValues(horizontal = 8.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}

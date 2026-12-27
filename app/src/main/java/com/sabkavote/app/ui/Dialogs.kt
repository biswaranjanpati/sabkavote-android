package com.sabkavote.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sabkavote.app.data.AVATAR_COLORS
import com.sabkavote.app.data.CREATE_CATEGORIES
import com.sabkavote.app.data.VotePage
import com.sabkavote.app.data.formatCount
import com.sabkavote.app.data.slugifyHandle

@Composable
fun CreateOrEditPageDialog(
    editingPage: VotePage?,
    submitting: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSubmit: (title: String, handle: String, desc: String, category: String, color: String) -> Unit,
) {
    var title by remember(editingPage) { mutableStateOf(editingPage?.title.orEmpty()) }
    var handle by remember(editingPage) { mutableStateOf(editingPage?.handle.orEmpty()) }
    var handleTouched by remember(editingPage) { mutableStateOf(editingPage != null) }
    var description by remember(editingPage) { mutableStateOf(editingPage?.description.orEmpty()) }
    var category by remember(editingPage) {
        mutableStateOf(
            if (editingPage?.category == "Auto-Voter") "Ideas" else editingPage?.category ?: "Ideas"
        )
    }
    var colorKey by remember(editingPage) { mutableStateOf(editingPage?.avatarColor ?: "saffron") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (editingPage != null) "Apna Page Edit Karo" else "Naya Voting Page Banao",
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (!errorMessage.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it.take(80)
                        if (editingPage == null && !handleTouched) {
                            handle = slugifyHandle(it)
                        }
                    },
                    label = { Text("Page Title") },
                    placeholder = { Text("e.g. Sunday Biryani Supremacy") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (editingPage == null) {
                    OutlinedTextField(
                        value = handle,
                        onValueChange = {
                            handleTouched = true
                            handle = it.lowercase().replace(" ", "-").take(48)
                        },
                        label = { Text("Unique Handle (@)") },
                        prefix = { Text("@") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                if (editingPage == null || !editingPage.isAutoVoterPage) {
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CREATE_CATEGORIES.forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat) },
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(280) },
                    label = { Text("Short Description") },
                    placeholder = { Text("Kis baat pe Pasand ya Na Pasand vote dena hai?") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(
                    text = "Avatar Rang Chuno",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AVATAR_COLORS.forEach { (key, pair) ->
                        val selected = colorKey == key
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Brush.linearGradient(listOf(pair.first, pair.second)))
                                .border(
                                    width = if (selected) 2.5.dp else 0.dp,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp),
                                )
                                .clickable { colorKey = key },
                        )
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !submitting) {
                Text("Cancel")
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(title, handle, description, category, colorKey) },
                enabled = !submitting,
            ) {
                Text(
                    when {
                        submitting -> "Saving..."
                        editingPage != null -> "Save Changes"
                        else -> "Page Launch Karo"
                    }
                )
            }
        },
    )
}

@Composable
fun PageDetailDialog(
    page: VotePage,
    spawnedPages: List<VotePage>,
    myVote: Int,
    isOwner: Boolean,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onVote: (Int) -> Unit,
    onOpenPage: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onShare: () -> Unit,
) {
    var confirmDelete by remember(page.id) { mutableStateOf(false) }
    val scheme = MaterialTheme.colorScheme

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AvatarBadge(page = page, size = 44.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = page.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "@${page.handle} · ${page.category}",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (page.isAutoVoterPage && page.originPageTitle.isNotBlank()) {
                    Surface(
                        color = scheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = page.originPageId.isNotBlank()) {
                                onOpenPage(page.originPageId)
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = scheme.secondary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Auto-created jab \"${page.originPageTitle}\" pe vote diya!",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.secondary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }

                Text(
                    text = page.description,
                    style = MaterialTheme.typography.bodyMedium,
                )

                SentimentBar(likes = page.likes, dislikes = page.dislikes)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = { onVote(1) },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (myVote == 1) scheme.tertiary else scheme.surfaceVariant,
                            contentColor = if (myVote == 1) scheme.onTertiary else scheme.onSurface,
                        ),
                    ) {
                        Icon(Icons.Rounded.ThumbUp, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(formatCount(page.likes))
                    }
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = { onVote(-1) },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (myVote == -1) scheme.error else scheme.surfaceVariant,
                            contentColor = if (myVote == -1) scheme.onError else scheme.onSurface,
                        ),
                    ) {
                        Icon(Icons.Rounded.ThumbDown, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(formatCount(page.dislikes))
                    }
                }

                HorizontalDivider()

                Text(
                    text = "Yahan vote karke bane Voter Pages (${spawnedPages.size})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )

                if (spawnedPages.isEmpty()) {
                    Text(
                        text = "Abhi koi voter page spawn nahi hua — pehla vote dalo!",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        spawnedPages.forEach { sp ->
                            Surface(
                                color = scheme.surfaceVariant,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenPage(sp.id) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    AvatarBadge(page = sp, size = 32.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(sp.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                        Text("@${sp.handle}", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                                    }
                                    ScoreBadge(score = sp.score)
                                }
                            }
                        }
                    }
                }

                if (isOwner) {
                    HorizontalDivider()
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Edit")
                        }
                        if (confirmDelete) {
                            Button(
                                onClick = onDelete,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = scheme.error),
                            ) {
                                Text("Confirm Delete")
                            }
                        } else {
                            OutlinedButton(
                                onClick = { confirmDelete = true },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = scheme.error),
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Delete")
                            }
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onShare) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Share")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
    )
}

@Composable
fun AutoVoterCelebrationDialog(
    page: VotePage,
    onDismiss: () -> Unit,
    onOpenMyPage: () -> Unit,
    onShare: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Badhai ho! Aapka Page Auto-Ban Gaya 🎉", fontWeight = FontWeight.ExtraBold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AvatarBadge(page = page, size = 50.dp)
                    Column {
                        Text(page.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text("@${page.handle} · Auto-Voter Page", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Text(
                    text = "Vote dene par aapka apna public voting page automatically ban gaya! Ab koi bhi aapko Pasand ya Na Pasand vote de sakta hai.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onShare) {
                Text("Share Link")
            }
        },
        confirmButton = {
            Button(onClick = onOpenMyPage) {
                Text("Apna Page Dekho")
            }
        },
    )
}

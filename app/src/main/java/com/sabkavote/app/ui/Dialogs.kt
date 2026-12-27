package com.sabkavote.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Work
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabkavote.app.data.CREATE_CATEGORIES
import com.sabkavote.app.data.PORTRAIT_PRESETS
import com.sabkavote.app.data.VotePage
import com.sabkavote.app.data.formatCount
import com.sabkavote.app.data.portraitDrawableFor
import com.sabkavote.app.data.slugifyHandle
import com.sabkavote.app.ui.theme.AstryxTokens
import kotlin.math.roundToInt

@Composable
fun CreateOrEditPageDialog(
    editingPage: VotePage?,
    submitting: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSubmit: (
        title: String,
        handle: String,
        age: String,
        city: String,
        hometown: String,
        jobRole: String,
        company: String,
        photoKey: String,
        desc: String,
        category: String,
        color: String,
    ) -> Unit,
) {
    var title by remember(editingPage) { mutableStateOf(editingPage?.title.orEmpty()) }
    var handle by remember(editingPage) { mutableStateOf(editingPage?.handle.orEmpty()) }
    var handleTouched by remember(editingPage) { mutableStateOf(editingPage != null) }
    var age by remember(editingPage) { mutableStateOf(if ((editingPage?.age ?: 0) > 0) editingPage!!.age.toString() else "") }
    var city by remember(editingPage) { mutableStateOf(editingPage?.city.orEmpty()) }
    var hometown by remember(editingPage) { mutableStateOf(editingPage?.hometown.orEmpty()) }
    var jobRole by remember(editingPage) { mutableStateOf(editingPage?.jobRole.orEmpty()) }
    var company by remember(editingPage) { mutableStateOf(editingPage?.company.orEmpty()) }
    var photoKey by remember(editingPage) { mutableStateOf(editingPage?.photoKey?.ifBlank { "profile_aarav" } ?: "profile_aarav") }
    var description by remember(editingPage) { mutableStateOf(editingPage?.description.orEmpty()) }
    var category by remember(editingPage) {
        mutableStateOf(
            if (editingPage?.category == "Auto-Voter") "People" else editingPage?.category ?: "People"
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AstryxTokens.SurfaceDark,
        title = {
            Text(
                text = if (editingPage != null) "Pehchaan Edit Karo" else "Apni Pehchaan Banao",
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (!errorMessage.isNullOrBlank()) {
                    Surface(
                        color = AstryxTokens.DislikeSoft,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = errorMessage,
                            color = AstryxTokens.Dislike,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }

                Text("Portrait Photo Chuno", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AstryxTokens.TextSecondaryDark)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PORTRAIT_PRESETS.forEach { (key, _) ->
                        val res = portraitDrawableFor(key) ?: return@forEach
                        val selected = photoKey == key
                        Image(
                            painter = painterResource(res),
                            contentDescription = key,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) AstryxTokens.Accent else Color.White.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(14.dp),
                                )
                                .clickable { photoKey = key },
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it.take(80)
                            if (editingPage == null && !handleTouched) handle = slugifyHandle(it)
                        },
                        label = { Text("Poora Naam") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = age,
                        onValueChange = { age = it.filter(Char::isDigit).take(3) },
                        label = { Text("Age") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.width(82.dp),
                    )
                }

                if (editingPage == null) {
                    OutlinedTextField(
                        value = handle,
                        onValueChange = {
                            handleTouched = true
                            handle = it.lowercase().replace(" ", "-").take(48)
                        },
                        label = { Text("Unique Handle") },
                        prefix = { Text("@") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it.take(80) },
                    label = { Text("Abhi kahan rehte ho (City)") },
                    placeholder = { Text("e.g. Bandra, Mumbai") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = hometown,
                    onValueChange = { hometown = it.take(80) },
                    label = { Text("Ghar / Hometown") },
                    placeholder = { Text("e.g. Bhubaneswar, Odisha") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = jobRole,
                        onValueChange = { jobRole = it.take(80) },
                        label = { Text("Job Role") },
                        placeholder = { Text("Designer") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = company,
                        onValueChange = { company = it.take(80) },
                        label = { Text("Company") },
                        placeholder = { Text("Swiggy") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }

                if (editingPage == null || !editingPage.isAutoVoterPage) {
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
                    label = { Text("Bio") },
                    placeholder = { Text("Apne baare me ek line likho...") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !submitting) {
                Text("Cancel")
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmit(title, handle, age, city, hometown, jobRole, company, photoKey, description, category, "indigo")
                },
                enabled = !submitting,
            ) {
                Text(if (submitting) "Saving..." else if (editingPage != null) "Save" else "Launch")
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
    onOpenUrl: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onShare: () -> Unit,
) {
    var confirmDelete by remember(page.id) { mutableStateOf(false) }
    val total = page.likes + page.dislikes
    val likePct = if (total == 0) 50 else ((page.likes.toFloat() / total) * 100).roundToInt()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AstryxTokens.SurfaceDark,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AvatarBadge(page = page, size = 48.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(page.displayHeadline, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color.White)
                        if (page.verified) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = AstryxTokens.VerifyBlue, modifier = Modifier.size(18.dp))
                        }
                    }
                    Text("@${page.handle} · ${page.category}", fontSize = 12.sp, color = AstryxTokens.TextSecondaryDark)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Identity summary card
                Surface(
                    color = AstryxTokens.SurfaceElevatedDark,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Work, contentDescription = null, tint = AstryxTokens.VerifyBlue, modifier = Modifier.size(16.dp))
                            Text(page.jobDisplay, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Home, contentDescription = null, tint = Color(0xFFFCD34D), modifier = Modifier.size(16.dp))
                            Text(
                                text = listOf(page.city, page.hometown.takeIf { it.isNotBlank() }?.let { "Ghar: $it" })
                                    .filterNotNull()
                                    .joinToString(" · ")
                                    .ifBlank { "India" },
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 13.sp,
                            )
                        }
                    }
                }

                if (page.isAutoVoterPage && page.originPageTitle.isNotBlank()) {
                    Surface(
                        color = AstryxTokens.AccentSoft,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = page.originPageId.isNotBlank()) { onOpenPage(page.originPageId) },
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null, tint = AstryxTokens.Accent, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Auto-created on voting \"${page.originPageTitle}\"",
                                fontSize = 12.5.sp,
                                color = Color(0xFFC7D2FE),
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }

                Text(page.description, color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)

                // Verify on the Web
                Text("Verify Identity Online", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AstryxTokens.TextSecondaryDark)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VerifyLinkButton("Google Search", Modifier.weight(1f)) { onOpenUrl(page.googleSearchUrl) }
                        VerifyLinkButton("Facebook", Modifier.weight(1f)) { onOpenUrl(page.facebookSearchUrl) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VerifyLinkButton("LinkedIn", Modifier.weight(1f)) { onOpenUrl(page.linkedinSearchUrl) }
                        VerifyLinkButton("Instagram", Modifier.weight(1f)) { onOpenUrl(page.instagramSearchUrl) }
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                // Live Vote Counts
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("$likePct% Pasand", color = AstryxTokens.Like, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    Text("${formatCount(total)} total votes", color = AstryxTokens.TextSecondaryDark, fontSize = 12.sp)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = { onVote(1) },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (myVote == 1) AstryxTokens.Like else AstryxTokens.LikeSoft,
                            contentColor = if (myVote == 1) Color.White else AstryxTokens.Like,
                        ),
                    ) {
                        Icon(Icons.Rounded.ThumbUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(formatCount(page.likes), fontWeight = FontWeight.ExtraBold)
                    }
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = { onVote(-1) },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (myVote == -1) AstryxTokens.Dislike else AstryxTokens.DislikeSoft,
                            contentColor = if (myVote == -1) Color.White else AstryxTokens.Dislike,
                        ),
                    ) {
                        Icon(Icons.Rounded.ThumbDown, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(formatCount(page.dislikes), fontWeight = FontWeight.ExtraBold)
                    }
                }

                // Spawned Auto-Voter pages
                Text(
                    text = "Vote karke bane naye Voter Pages (${spawnedPages.size})",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                if (spawnedPages.isEmpty()) {
                    Text(
                        text = "Abhi koi voter page spawn nahi hua — pehla vote do!",
                        fontSize = 12.sp,
                        color = AstryxTokens.TextSecondaryDark,
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        spawnedPages.forEach { sp ->
                            Surface(
                                color = AstryxTokens.SurfaceElevatedDark,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenPage(sp.id) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    AvatarBadge(page = sp, size = 34.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(sp.displayHeadline, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                                        Text(sp.homeDisplay, fontSize = 11.sp, color = AstryxTokens.TextSecondaryDark)
                                    }
                                    Text(
                                        text = "👍 ${formatCount(sp.likes)}",
                                        color = AstryxTokens.Like,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                    )
                                }
                            }
                        }
                    }
                }

                if (isOwner) {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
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
                                colors = ButtonDefaults.buttonColors(containerColor = AstryxTokens.Dislike),
                            ) {
                                Text("Confirm")
                            }
                        } else {
                            OutlinedButton(
                                onClick = { confirmDelete = true },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = AstryxTokens.Dislike),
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
            TextButton(onClick = onDismiss) { Text("Close") }
        },
    )
}

@Composable
private fun VerifyLinkButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(38.dp),
        shape = RoundedCornerShape(10.dp),
        color = AstryxTokens.SurfaceElevatedDark,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(4.dp))
            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = AstryxTokens.VerifyBlue, modifier = Modifier.size(13.dp))
        }
    }
}

@Composable
fun AutoVoterCelebrationDialog(
    page: VotePage,
    onDismiss: () -> Unit,
    onOpenMyPage: () -> Unit,
    onEditMyPage: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AstryxTokens.SurfaceDark,
        title = {
            Text("Aapka Pehchaan Page Ban Gaya! 🎉", fontWeight = FontWeight.ExtraBold, color = Color.White)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AvatarBadge(page = page, size = 54.dp)
                    Column {
                        Text(page.title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 17.sp)
                        Text("@${page.handle} · Auto-Voter", fontSize = 12.5.sp, color = AstryxTokens.Accent)
                    }
                }
                Text(
                    text = "Jaise aapne vote kiya, aapka apna votable card automatically ban gaya! Ab apna photo, ghar aur job add karo taaki log aapko bhi pehchaan ke vote dein.",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.5.sp,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onEditMyPage) { Text("Photo & Job Add Karo") }
        },
        confirmButton = {
            Button(onClick = onOpenMyPage) { Text("Mera Card Dekho") }
        },
    )
}

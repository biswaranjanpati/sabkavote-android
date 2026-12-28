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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabkavote.app.R
import com.sabkavote.app.data.CREATE_CATEGORIES
import com.sabkavote.app.data.EXPLORE_CHIPS
import com.sabkavote.app.data.HomeFeedTab
import com.sabkavote.app.data.PORTRAIT_PRESETS
import com.sabkavote.app.data.VotePage
import com.sabkavote.app.data.portraitDrawableFor
import com.sabkavote.app.data.slugifyHandle
import com.sabkavote.app.ui.theme.VoteTokens

@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit,
    onLogIn: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BrandMarkLogo(size = 34.dp)
                Text(
                    text = "SabkaVote",
                    color = VoteTokens.TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            Text(
                text = "People. Profiles.\nYour Vote.",
                color = VoteTokens.TextPrimary,
                fontSize = 36.sp,
                lineHeight = 40.sp,
                fontWeight = FontWeight.ExtraBold,
            )

            Text(
                text = "Create your profile, get likes and dislikes, and see what people think about you.",
                color = VoteTokens.TextSecondary,
                fontSize = 15.sp,
                lineHeight = 22.sp,
            )
        }

        // Overlapping 3-card fan of portrait photos matching reference screenshot
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.profile_aarav),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .offset(x = (-82).dp, y = 16.dp)
                    .rotate(-8f)
                    .size(width = 138.dp, height = 178.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(2.dp, Color.White, RoundedCornerShape(18.dp)),
            )
            Image(
                painter = painterResource(R.drawable.profile_rohan),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .offset(x = 82.dp, y = 16.dp)
                    .rotate(8f)
                    .size(width = 138.dp, height = 178.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(2.dp, Color.White, RoundedCornerShape(18.dp)),
            )
            Surface(
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 10.dp,
                border = BorderStroke(3.dp, Color.White),
                modifier = Modifier.size(width = 170.dp, height = 216.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.profile_priya),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(VoteTokens.Blue))
                Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFD0D7E2)))
                Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFD0D7E2)))
            }
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onGetStarted,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VoteTokens.Blue),
            ) {
                Text("Get Started", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Surface(
                onClick = onLogIn,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                color = VoteTokens.SurfaceMuted,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Log In",
                        color = VoteTokens.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    pages: List<VotePage>,
    activeTab: HomeFeedTab,
    myVotes: Map<String, Int>,
    onSelectTab: (HomeFeedTab) -> Unit,
    onOpenProfile: (String) -> Unit,
    onVote: (VotePage, Int) -> Unit,
    onOpenNotifications: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
    ) {
        // Clean brand header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BrandMarkLogo(size = 28.dp)
                Text(
                    text = "SabkaVote",
                    color = VoteTokens.TextPrimary,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            IconButton(onClick = onOpenNotifications) {
                Icon(
                    Icons.Outlined.Notifications,
                    contentDescription = "Activity",
                    tint = VoteTokens.TextPrimary,
                )
            }
        }

        // For You | Trending | New underline tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            HomeFeedTab.entries.forEach { tab ->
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
                        fontSize = 14.5.sp,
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
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(pages, key = { it.id }) { page ->
                HomeHeroPhotoCard(
                    page = page,
                    myVote = myVotes[page.id] ?: 0,
                    onOpenProfile = { onOpenProfile(page.id) },
                    onVote = { value -> onVote(page, value) },
                )
            }
        }
    }
}

@Composable
fun ExploreScreen(
    pages: List<VotePage>,
    query: String,
    activeChip: String,
    onQueryChange: (String) -> Unit,
    onChipSelect: (String) -> Unit,
    onOpenProfile: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Explore",
                color = VoteTokens.TextPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            IconButton(onClick = { onChipSelect("All") }) {
                Icon(Icons.Outlined.Tune, contentDescription = "Reset filter", tint = VoteTokens.TextPrimary)
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Search people, interests or location", color = VoteTokens.TextTertiary) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = VoteTokens.TextSecondary) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = VoteTokens.SurfaceInput,
                unfocusedContainerColor = VoteTokens.SurfaceInput,
                focusedBorderColor = VoteTokens.Blue,
                unfocusedBorderColor = VoteTokens.Border,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            EXPLORE_CHIPS.forEach { chip ->
                val selected = activeChip == chip
                Surface(
                    onClick = { onChipSelect(chip) },
                    color = if (selected) VoteTokens.Blue else VoteTokens.SurfaceMuted,
                    shape = CircleShape,
                ) {
                    Text(
                        text = chip,
                        color = if (selected) Color.White else VoteTokens.TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            items(pages, key = { it.id }) { page ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenProfile(page.id) }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ProfileAvatar(page = page, size = 50.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = page.title,
                                color = VoteTokens.TextPrimary,
                                fontSize = 15.5.sp,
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
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    LikeRatingPill(percent = page.likePct, subtitle = "Like")
                }
                HorizontalDivider(color = VoteTokens.Border.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
fun CreateProfileScreen(
    editingPage: VotePage?,
    errorMessage: String?,
    onBack: () -> Unit,
    onSubmit: (
        fullName: String,
        handle: String,
        city: String,
        jobRole: String,
        bio: String,
        photoKey: String,
        category: String,
    ) -> Unit,
) {
    var fullName by remember(editingPage) { mutableStateOf(editingPage?.title.orEmpty()) }
    var username by remember(editingPage) { mutableStateOf(editingPage?.handle.orEmpty()) }
    var handleTouched by remember(editingPage) { mutableStateOf(editingPage != null) }
    var city by remember(editingPage) { mutableStateOf(editingPage?.city.orEmpty()) }
    var jobRole by remember(editingPage) { mutableStateOf(editingPage?.jobRole.orEmpty()) }
    var bio by remember(editingPage) { mutableStateOf(editingPage?.description.orEmpty()) }
    var photoKey by remember(editingPage) { mutableStateOf(editingPage?.photoKey?.ifBlank { "profile_ananya" } ?: "profile_ananya") }
    var category by remember(editingPage) { mutableStateOf(editingPage?.category ?: "Creator") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        IconButton(onClick = onBack, modifier = Modifier.offset(x = (-10).dp)) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = VoteTokens.TextPrimary)
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = if (editingPage != null) "Edit Your Profile" else "Create Your Profile",
                color = VoteTokens.TextPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = "Tell people about yourself and let them vote.",
                color = VoteTokens.TextSecondary,
                fontSize = 14.5.sp,
            )
        }

        // Centered avatar picker with camera badge (matches reference screenshot!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(modifier = Modifier.size(106.dp)) {
                val res = portraitDrawableFor(photoKey)
                if (res != null) {
                    Image(
                        painter = painterResource(res),
                        contentDescription = "Selected photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .border(2.dp, VoteTokens.Border, CircleShape),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFDDE2EB)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Outlined.Person, contentDescription = null, tint = Color(0xFF8C96A6), modifier = Modifier.size(54.dp))
                    }
                }
                Surface(
                    onClick = {
                        val idx = PORTRAIT_PRESETS.indexOfFirst { it.first == photoKey }
                        photoKey = PORTRAIT_PRESETS[(idx + 1) % PORTRAIT_PRESETS.size].first
                    },
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, VoteTokens.Border),
                    modifier = Modifier
                        .size(34.dp)
                        .align(Alignment.BottomEnd),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = "Switch Photo", tint = VoteTokens.TextPrimary, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Quick photo strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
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
                        .size(46.dp)
                        .clip(CircleShape)
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) VoteTokens.Blue else VoteTokens.Border,
                            shape = CircleShape,
                        )
                        .clickable { photoKey = key },
                )
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            Surface(
                color = VoteTokens.DislikeSoft,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(errorMessage, color = VoteTokens.Dislike, fontSize = 13.sp, modifier = Modifier.padding(10.dp))
            }
        }

        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = VoteTokens.Blue,
            unfocusedBorderColor = VoteTokens.Border,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
        )

        OutlinedTextField(
            value = fullName,
            onValueChange = {
                fullName = it.take(80)
                if (editingPage == null && !handleTouched) username = slugifyHandle(it)
            },
            placeholder = { Text("Full Name", color = VoteTokens.TextTertiary) },
            leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null, tint = VoteTokens.TextSecondary) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = username,
            onValueChange = {
                handleTouched = true
                username = it.lowercase().replace(" ", "_").take(40)
            },
            placeholder = { Text("Username (e.g. ananya_das)", color = VoteTokens.TextTertiary) },
            leadingIcon = { Icon(Icons.Outlined.AlternateEmail, contentDescription = null, tint = VoteTokens.TextSecondary) },
            singleLine = true,
            enabled = editingPage == null,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = city,
            onValueChange = { city = it.take(80) },
            placeholder = { Text("City / Home (e.g. Kolkata, India)", color = VoteTokens.TextTertiary) },
            leadingIcon = { Icon(Icons.Outlined.Home, contentDescription = null, tint = VoteTokens.TextSecondary) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = jobRole,
            onValueChange = { jobRole = it.take(80) },
            placeholder = { Text("Job / Role (e.g. Product Designer)", color = VoteTokens.TextTertiary) },
            leadingIcon = { Icon(Icons.Outlined.WorkOutline, contentDescription = null, tint = VoteTokens.TextSecondary) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            CREATE_CATEGORIES.forEach { c ->
                val selected = category == c
                Surface(
                    onClick = { category = c },
                    color = if (selected) VoteTokens.BlueSoft else VoteTokens.SurfaceMuted,
                    shape = CircleShape,
                ) {
                    Text(
                        text = c,
                        color = if (selected) VoteTokens.Blue else VoteTokens.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }

        Column {
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it.take(160) },
                placeholder = { Text("Bio (optional)", color = VoteTokens.TextTertiary) },
                leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null, tint = VoteTokens.TextSecondary) },
                minLines = 3,
                maxLines = 4,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = "${bio.length} / 160",
                color = VoteTokens.TextTertiary,
                fontSize = 11.5.sp,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 4.dp),
            )
        }

        Spacer(Modifier.height(4.dp))

        Button(
            onClick = { onSubmit(fullName, username, city, jobRole, bio, photoKey, category) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VoteTokens.Blue),
        ) {
            Text(
                text = if (editingPage != null) "Save Changes" else "Create Profile",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

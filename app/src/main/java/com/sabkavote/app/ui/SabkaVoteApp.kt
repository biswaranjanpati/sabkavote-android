package com.sabkavote.app.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabkavote.app.data.AppViewMode
import com.sabkavote.app.data.PageFilterTab
import com.sabkavote.app.data.PageSortOption
import com.sabkavote.app.data.formatCount
import com.sabkavote.app.ui.theme.AstryxTokens

@Composable
fun SabkaVoteApp(
    viewModel: SabkaVoteViewModel,
    onSignInClick: () -> Unit,
    onSharePage: (String, String) -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = AstryxTokens.CanvasDark,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(AstryxTokens.CanvasDark),
        ) {
            // Ultra-clean Meta Astryx top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(AstryxTokens.Accent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("SV", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    }
                    Column {
                        Text(
                            text = "SabkaVote",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "${formatCount(state.stats.totalPages)} pages · ${formatCount(state.stats.totalVotes)} votes",
                            color = AstryxTokens.TextSecondaryDark,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }

                // Segmented Swipe / Explore toggle
                Surface(
                    color = AstryxTokens.SurfaceElevatedDark,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                ) {
                    Row(modifier = Modifier.padding(3.dp)) {
                        ModePill(
                            active = state.viewMode == AppViewMode.DECK,
                            icon = Icons.Rounded.Style,
                            label = "Swipe",
                        ) { viewModel.setViewMode(AppViewMode.DECK) }
                        ModePill(
                            active = state.viewMode == AppViewMode.GRID,
                            icon = Icons.Rounded.GridView,
                            label = "Grid",
                        ) { viewModel.setViewMode(AppViewMode.GRID) }
                    }
                }

                // Right actions: Create (+) & Account
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = { viewModel.openCreateDialog(null) },
                        modifier = Modifier.size(34.dp),
                        shape = CircleShape,
                        color = AstryxTokens.Accent,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Add, contentDescription = "Apni Pehchaan Banao", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(Modifier.width(4.dp))
                    if (state.user != null) {
                        IconButton(
                            onClick = { viewModel.signOut() },
                            modifier = Modifier.size(34.dp),
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = "Sign out",
                                tint = AstryxTokens.TextSecondaryDark,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    } else {
                        IconButton(
                            onClick = onSignInClick,
                            modifier = Modifier.size(34.dp),
                        ) {
                            Icon(
                                Icons.Rounded.Person,
                                contentDescription = "Sign in",
                                tint = Color.White,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                }
            }

            // Optional compact Auto-Voter identity pill banner
            if (state.myVoterPage != null) {
                val mine = state.myVoterPage!!
                Surface(
                    onClick = { viewModel.openDetail(mine.id) },
                    color = AstryxTokens.AccentSoft,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, AstryxTokens.Accent.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .padding(horizontal = 14.dp)
                        .padding(bottom = 6.dp)
                        .align(Alignment.CenterHorizontally),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = AstryxTokens.Accent, modifier = Modifier.size(14.dp))
                        Text(
                            text = "Aapka Page: @${mine.handle} · ${formatCount(mine.likes)} 👍",
                            color = Color(0xFFD9DDFF),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            // Main View Switcher
            if (state.viewMode == AppViewMode.DECK) {
                val current = state.currentDeckCard
                val next = state.nextDeckCard

                if (current != null) {
                    // Tinder-style swipe deck takes the full stage!
                    PehchaanSwipeDeck(
                        current = current,
                        next = next,
                        myVote = state.myVotes[current.id] ?: 0,
                        onSwipeVote = { page, value ->
                            viewModel.voteAndAdvance(page, value, advanceDeckAfter = true, onNeedSignIn = onSignInClick)
                        },
                        onOpenDetail = { viewModel.openDetail(it.id) },
                        onOpenUrl = onOpenUrl,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                    )

                    Spacer(Modifier.height(6.dp))

                    // Big Like & Dislike action bar with LIVE COUNTS right underneath
                    BottomVoteDock(
                        page = current,
                        myVote = state.myVotes[current.id] ?: 0,
                        onRewind = { viewModel.rewindCard() },
                        onDislike = {
                            viewModel.voteAndAdvance(current, -1, advanceDeckAfter = true, onNeedSignIn = onSignInClick)
                        },
                        onInfo = { viewModel.openDetail(current.id) },
                        onLike = {
                            viewModel.voteAndAdvance(current, 1, advanceDeckAfter = true, onNeedSignIn = onSignInClick)
                        },
                        onShare = { onSharePage(current.id, current.title) },
                    )

                    Spacer(Modifier.height(6.dp))
                }
            } else {
                // Clean 2-column Astryx Explore Grid
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = { viewModel.updateSearch(it) },
                        placeholder = { Text("Naam, shehar, job ya @handle search karo...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PageFilterTab.entries.forEach { tab ->
                            if (tab == PageFilterTab.MINE && state.user == null) return@forEach
                            FilterChip(
                                selected = state.selectedTab == tab,
                                onClick = { viewModel.selectTab(tab) },
                                label = {
                                    Text(
                                        if (tab == PageFilterTab.MINE) "${tab.label} (${state.myPagesCount})" else tab.label
                                    )
                                },
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        PageSortOption.entries.forEach { opt ->
                            FilterChip(
                                selected = state.selectedSort == opt,
                                onClick = { viewModel.selectSort(opt) },
                                label = { Text(opt.label) },
                            )
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(bottom = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        items(state.filteredPages, key = { it.id }) { page ->
                            AstryxGridCard(
                                page = page,
                                onClick = { viewModel.jumpToCardInDeck(page.id) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (state.showCreateDialog) {
        CreateOrEditPageDialog(
            editingPage = state.editingPage,
            submitting = state.formSubmitting,
            errorMessage = state.formError,
            onDismiss = { viewModel.closeCreateDialog() },
            onSubmit = { title, handle, age, city, hometown, job, company, photoKey, desc, cat, col ->
                viewModel.submitPage(
                    title, handle, age, city, hometown, job, company, photoKey, desc, cat, col,
                    onNeedSignIn = onSignInClick,
                )
            },
        )
    }

    val detailId = state.detailPageId
    val detailPage = detailId?.let { id -> state.pages.firstOrNull { it.id == id } }
    if (detailPage != null) {
        PageDetailDialog(
            page = detailPage,
            spawnedPages = state.detailSpawnedPages,
            myVote = state.myVotes[detailPage.id] ?: 0,
            isOwner = state.user != null && detailPage.ownerId == state.user?.uid,
            isBusy = state.votingIds.contains(detailPage.id),
            onDismiss = { viewModel.closeDetail() },
            onVote = { value ->
                viewModel.voteAndAdvance(detailPage, value, advanceDeckAfter = false, onNeedSignIn = onSignInClick)
            },
            onOpenPage = { id -> viewModel.openDetail(id) },
            onOpenUrl = onOpenUrl,
            onEdit = { viewModel.openCreateDialog(detailPage) },
            onDelete = { viewModel.deletePage(detailPage.id) },
            onShare = { onSharePage(detailPage.id, detailPage.title) },
        )
    }

    val celebrate = state.celebrationPage
    if (celebrate != null) {
        AutoVoterCelebrationDialog(
            page = celebrate,
            onDismiss = { viewModel.dismissCelebration() },
            onOpenMyPage = {
                viewModel.dismissCelebration()
                viewModel.openDetail(celebrate.id)
            },
            onEditMyPage = {
                viewModel.dismissCelebration()
                viewModel.openCreateDialog(celebrate)
            },
        )
    }
}

@Composable
private fun ModePill(
    active: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = if (active) AstryxTokens.Accent else Color.Transparent,
        shape = CircleShape,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (active) Color.White else AstryxTokens.TextSecondaryDark,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = label,
                color = if (active) Color.White else AstryxTokens.TextSecondaryDark,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

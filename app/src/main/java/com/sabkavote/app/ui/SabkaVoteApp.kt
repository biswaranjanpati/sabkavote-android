package com.sabkavote.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
            // Minimal Meta Astryx top bar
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
                            text = "Public Identity & Vote Index",
                            color = AstryxTokens.TextSecondaryDark,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }

                // Segmented Feed / Directory switcher
                Surface(
                    color = AstryxTokens.SurfaceElevatedDark,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, AstryxTokens.HairlineDark),
                ) {
                    Row(modifier = Modifier.padding(3.dp)) {
                        ModePill(
                            active = state.viewMode == AppViewMode.FEED,
                            icon = Icons.Rounded.ViewAgenda,
                            label = "Feed",
                        ) { viewModel.setViewMode(AppViewMode.FEED) }
                        ModePill(
                            active = state.viewMode == AppViewMode.GRID,
                            icon = Icons.Rounded.GridView,
                            label = "Grid",
                        ) { viewModel.setViewMode(AppViewMode.GRID) }
                    }
                }

                // Create + Account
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
                        IconButton(onClick = { viewModel.signOut() }, modifier = Modifier.size(34.dp)) {
                            Icon(
                                Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = "Sign out",
                                tint = AstryxTokens.TextSecondaryDark,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    } else {
                        IconButton(onClick = onSignInClick, modifier = Modifier.size(34.dp)) {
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

            // Shared Astryx Search + Filter Strip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Compact live stats bar
                Surface(
                    color = AstryxTokens.SurfaceDark,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, AstryxTokens.HairlineDark),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MiniStat(formatCount(state.stats.totalPages), "Pages", Color.White)
                        MiniStat(formatCount(state.stats.autoVoterPages), "Auto-Voters", Color(0xFFA5B4FC))
                        MiniStat(formatCount(state.stats.totalVotes), "Total Votes", AstryxTokens.Like)
                    }
                }

                // My auto-voter page pill when signed in & generated
                if (state.myVoterPage != null) {
                    val mine = state.myVoterPage!!
                    Surface(
                        onClick = { viewModel.openDetail(mine.id) },
                        color = AstryxTokens.AccentSoft,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AstryxTokens.Accent.copy(alpha = 0.38f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = AstryxTokens.Accent, modifier = Modifier.size(15.dp))
                                Text(
                                    text = "Aapka Auto-Page: @${mine.handle}",
                                    color = Color(0xFFE0E7FF),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Text(
                                text = "👍 ${formatCount(mine.likes)} · 👎 ${formatCount(mine.dislikes)}",
                                color = AstryxTokens.TextSecondaryDark,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.updateSearch(it) },
                    placeholder = { Text("Naam, job, ghar ya @handle search karo...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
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
                                Text(if (tab == PageFilterTab.MINE) "${tab.label} (${state.myPagesCount})" else tab.label)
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
            }

            // Main View: Public Ballot Feed (default) vs Directory Grid
            val list = state.filteredPages
            if (state.viewMode == AppViewMode.FEED) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(list, key = { it.id }) { page ->
                        PehchaanBallotCard(
                            page = page,
                            myVote = state.myVotes[page.id] ?: 0,
                            isMine = state.user != null && page.ownerId == state.user?.uid,
                            isBusy = state.votingIds.contains(page.id),
                            onOpenDetail = { viewModel.openDetail(page.id) },
                            onOpenOrigin = { originId -> viewModel.openDetail(originId) },
                            onVote = { value ->
                                viewModel.voteAndAdvance(
                                    page,
                                    value,
                                    advanceDeckAfter = false,
                                    onNeedSignIn = onSignInClick,
                                )
                            },
                            onOpenUrl = onOpenUrl,
                            onShare = { onSharePage(page.id, page.title) },
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(list, key = { it.id }) { page ->
                        AstryxDirectoryCard(
                            page = page,
                            onClick = { viewModel.openDetail(page.id) },
                        )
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
private fun MiniStat(value: String, label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(value, color = color, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
        Text(label, color = AstryxTokens.TextSecondaryDark, fontSize = 11.sp, fontWeight = FontWeight.Medium)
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

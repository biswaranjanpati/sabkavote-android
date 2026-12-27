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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sabkavote.app.data.ALL_CATEGORIES
import com.sabkavote.app.data.PageFilterTab
import com.sabkavote.app.data.PageSortOption
import com.sabkavote.app.data.formatCount

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SabkaVoteApp(
    viewModel: SabkaVoteViewModel,
    onSignInClick: () -> Unit,
    onSharePage: (String, String) -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scheme = MaterialTheme.colorScheme

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = scheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = scheme.background),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.linearGradient(listOf(Color(0xFFF97316), Color(0xFFE11D48)))
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("SV", color = Color.White, fontWeight = FontWeight.ExtraBold)
                        }
                        Column {
                            Text(
                                text = "SabkaVote",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "Har voter ka apna page",
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refreshFeed(isInitial = false) }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
                    }
                    if (state.user != null) {
                        IconButton(onClick = { viewModel.signOut() }) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Sign out")
                        }
                    } else {
                        TextButton(onClick = onSignInClick) {
                            Text("Sign in", fontWeight = FontWeight.Bold)
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (state.user == null) onSignInClick() else viewModel.openCreateDialog(null)
                },
                containerColor = scheme.primary,
                contentColor = scheme.onPrimary,
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Page Banao")
            }
        },
    ) { padding ->
        val filtered = state.filteredPages

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Hero Banner
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = scheme.surface,
                    border = BorderStroke(1.2.dp, scheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            color = scheme.primaryContainer,
                            shape = CircleShape,
                        ) {
                            Text(
                                text = "Vote karo, apna page pao — crores tak!",
                                color = scheme.primary,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }

                        Text(
                            text = "Har Vote Ek Naya Page Banata Hai.",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                        )

                        Text(
                            text = "Apna page banao ya kisi bhi page pe Pasand / Na Pasand vote do. Pehla vote dalte hi aapka apna votable page auto-ban jayega!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            StatTile(
                                modifier = Modifier.weight(1f),
                                value = formatCount(state.stats.totalPages.coerceAtLeast(state.pages.size)),
                                label = "Pages",
                                accent = scheme.onSurface,
                            )
                            StatTile(
                                modifier = Modifier.weight(1f),
                                value = formatCount(
                                    state.stats.autoVoterPages.coerceAtLeast(
                                        state.pages.count { it.isAutoVoterPage }
                                    )
                                ),
                                label = "Auto-Voter",
                                accent = scheme.secondary,
                            )
                            StatTile(
                                modifier = Modifier.weight(1f),
                                value = formatCount(state.stats.totalVotes),
                                label = "Total Votes",
                                accent = scheme.tertiary,
                            )
                        }

                        if (state.myVoterPage != null) {
                            val mine = state.myVoterPage!!
                            Surface(
                                color = scheme.secondaryContainer,
                                shape = RoundedCornerShape(12.dp),
                                onClick = { viewModel.openDetail(mine.id) },
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = scheme.secondary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = "Mera Voter Page: @${mine.handle}",
                                        color = scheme.secondary,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Search bar
            item {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.updateSearch(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Page ya @handle search karo...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = CircleShape,
                )
            }

            // Filter tabs
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PageFilterTab.entries.forEach { tab ->
                        if (tab == PageFilterTab.MINE && state.user == null) return@forEach
                        val label = if (tab == PageFilterTab.MINE) {
                            "${tab.label} (${state.myPagesCount})"
                        } else {
                            tab.label
                        }
                        FilterChip(
                            selected = state.selectedTab == tab,
                            onClick = { viewModel.selectTab(tab) },
                            label = { Text(label) },
                        )
                    }
                }
            }

            // Categories + Sort
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PageSortOption.entries.forEach { opt ->
                        FilterChip(
                            selected = state.selectedSort == opt,
                            onClick = { viewModel.selectSort(opt) },
                            label = { Text(opt.label) },
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    ALL_CATEGORIES.forEach { cat ->
                        FilterChip(
                            selected = state.selectedCategory == cat,
                            onClick = { viewModel.selectCategory(cat) },
                            label = { Text(cat) },
                        )
                    }
                }
            }

            // Content
            when {
                state.loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                state.error != null -> {
                    item {
                        Surface(
                            color = scheme.errorContainer,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = state.error.orEmpty(),
                                    color = scheme.error,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Button(onClick = { viewModel.refreshFeed(isInitial = true) }) {
                                    Text("Retry")
                                }
                            }
                        }
                    }
                }
                filtered.isEmpty() -> {
                    item {
                        Surface(
                            color = scheme.surface,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, scheme.outline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "Yahan koi page nahi mila",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "Filter reset karo ya apna naya page launch karo!",
                                    color = scheme.onSurfaceVariant,
                                )
                                Button(
                                    onClick = {
                                        viewModel.selectTab(PageFilterTab.ALL)
                                        viewModel.selectCategory("All")
                                        viewModel.updateSearch("")
                                    }
                                ) {
                                    Text("Reset Filters")
                                }
                            }
                        }
                    }
                }
                else -> {
                    items(filtered, key = { it.id }) { page ->
                        VotePageCard(
                            page = page,
                            myVote = state.myVotes[page.id] ?: 0,
                            isMine = state.user != null && page.ownerId == state.user?.uid,
                            isBusy = state.votingIds.contains(page.id),
                            onOpenDetail = { viewModel.openDetail(page.id) },
                            onOpenOrigin = { originId -> viewModel.openDetail(originId) },
                            onVote = { value -> viewModel.voteOnPage(page, value, onSignInClick) },
                            onShare = { onSharePage(page.id, page.title) },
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
            onSubmit = { t, h, d, c, col -> viewModel.submitPage(t, h, d, c, col) },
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
            onVote = { value -> viewModel.voteOnPage(detailPage, value, onSignInClick) },
            onOpenPage = { id -> viewModel.openDetail(id) },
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
            onShare = { onSharePage(celebrate.id, celebrate.title) },
        )
    }
}

@Composable
private fun StatTile(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    accent: Color,
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

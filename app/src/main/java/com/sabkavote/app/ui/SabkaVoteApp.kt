package com.sabkavote.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.sabkavote.app.data.BottomTab
import com.sabkavote.app.ui.theme.VoteTokens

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

    if (state.showWelcome) {
        WelcomeScreen(
            onGetStarted = { viewModel.dismissWelcome(openCreate = false) },
            onLogIn = {
                viewModel.dismissWelcome(openCreate = false)
                onSignInClick()
            },
        )
        return
    }

    Scaffold(
        containerColor = Color.White,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (!state.showCreateScreen && !state.showMyVotes && !state.showAnalytics) {
                VoteBottomNavBar(
                    currentTab = state.currentTab,
                    onSelectTab = { viewModel.selectBottomTab(it) },
                    onCreateClick = { viewModel.openCreateScreen(null) },
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when {
                state.showCreateScreen -> {
                    CreateProfileScreen(
                        editingPage = state.editingPage,
                        errorMessage = state.formError,
                        onBack = { viewModel.closeCreateScreen() },
                        onSubmit = { fullName, handle, city, jobRole, bio, photoKey, category ->
                            viewModel.submitProfile(
                                fullName, handle, city, jobRole, bio, photoKey, category,
                                onNeedSignIn = onSignInClick,
                            )
                        },
                    )
                }
                state.showMyVotes -> {
                    MyVotesScreen(
                        pages = state.pages,
                        myVotes = state.myVotes,
                        voteTimes = state.voteTimes,
                        savedIds = state.savedIds,
                        onBack = { viewModel.closeMyVotes() },
                        onOpenProfile = { viewModel.openDetail(it) },
                    )
                }
                state.showAnalytics -> {
                    AnalyticsScreen(
                        profile = state.displayMyProfile,
                        activeRange = state.analyticsRange,
                        onSelectRange = { viewModel.selectAnalyticsRange(it) },
                        onBack = { viewModel.closeAnalytics() },
                    )
                }
                state.detailPageId != null -> {
                    val detail = state.pages.firstOrNull { it.id == state.detailPageId }
                    if (detail != null) {
                        ProfileDetailScreen(
                            page = detail,
                            spawnedPages = state.detailSpawnedPages,
                            myVote = state.myVotes[detail.id] ?: 0,
                            isSaved = state.savedIds.contains(detail.id),
                            isOwnProfileView = detail.id == state.myVoterPage?.id,
                            isOwner = state.user != null && detail.ownerId == state.user?.uid,
                            showBack = true,
                            onBack = { viewModel.closeDetail() },
                            onVote = { viewModel.voteOnPage(detail, it) },
                            onToggleSave = { viewModel.toggleSaved(detail.id) },
                            onShare = { onSharePage(detail.id, detail.title) },
                            onOpenUrl = onOpenUrl,
                            onOpenProfile = { viewModel.openDetail(it) },
                            onOpenMyVotes = { viewModel.openMyVotes() },
                            onOpenAnalytics = { viewModel.openAnalytics() },
                            onEdit = { viewModel.openCreateScreen(detail) },
                            onDelete = { viewModel.deletePage(detail.id) },
                        )
                    }
                }
                state.currentTab == BottomTab.HOME -> {
                    HomeScreen(
                        pages = state.homeFeedPages,
                        activeTab = state.homeTab,
                        myVotes = state.myVotes,
                        onSelectTab = { viewModel.selectHomeTab(it) },
                        onOpenProfile = { viewModel.openDetail(it) },
                        onVote = { page, value -> viewModel.voteOnPage(page, value) },
                        onOpenNotifications = { viewModel.openMyVotes() },
                    )
                }
                state.currentTab == BottomTab.EXPLORE -> {
                    ExploreScreen(
                        pages = state.explorePages,
                        query = state.searchQuery,
                        activeChip = state.exploreChip,
                        onQueryChange = { viewModel.updateSearch(it) },
                        onChipSelect = { viewModel.selectExploreChip(it) },
                        onOpenProfile = { viewModel.openDetail(it) },
                    )
                }
                state.currentTab == BottomTab.LEADERBOARD -> {
                    LeaderboardScreen(
                        pages = state.leaderboardPages,
                        activeTab = state.leaderboardTab,
                        onSelectTab = { viewModel.selectLeaderboardTab(it) },
                        onOpenProfile = { viewModel.openDetail(it) },
                    )
                }
                state.currentTab == BottomTab.PROFILE -> {
                    val mine = state.displayMyProfile
                    ProfileDetailScreen(
                        page = mine,
                        spawnedPages = state.pages.filter { it.originPageId == mine.id },
                        myVote = state.myVotes[mine.id] ?: 0,
                        isSaved = state.savedIds.contains(mine.id),
                        isOwnProfileView = true,
                        isOwner = true,
                        showBack = false,
                        onBack = {},
                        onVote = { viewModel.voteOnPage(mine, it) },
                        onToggleSave = { viewModel.toggleSaved(mine.id) },
                        onShare = { onSharePage(mine.id, mine.title) },
                        onOpenUrl = onOpenUrl,
                        onOpenProfile = { viewModel.openDetail(it) },
                        onOpenMyVotes = { viewModel.openMyVotes() },
                        onOpenAnalytics = { viewModel.openAnalytics() },
                        onEdit = { viewModel.openCreateScreen(mine) },
                        onDelete = { viewModel.deletePage(mine.id) },
                    )
                }
            }
        }
    }

    val celeb = state.celebrationPage
    if (celeb != null) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissCelebration() },
            containerColor = Color.White,
            title = { Text("Your Voting Page is Live!", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column {
                    Text("Because you voted, @${celeb.handle} was created automatically. People can now vote on your profile too!")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.dismissCelebration()
                    viewModel.openCreateScreen(celeb)
                }) { Text("Edit Profile") }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.dismissCelebration()
                        viewModel.openDetail(celeb.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VoteTokens.Blue),
                ) { Text("View My Page") }
            },
        )
    }
}

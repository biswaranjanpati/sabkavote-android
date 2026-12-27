package com.sabkavote.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.sabkavote.app.data.AnalyticsRange
import com.sabkavote.app.data.BottomTab
import com.sabkavote.app.data.HomeFeedTab
import com.sabkavote.app.data.LeaderboardTab
import com.sabkavote.app.data.PlatformStats
import com.sabkavote.app.data.SabkaVoteRepository
import com.sabkavote.app.data.VotePage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private val SEED_PROFILES = listOf(
    VotePage(
        id = "u_seed_priya",
        title = "Ananya Das",
        handle = "ananya_das",
        age = 26,
        city = "Kolkata, India",
        hometown = "Shillong, Meghalaya",
        jobRole = "Content Creator · Traveler",
        company = "Independent",
        photoKey = "profile_priya",
        verified = true,
        description = "Travel, stories and sustainable living. Sharing real experiences, one place at a time.",
        category = "Creator",
        avatarColor = "emerald",
        ownerId = "system_seed",
        ownerName = "Ananya Das",
        isPublic = true,
        isAutoVoterPage = true,
        originPageId = "p_aarav-verma",
        originPageTitle = "Rohit Mehra",
        likes = 2936,
        dislikes = 476,
        totalVotes = 3412,
        score = 2460,
        spawnedPages = 12,
        createdAt = "2026-12-26T12:20:00.000Z",
        updatedAt = "2026-12-27T09:15:00.000Z",
    ),
    VotePage(
        id = "p_aarav-verma",
        title = "Rohit Mehra",
        handle = "rohit_mehra",
        age = 27,
        city = "Bengaluru, India",
        hometown = "Jaipur, Rajasthan",
        jobRole = "Product Designer",
        company = "Swiggy",
        photoKey = "profile_aarav",
        verified = true,
        description = "Clean interfaces, thoughtful products and rooftop chai. Building experiences used by millions.",
        category = "Design",
        avatarColor = "blue",
        ownerId = "system_seed",
        ownerName = "Rohit Mehra",
        isPublic = true,
        isAutoVoterPage = false,
        originPageId = "",
        originPageTitle = "",
        likes = 7215,
        dislikes = 627,
        totalVotes = 7842,
        score = 6588,
        spawnedPages = 19,
        createdAt = "2026-12-21T08:00:00.000Z",
        updatedAt = "2026-12-27T08:00:00.000Z",
    ),
    VotePage(
        id = "p_meera-nair",
        title = "Sneha Kapoor",
        handle = "sneha_kapoor",
        age = 26,
        city = "Mumbai, India",
        hometown = "Kochi, Kerala",
        jobRole = "Artist · Illustrator",
        company = "Studio Bandra",
        photoKey = "profile_meera",
        verified = true,
        description = "Visual storyteller, editorial illustrator, and minimalist studio founder based in Mumbai.",
        category = "Design",
        avatarColor = "teal",
        ownerId = "system_seed",
        ownerName = "Sneha Kapoor",
        isPublic = true,
        isAutoVoterPage = false,
        originPageId = "",
        originPageTitle = "",
        likes = 5454,
        dislikes = 674,
        totalVotes = 6128,
        score = 4780,
        spawnedPages = 14,
        createdAt = "2026-12-22T09:15:00.000Z",
        updatedAt = "2026-12-27T08:20:00.000Z",
    ),
    VotePage(
        id = "p_rohan-kapoor",
        title = "Arjun Rao",
        handle = "arjun_rao",
        age = 29,
        city = "New Delhi, India",
        hometown = "Chandigarh",
        jobRole = "Indie Builder",
        company = "Subah Labs",
        photoKey = "profile_rohan",
        verified = false,
        description = "Shipping useful products, specialty coffee roaster on weekends, and writing about building in India.",
        category = "Tech",
        avatarColor = "amber",
        ownerId = "system_seed",
        ownerName = "Arjun Rao",
        isPublic = true,
        isAutoVoterPage = false,
        originPageId = "",
        originPageTitle = "",
        likes = 2265,
        dislikes = 639,
        totalVotes = 2904,
        score = 1626,
        spawnedPages = 8,
        createdAt = "2026-12-23T11:30:00.000Z",
        updatedAt = "2026-12-27T07:50:00.000Z",
    ),
    VotePage(
        id = "u_seed_ananya",
        title = "Neha Iyer",
        handle = "neha_iyer",
        age = 28,
        city = "Bhubaneswar, India",
        hometown = "Cuttack, Odisha",
        jobRole = "Photographer",
        company = "AIIMS Wellness",
        photoKey = "profile_ananya",
        verified = true,
        description = "Auto-created my page by voting on Rohit Mehra! Capturing calm mornings, portraits and real people.",
        category = "Auto-Voter",
        avatarColor = "emerald",
        ownerId = "system_seed",
        ownerName = "Neha Iyer",
        isPublic = true,
        isAutoVoterPage = true,
        originPageId = "p_aarav-verma",
        originPageTitle = "Rohit Mehra",
        likes = 1851,
        dislikes = 585,
        totalVotes = 2436,
        score = 1266,
        spawnedPages = 5,
        createdAt = "2026-12-24T13:10:00.000Z",
        updatedAt = "2026-12-27T09:00:00.000Z",
    ),
    VotePage(
        id = "p_kabir-malhotra",
        title = "Kabir Malhotra",
        handle = "kabir_malhotra",
        age = 30,
        city = "Hyderabad, India",
        hometown = "Pune, Maharashtra",
        jobRole = "Urban Architect",
        company = "Studio Deccan",
        photoKey = "profile_kabir",
        verified = true,
        description = "Walkable streets, green rooftops and human-first architecture across Indian cities.",
        category = "Architecture",
        avatarColor = "indigo",
        ownerId = "system_seed",
        ownerName = "Kabir Malhotra",
        isPublic = true,
        isAutoVoterPage = false,
        originPageId = "",
        originPageTitle = "",
        likes = 1692,
        dislikes = 418,
        totalVotes = 2110,
        score = 1274,
        spawnedPages = 6,
        createdAt = "2026-12-25T10:00:00.000Z",
        updatedAt = "2026-12-27T08:40:00.000Z",
    ),
)

data class SabkaVoteUiState(
    val user: FirebaseUser? = null,
    val showWelcome: Boolean = true,
    val currentTab: BottomTab = BottomTab.HOME,
    val homeTab: HomeFeedTab = HomeFeedTab.FOR_YOU,
    val leaderboardTab: LeaderboardTab = LeaderboardTab.MOST_LIKED,
    val analyticsRange: AnalyticsRange = AnalyticsRange.D30,
    val showCreateScreen: Boolean = false,
    val editingPage: VotePage? = null,
    val detailPageId: String? = null,
    val detailSpawnedPages: List<VotePage> = emptyList(),
    val showMyVotes: Boolean = false,
    val showAnalytics: Boolean = false,
    val pages: List<VotePage> = SEED_PROFILES,
    val stats: PlatformStats = PlatformStats(
        totalPages = SEED_PROFILES.size,
        autoVoterPages = SEED_PROFILES.count { it.isAutoVoterPage },
        totalVotes = SEED_PROFILES.sumOf { it.totalVotes },
        totalLikes = SEED_PROFILES.sumOf { it.likes },
        totalDislikes = SEED_PROFILES.sumOf { it.dislikes },
    ),
    val myVotes: Map<String, Int> = mapOf(
        "p_aarav-verma" to 1,
        "p_meera-nair" to -1,
        "u_seed_priya" to 1,
        "p_rohan-kapoor" to 1,
    ),
    val voteTimes: Map<String, String> = mapOf(
        "p_aarav-verma" to "2 days ago",
        "p_meera-nair" to "3 days ago",
        "u_seed_priya" to "5 days ago",
        "p_rohan-kapoor" to "6 days ago",
    ),
    val savedIds: Set<String> = setOf("u_seed_priya", "p_aarav-verma"),
    val myVoterPage: VotePage? = null,
    val searchQuery: String = "",
    val exploreChip: String = "All",
    val votingIds: Set<String> = emptySet(),
    val formSubmitting: Boolean = false,
    val formError: String? = null,
    val celebrationPage: VotePage? = null,
    val snackbarMessage: String? = null,
) {
    val homeFeedPages: List<VotePage>
        get() = when (homeTab) {
            HomeFeedTab.FOR_YOU -> pages
            HomeFeedTab.TRENDING -> pages.sortedByDescending { it.totalVotes }
            HomeFeedTab.NEW -> pages.sortedByDescending { it.createdAt }
        }

    val explorePages: List<VotePage>
        get() {
            val q = searchQuery.trim().lowercase()
            return pages.filter { p ->
                val matchesChip = when (exploreChip) {
                    "Creators" -> p.category == "Creator" || p.jobRole.contains("Creator", true)
                    "Designers" -> p.category == "Design" || p.jobRole.contains("Design", true)
                    "Builders" -> p.category == "Tech" || p.jobRole.contains("Builder", true) || p.category == "Architecture"
                    "Auto-Voters" -> p.isAutoVoterPage
                    else -> true
                }
                val matchesQuery = q.isEmpty() ||
                    p.title.lowercase().contains(q) ||
                    p.handle.lowercase().contains(q) ||
                    p.city.lowercase().contains(q) ||
                    p.jobRole.lowercase().contains(q)
                matchesChip && matchesQuery
            }
        }

    val leaderboardPages: List<VotePage>
        get() = when (leaderboardTab) {
            LeaderboardTab.MOST_LIKED -> pages.sortedByDescending { it.likePct }
            LeaderboardTab.TRENDING -> pages.sortedByDescending { it.totalVotes }
            LeaderboardTab.RISING -> pages.sortedByDescending { it.spawnedPages }
        }

    val displayMyProfile: VotePage
        get() = myVoterPage ?: pages.firstOrNull() ?: SEED_PROFILES.first()
}

class SabkaVoteViewModel(
    val repository: SabkaVoteRepository = SabkaVoteRepository(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
) : ViewModel() {

    private val _state = MutableStateFlow(SabkaVoteUiState(user = auth.currentUser))
    val state: StateFlow<SabkaVoteUiState> = _state.asStateFlow()

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val u = firebaseAuth.currentUser
        _state.update { it.copy(user = u) }
        if (u != null) loadMyState()
    }

    init {
        auth.addAuthStateListener(authListener)
        refreshFeed()
    }

    override fun onCleared() {
        auth.removeAuthStateListener(authListener)
        super.onCleared()
    }

    fun refreshFeed() {
        viewModelScope.launch {
            try {
                val remotePages = repository.fetchPages()
                val remoteStats = repository.fetchStats()
                if (remotePages.isNotEmpty()) {
                    // Merge server fields while preserving rich portraits & local preview counts if newly seeded
                    val uid = auth.currentUser?.uid
                    val myVoter = uid?.let { u -> remotePages.firstOrNull { it.id == "u_$u" } }
                    _state.update { st ->
                        st.copy(
                            pages = remotePages.ifEmpty { st.pages },
                            stats = if (remoteStats.totalPages > 0) remoteStats else st.stats,
                            myVoterPage = myVoter ?: st.myVoterPage,
                        )
                    }
                }
                if (auth.currentUser != null) loadMyState()
            } catch (_: Exception) {
                // Keep crisp local profiles visible smoothly
            }
        }
    }

    private fun loadMyState() {
        viewModelScope.launch {
            val token = getIdToken() ?: return@launch
            try {
                val me = repository.fetchMyState(token)
                _state.update {
                    it.copy(
                        myVotes = if (me.votes.isNotEmpty()) me.votes else it.myVotes,
                        myVoterPage = me.myVoterPage ?: it.myVoterPage,
                    )
                }
            } catch (_: Exception) {
            }
        }
    }

    fun dismissWelcome(openCreate: Boolean = false) = _state.update {
        it.copy(showWelcome = false, showCreateScreen = openCreate)
    }

    fun selectBottomTab(tab: BottomTab) = _state.update {
        it.copy(
            currentTab = tab,
            detailPageId = null,
            showMyVotes = false,
            showAnalytics = false,
            showCreateScreen = false,
        )
    }

    fun selectHomeTab(tab: HomeFeedTab) = _state.update { it.copy(homeTab = tab) }
    fun selectLeaderboardTab(tab: LeaderboardTab) = _state.update { it.copy(leaderboardTab = tab) }
    fun selectAnalyticsRange(range: AnalyticsRange) = _state.update { it.copy(analyticsRange = range) }
    fun selectExploreChip(chip: String) = _state.update { it.copy(exploreChip = chip) }
    fun updateSearch(q: String) = _state.update { it.copy(searchQuery = q) }
    fun clearSnackbar() = _state.update { it.copy(snackbarMessage = null) }
    fun showMessage(msg: String) = _state.update { it.copy(snackbarMessage = msg) }
    fun dismissCelebration() = _state.update { it.copy(celebrationPage = null) }

    fun toggleSaved(pageId: String) = _state.update { st ->
        val next = st.savedIds.toMutableSet()
        val added = if (next.contains(pageId)) {
            next.remove(pageId); false
        } else {
            next.add(pageId); true
        }
        st.copy(savedIds = next, snackbarMessage = if (added) "Saved to My Votes" else "Removed from Saved")
    }

    fun openDetail(pageId: String) {
        _state.update {
            it.copy(
                detailPageId = pageId,
                showMyVotes = false,
                showAnalytics = false,
                detailSpawnedPages = it.pages.filter { p -> p.originPageId == pageId },
            )
        }
        viewModelScope.launch {
            try {
                val detail = repository.fetchPageDetail(pageId)
                _state.update { st ->
                    st.copy(detailSpawnedPages = detail.spawnedPagesList)
                }
            } catch (_: Exception) {
            }
        }
    }

    fun closeDetail() = _state.update { it.copy(detailPageId = null) }

    fun openCreateScreen(editing: VotePage? = null) = _state.update {
        it.copy(showCreateScreen = true, editingPage = editing, formError = null)
    }

    fun closeCreateScreen() = _state.update {
        it.copy(showCreateScreen = false, editingPage = null, formError = null)
    }

    fun openMyVotes() = _state.update {
        it.copy(showMyVotes = true, showAnalytics = false, detailPageId = null)
    }

    fun closeMyVotes() = _state.update { it.copy(showMyVotes = false) }

    fun openAnalytics() = _state.update {
        it.copy(showAnalytics = true, showMyVotes = false, detailPageId = null)
    }

    fun closeAnalytics() = _state.update { it.copy(showAnalytics = false) }

    fun voteOnPage(page: VotePage, targetValue: Int) {
        val prevVote = _state.value.myVotes[page.id] ?: 0
        val nextValue = if (prevVote == targetValue) 0 else targetValue

        // Instant optimistic vote count + auto-voter local proof
        _state.update { st ->
            var lDelta = 0
            var dDelta = 0
            if (prevVote == 1) lDelta -= 1
            if (prevVote == -1) dDelta -= 1
            if (nextValue == 1) lDelta += 1
            if (nextValue == -1) dDelta += 1

            val updated = st.pages.map { p ->
                if (p.id == page.id) {
                    val nl = (p.likes + lDelta).coerceAtLeast(0)
                    val nd = (p.dislikes + dDelta).coerceAtLeast(0)
                    p.copy(likes = nl, dislikes = nd, totalVotes = nl + nd, score = nl - nd)
                } else p
            }
            val nextVotes = st.myVotes.toMutableMap()
            val nextTimes = st.voteTimes.toMutableMap()
            if (nextValue == 0) {
                nextVotes.remove(page.id)
                nextTimes.remove(page.id)
            } else {
                nextVotes[page.id] = nextValue
                nextTimes[page.id] = "Just now"
            }

            st.copy(
                pages = updated,
                myVotes = nextVotes,
                voteTimes = nextTimes,
                stats = st.stats.copy(
                    totalLikes = (st.stats.totalLikes + lDelta).coerceAtLeast(0),
                    totalDislikes = (st.stats.totalDislikes + dDelta).coerceAtLeast(0),
                    totalVotes = (st.stats.totalVotes + lDelta + dDelta).coerceAtLeast(0),
                ),
                snackbarMessage = when (nextValue) {
                    1 -> "Liked ${page.title}"
                    -1 -> "Disliked ${page.title}"
                    else -> "Vote removed"
                },
            )
        }

        if (auth.currentUser == null) return
        viewModelScope.launch {
            _state.update { it.copy(votingIds = it.votingIds + page.id) }
            try {
                val token = getIdToken() ?: return@launch
                val res = repository.castVote(page.id, nextValue, token)
                _state.update { st ->
                    val nextList = st.pages.toMutableList()
                    val idx = nextList.indexOfFirst { it.id == res.page.id }
                    if (idx >= 0) nextList[idx] = res.page
                    if (res.autoPageCreated && res.myVoterPage != null && nextList.none { it.id == res.myVoterPage.id }) {
                        nextList.add(0, res.myVoterPage)
                    }
                    st.copy(
                        pages = nextList,
                        myVoterPage = res.myVoterPage ?: st.myVoterPage,
                        stats = res.stats ?: st.stats,
                        celebrationPage = if (res.autoPageCreated) res.myVoterPage else st.celebrationPage,
                    )
                }
            } catch (_: Exception) {
            } finally {
                _state.update { it.copy(votingIds = it.votingIds - page.id) }
            }
        }
    }

    fun submitProfile(
        fullName: String,
        handle: String,
        city: String,
        jobRole: String,
        bio: String,
        photoKey: String,
        category: String,
        onNeedSignIn: () -> Unit,
    ) {
        val name = fullName.trim()
        val cleanHandle = handle.trim().lowercase().removePrefix("@")
            .ifBlank { name.lowercase().replace(Regex("[^a-z0-9]+"), "_") }
        if (name.length < 2) {
            _state.update { it.copy(formError = "Please enter your full name (min 2 chars).") }
            return
        }

        val editing = _state.value.editingPage
        val newLocalPage = VotePage(
            id = editing?.id ?: "p_${cleanHandle.replace("_", "-")}",
            title = name,
            handle = cleanHandle,
            city = city.trim().ifBlank { "India" },
            hometown = city.trim(),
            jobRole = jobRole.trim().ifBlank { "Creator" },
            company = "",
            photoKey = photoKey,
            verified = false,
            description = bio.trim().ifBlank { "Check out my profile and cast your vote!" },
            category = category,
            avatarColor = "blue",
            ownerId = auth.currentUser?.uid ?: "local_preview",
            ownerName = name,
            isPublic = true,
            isAutoVoterPage = editing?.isAutoVoterPage ?: false,
            originPageId = editing?.originPageId.orEmpty(),
            originPageTitle = editing?.originPageTitle.orEmpty(),
            likes = editing?.likes ?: 0,
            dislikes = editing?.dislikes ?: 0,
            totalVotes = editing?.totalVotes ?: 0,
            score = editing?.score ?: 0,
            spawnedPages = editing?.spawnedPages ?: 0,
            createdAt = editing?.createdAt ?: "2026-12-27T16:40:00.000Z",
            updatedAt = "2026-12-27T16:40:00.000Z",
        )

        // Update UI immediately so user sees their created profile right away!
        _state.update { st ->
            val list = st.pages.toMutableList()
            val idx = list.indexOfFirst { it.id == newLocalPage.id }
            if (idx >= 0) list[idx] = newLocalPage else list.add(0, newLocalPage)
            st.copy(
                pages = list,
                myVoterPage = newLocalPage,
                showCreateScreen = false,
                editingPage = null,
                detailPageId = newLocalPage.id,
                currentTab = BottomTab.PROFILE,
                formError = null,
                snackbarMessage = if (editing != null) "Profile updated!" else "Profile created!",
            )
        }

        if (auth.currentUser == null) return
        viewModelScope.launch {
            try {
                val token = getIdToken() ?: return@launch
                if (editing != null) {
                    repository.updatePage(
                        pageId = editing.id,
                        title = name,
                        age = editing.age,
                        city = city.trim(),
                        hometown = editing.hometown,
                        jobRole = jobRole.trim(),
                        company = editing.company,
                        photoKey = photoKey,
                        description = bio.trim(),
                        category = category,
                        avatarColor = "blue",
                        idToken = token,
                    )
                } else {
                    repository.createPage(
                        title = name,
                        handle = cleanHandle.replace("_", "-"),
                        age = 0,
                        city = city.trim(),
                        hometown = city.trim(),
                        jobRole = jobRole.trim(),
                        company = "",
                        photoKey = photoKey,
                        description = bio.trim(),
                        category = category,
                        avatarColor = "blue",
                        idToken = token,
                    )
                }
            } catch (_: Exception) {
            }
        }
    }

    fun deletePage(pageId: String) {
        _state.update { st ->
            st.copy(
                pages = st.pages.filterNot { it.id == pageId },
                detailPageId = null,
                myVoterPage = if (st.myVoterPage?.id == pageId) null else st.myVoterPage,
                snackbarMessage = "Profile deleted.",
            )
        }
        if (auth.currentUser == null) return
        viewModelScope.launch {
            try {
                val token = getIdToken() ?: return@launch
                repository.deletePage(pageId, token)
            } catch (_: Exception) {
            }
        }
    }

    fun signOut() {
        auth.signOut()
        showMessage("Signed out.")
    }

    private suspend fun getIdToken(): String? = try {
        auth.currentUser?.getIdToken(false)?.await()?.token
    } catch (_: Exception) {
        null
    }
}

package com.sabkavote.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.sabkavote.app.data.AppViewMode
import com.sabkavote.app.data.PageFilterTab
import com.sabkavote.app.data.PageSortOption
import com.sabkavote.app.data.PlatformStats
import com.sabkavote.app.data.SabkaVoteRepository
import com.sabkavote.app.data.VotePage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlin.math.abs

// Local fallback concept-proof profiles so the swipe deck feels instant even before network responds
private val PREVIEW_SEED = listOf(
    VotePage(
        id = "p_aarav-verma",
        title = "Aarav Verma",
        handle = "aarav-verma",
        age = 27,
        city = "Koramangala, Bengaluru",
        hometown = "Jaipur, Rajasthan",
        jobRole = "Staff Product Designer",
        company = "Swiggy",
        photoKey = "profile_aarav",
        verified = true,
        description = "Clean interfaces aur rooftop chai ka deewana. Google ya LinkedIn pe search karke dekh lo!",
        category = "Design",
        avatarColor = "indigo",
        ownerId = "system_seed",
        ownerName = "Aarav Verma",
        isPublic = true,
        isAutoVoterPage = false,
        originPageId = "",
        originPageTitle = "",
        likes = 842,
        dislikes = 114,
        totalVotes = 956,
        score = 728,
        spawnedPages = 1,
        createdAt = "2026-12-21T08:00:00.000Z",
        updatedAt = "2026-12-27T08:00:00.000Z",
    ),
    VotePage(
        id = "p_meera-nair",
        title = "Meera Nair",
        handle = "meera-nair",
        age = 26,
        city = "Bandra West, Mumbai",
        hometown = "Kochi, Kerala",
        jobRole = "Principal Software Architect",
        company = "Razorpay",
        photoKey = "profile_meera",
        verified = true,
        description = "High-scale payments infra banati hoon. Open-source contributor aur filter coffee lover.",
        category = "Tech",
        avatarColor = "teal",
        ownerId = "system_seed",
        ownerName = "Meera Nair",
        isPublic = true,
        isAutoVoterPage = false,
        originPageId = "",
        originPageTitle = "",
        likes = 1124,
        dislikes = 148,
        totalVotes = 1272,
        score = 976,
        spawnedPages = 1,
        createdAt = "2026-12-22T09:15:00.000Z",
        updatedAt = "2026-12-27T08:20:00.000Z",
    ),
    VotePage(
        id = "p_rohan-kapoor",
        title = "Rohan Kapoor",
        handle = "rohan-kapoor",
        age = 29,
        city = "Hauz Khas, New Delhi",
        hometown = "Chandigarh",
        jobRole = "Founder & Head Roaster",
        company = "Subah Roastery",
        photoKey = "profile_rohan",
        verified = true,
        description = "Chikmagalur beans se craft espresso aur sourdough cafe chalata hoon.",
        category = "Food",
        avatarColor = "amber",
        ownerId = "system_seed",
        ownerName = "Rohan Kapoor",
        isPublic = true,
        isAutoVoterPage = false,
        originPageId = "",
        originPageTitle = "",
        likes = 695,
        dislikes = 162,
        totalVotes = 857,
        score = 533,
        spawnedPages = 0,
        createdAt = "2026-12-23T11:30:00.000Z",
        updatedAt = "2026-12-27T07:50:00.000Z",
    ),
    VotePage(
        id = "u_seed_ananya",
        title = "Dr. Ananya Mohanty",
        handle = "ananya-mohanty",
        age = 28,
        city = "Saheed Nagar, Bhubaneswar",
        hometown = "Cuttack, Odisha",
        jobRole = "Resident Doctor (Medicine)",
        company = "AIIMS Bhubaneswar",
        photoKey = "profile_ananya",
        verified = true,
        description = "Aarav ke page pe vote kiya aur mera apna pehchaan page auto-ban gaya!",
        category = "Auto-Voter",
        avatarColor = "emerald",
        ownerId = "system_seed",
        ownerName = "Dr. Ananya Mohanty",
        isPublic = true,
        isAutoVoterPage = true,
        originPageId = "p_aarav-verma",
        originPageTitle = "Aarav Verma",
        likes = 948,
        dislikes = 71,
        totalVotes = 1019,
        score = 877,
        spawnedPages = 0,
        createdAt = "2026-12-24T13:10:00.000Z",
        updatedAt = "2026-12-27T09:00:00.000Z",
    ),
    VotePage(
        id = "p_kabir-malhotra",
        title = "Kabir Malhotra",
        handle = "kabir-malhotra",
        age = 30,
        city = "Jubilee Hills, Hyderabad",
        hometown = "Pune, Maharashtra",
        jobRole = "Senior Urban Architect",
        company = "Studio Deccan",
        photoKey = "profile_kabir",
        verified = true,
        description = "Walkable streets, green rooftops aur smart public spaces design karta hoon.",
        category = "Architecture",
        avatarColor = "cobalt",
        ownerId = "system_seed",
        ownerName = "Kabir Malhotra",
        isPublic = true,
        isAutoVoterPage = false,
        originPageId = "",
        originPageTitle = "",
        likes = 534,
        dislikes = 198,
        totalVotes = 732,
        score = 336,
        spawnedPages = 0,
        createdAt = "2026-12-25T10:00:00.000Z",
        updatedAt = "2026-12-27T08:40:00.000Z",
    ),
    VotePage(
        id = "u_seed_priya",
        title = "Priya Das",
        handle = "priya-das",
        age = 25,
        city = "Park Street, Kolkata",
        hometown = "Shillong, Meghalaya",
        jobRole = "Documentary Photographer",
        company = "Independent Creator",
        photoKey = "profile_priya",
        verified = true,
        description = "Meera ke profile pe vote dalte hi mera yeh page auto-ban gaya!",
        category = "Auto-Voter",
        avatarColor = "rose",
        ownerId = "system_seed",
        ownerName = "Priya Das",
        isPublic = true,
        isAutoVoterPage = true,
        originPageId = "p_meera-nair",
        originPageTitle = "Meera Nair",
        likes = 763,
        dislikes = 89,
        totalVotes = 852,
        score = 674,
        spawnedPages = 0,
        createdAt = "2026-12-26T12:20:00.000Z",
        updatedAt = "2026-12-27T09:15:00.000Z",
    ),
)

data class SabkaVoteUiState(
    val user: FirebaseUser? = null,
    val viewMode: AppViewMode = AppViewMode.FEED,
    val pages: List<VotePage> = PREVIEW_SEED,
    val stats: PlatformStats = PlatformStats(
        totalPages = PREVIEW_SEED.size,
        autoVoterPages = PREVIEW_SEED.count { it.isAutoVoterPage },
        totalVotes = PREVIEW_SEED.sumOf { it.totalVotes },
        totalLikes = PREVIEW_SEED.sumOf { it.likes },
        totalDislikes = PREVIEW_SEED.sumOf { it.dislikes },
    ),
    val myVotes: Map<String, Int> = emptyMap(),
    val myVoterPage: VotePage? = null,
    val deckIndex: Int = 0,
    val loading: Boolean = false,
    val refreshing: Boolean = false,
    val error: String? = null,
    val votingIds: Set<String> = emptySet(),
    val selectedTab: PageFilterTab = PageFilterTab.ALL,
    val selectedSort: PageSortOption = PageSortOption.TRENDING,
    val searchQuery: String = "",
    val detailPageId: String? = null,
    val detailSpawnedPages: List<VotePage> = emptyList(),
    val detailLoading: Boolean = false,
    val showCreateDialog: Boolean = false,
    val editingPage: VotePage? = null,
    val formSubmitting: Boolean = false,
    val formError: String? = null,
    val celebrationPage: VotePage? = null,
    val snackbarMessage: String? = null,
) {
    val filteredPages: List<VotePage>
        get() {
            val q = searchQuery.trim().lowercase()
            val uid = user?.uid
            return pages.filter { p ->
                when (selectedTab) {
                    PageFilterTab.ALL -> true
                    PageFilterTab.CREATOR -> !p.isAutoVoterPage
                    PageFilterTab.AUTO_VOTER -> p.isAutoVoterPage
                    PageFilterTab.MINE -> uid != null && p.ownerId == uid
                } && (
                    q.isEmpty() ||
                        p.title.lowercase().contains(q) ||
                        p.handle.lowercase().contains(q) ||
                        p.city.lowercase().contains(q) ||
                        p.jobRole.lowercase().contains(q) ||
                        p.company.lowercase().contains(q)
                )
            }.sortedWith(
                when (selectedSort) {
                    PageSortOption.MOST_VOTED -> compareByDescending { it.totalVotes }
                    PageSortOption.NEWEST -> compareByDescending { it.createdAt }
                    PageSortOption.CONTROVERSIAL -> compareByDescending {
                        it.totalVotes.toDouble() / (1.0 + abs(it.likes - it.dislikes))
                    }
                    PageSortOption.TRENDING -> compareByDescending<VotePage> { it.score }
                        .thenByDescending { it.totalVotes }
                }
            )
        }

    val currentDeckCard: VotePage?
        get() {
            val list = pages
            if (list.isEmpty()) return null
            return list[deckIndex.coerceIn(0, list.lastIndex)]
        }

    val nextDeckCard: VotePage?
        get() {
            val list = pages
            if (list.size < 2) return null
            return list[(deckIndex + 1) % list.size]
        }

    val myPagesCount: Int
        get() = user?.uid?.let { uid -> pages.count { it.ownerId == uid } } ?: 0
}

class SabkaVoteViewModel(
    val repository: SabkaVoteRepository = SabkaVoteRepository(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
) : ViewModel() {

    private val _state = MutableStateFlow(SabkaVoteUiState(user = auth.currentUser))
    val state: StateFlow<SabkaVoteUiState> = _state.asStateFlow()

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val nextUser = firebaseAuth.currentUser
        _state.update { it.copy(user = nextUser) }
        if (nextUser != null) loadMyState() else _state.update { it.copy(myVotes = emptyMap(), myVoterPage = null) }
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
            _state.update { it.copy(refreshing = true, error = null) }
            try {
                val pages = repository.fetchPages()
                val stats = repository.fetchStats()
                if (pages.isNotEmpty()) {
                    val uid = auth.currentUser?.uid
                    val myVoter = uid?.let { u -> pages.firstOrNull { it.id == "u_$u" } }
                    _state.update {
                        it.copy(
                            pages = pages,
                            stats = stats,
                            myVoterPage = myVoter ?: it.myVoterPage,
                            deckIndex = it.deckIndex.coerceIn(0, pages.lastIndex),
                            refreshing = false,
                        )
                    }
                } else {
                    _state.update { it.copy(refreshing = false) }
                }
                if (auth.currentUser != null) loadMyState()
            } catch (_: Exception) {
                // Keep rich concept-proof cards visible offline / during cold starts
                _state.update { it.copy(refreshing = false) }
            }
        }
    }

    private fun loadMyState() {
        viewModelScope.launch {
            val token = getIdToken() ?: return@launch
            try {
                val me = repository.fetchMyState(token)
                _state.update {
                    it.copy(myVotes = me.votes, myVoterPage = me.myVoterPage ?: it.myVoterPage)
                }
            } catch (_: Exception) {
                // Non-fatal
            }
        }
    }

    fun setViewMode(mode: AppViewMode) = _state.update { it.copy(viewMode = mode) }
    fun selectTab(tab: PageFilterTab) = _state.update { it.copy(selectedTab = tab) }
    fun selectSort(sort: PageSortOption) = _state.update { it.copy(selectedSort = sort) }
    fun updateSearch(query: String) = _state.update { it.copy(searchQuery = query) }
    fun clearSnackbar() = _state.update { it.copy(snackbarMessage = null) }
    fun showMessage(msg: String) = _state.update { it.copy(snackbarMessage = msg) }
    fun dismissCelebration() = _state.update { it.copy(celebrationPage = null) }

    fun jumpToCardInDeck(pageId: String) {
        _state.update { st ->
            val idx = st.pages.indexOfFirst { it.id == pageId }
            if (idx >= 0) st.copy(deckIndex = idx, viewMode = AppViewMode.FEED, detailPageId = null)
            else st.copy(viewMode = AppViewMode.FEED, detailPageId = null)
        }
    }

    fun rewindCard() {
        _state.update { st ->
            if (st.pages.isEmpty()) st
            else st.copy(deckIndex = (st.deckIndex - 1 + st.pages.size) % st.pages.size)
        }
    }

    fun advanceDeck() {
        _state.update { st ->
            if (st.pages.isEmpty()) st
            else st.copy(deckIndex = (st.deckIndex + 1) % st.pages.size)
        }
    }

    fun openDetail(pageId: String) {
        _state.update {
            it.copy(
                detailPageId = pageId,
                detailLoading = true,
                detailSpawnedPages = it.pages.filter { p -> p.originPageId == pageId },
            )
        }
        viewModelScope.launch {
            try {
                val detail = repository.fetchPageDetail(pageId)
                _state.update { st ->
                    val merged = st.pages.map { p -> if (p.id == detail.page.id) detail.page else p }
                    st.copy(
                        pages = merged,
                        detailSpawnedPages = detail.spawnedPagesList,
                        detailLoading = false,
                    )
                }
            } catch (_: Exception) {
                _state.update { it.copy(detailLoading = false) }
            }
        }
    }

    fun closeDetail() = _state.update { it.copy(detailPageId = null, detailSpawnedPages = emptyList()) }

    fun openCreateDialog(pageToEdit: VotePage? = null) {
        _state.update {
            it.copy(
                showCreateDialog = true,
                editingPage = pageToEdit,
                formError = null,
                detailPageId = null,
            )
        }
    }

    fun closeCreateDialog() = _state.update {
        it.copy(showCreateDialog = false, editingPage = null, formError = null)
    }

    // Immediate optimistic swipe/vote with live counts + automatic voter page proof
    fun voteAndAdvance(
        page: VotePage,
        targetValue: Int,
        advanceDeckAfter: Boolean,
        onNeedSignIn: () -> Unit,
    ) {
        val currentVote = _state.value.myVotes[page.id] ?: 0
        val nextValue = if (currentVote == targetValue && !advanceDeckAfter) 0 else targetValue

        // Instant tactile local count update so the concept proof ALWAYS feels silky & responsive
        _state.update { st ->
            var likesDelta = 0
            var dislikesDelta = 0
            if (currentVote == 1) likesDelta -= 1
            if (currentVote == -1) dislikesDelta -= 1
            if (nextValue == 1) likesDelta += 1
            if (nextValue == -1) dislikesDelta += 1

            val updatedPages = st.pages.map { p ->
                if (p.id == page.id) {
                    val nl = (p.likes + likesDelta).coerceAtLeast(0)
                    val nd = (p.dislikes + dislikesDelta).coerceAtLeast(0)
                    p.copy(likes = nl, dislikes = nd, totalVotes = nl + nd, score = nl - nd)
                } else p
            }
            val nextVotes = st.myVotes.toMutableMap()
            if (nextValue == 0) nextVotes.remove(page.id) else nextVotes[page.id] = nextValue
            val nextIdx = if (advanceDeckAfter && updatedPages.isNotEmpty()) {
                (st.deckIndex + 1) % updatedPages.size
            } else st.deckIndex

            val nextStats = st.stats.copy(
                totalLikes = (st.stats.totalLikes + likesDelta).coerceAtLeast(0),
                totalDislikes = (st.stats.totalDislikes + dislikesDelta).coerceAtLeast(0),
                totalVotes = (st.stats.totalVotes + likesDelta + dislikesDelta).coerceAtLeast(0),
            )
            st.copy(
                pages = updatedPages,
                myVotes = nextVotes,
                stats = nextStats,
                deckIndex = nextIdx,
            )
        }

        // Sync with live Firestore backend when signed in (auto-creates server-persisted voter page!)
        val activeUser = auth.currentUser
        if (activeUser == null) {
            _state.update {
                it.copy(
                    snackbarMessage = if (nextValue == 1) {
                        "Pasand! (${page.title}) · Sign in karo apna auto-page save karne ke liye"
                    } else {
                        "Na Pasand (${page.title}) · Sign in karo apna auto-page save karne ke liye"
                    }
                )
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(votingIds = it.votingIds + page.id) }
            try {
                val token = getIdToken() ?: return@launch
                val res = repository.castVote(page.id, nextValue, token)
                _state.update { st ->
                    val updatedList = st.pages.toMutableList()
                    val idx = updatedList.indexOfFirst { it.id == res.page.id }
                    if (idx >= 0) updatedList[idx] = res.page
                    if (res.autoPageCreated && res.myVoterPage != null) {
                        if (updatedList.none { it.id == res.myVoterPage.id }) {
                            updatedList.add(0, res.myVoterPage)
                        }
                    }
                    val nextVotes = st.myVotes.toMutableMap()
                    if (res.vote == 0) nextVotes.remove(page.id) else nextVotes[page.id] = res.vote
                    st.copy(
                        pages = updatedList,
                        myVotes = nextVotes,
                        myVoterPage = res.myVoterPage ?: st.myVoterPage,
                        stats = res.stats ?: st.stats,
                        celebrationPage = if (res.autoPageCreated) res.myVoterPage else st.celebrationPage,
                    )
                }
            } catch (_: Exception) {
                // Keep smooth optimistic state visible
            } finally {
                _state.update { it.copy(votingIds = it.votingIds - page.id) }
            }
        }
    }

    fun submitPage(
        title: String,
        handle: String,
        ageText: String,
        city: String,
        hometown: String,
        jobRole: String,
        company: String,
        photoKey: String,
        description: String,
        category: String,
        avatarColor: String,
        onNeedSignIn: () -> Unit,
    ) {
        val editing = _state.value.editingPage
        val cleanTitle = title.trim()
        val cleanHandle = handle.trim().lowercase().removePrefix("@")
        val age = ageText.toIntOrNull()?.takeIf { it in 13..110 } ?: 0
        if (cleanTitle.length < 2) {
            _state.update { it.copy(formError = "Naam kam se kam 2 characters ka hona chahiye.") }
            return
        }
        if (editing == null && !Regex("^[a-z0-9][a-z0-9_-]{1,47}$").matches(cleanHandle)) {
            _state.update { it.copy(formError = "Handle sirf lowercase letters, numbers, - aur _ use kare.") }
            return
        }
        if (auth.currentUser == null) {
            onNeedSignIn()
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(formSubmitting = true, formError = null) }
            try {
                val token = getIdToken() ?: throw IllegalStateException("Pehle Google se sign in karo.")
                val saved = if (editing != null) {
                    repository.updatePage(
                        pageId = editing.id,
                        title = cleanTitle,
                        age = age,
                        city = city.trim(),
                        hometown = hometown.trim(),
                        jobRole = jobRole.trim(),
                        company = company.trim(),
                        photoKey = photoKey,
                        description = description.trim(),
                        category = if (editing.isAutoVoterPage) "Auto-Voter" else category,
                        avatarColor = avatarColor,
                        idToken = token,
                    )
                } else {
                    repository.createPage(
                        title = cleanTitle,
                        handle = cleanHandle,
                        age = age,
                        city = city.trim(),
                        hometown = hometown.trim(),
                        jobRole = jobRole.trim(),
                        company = company.trim(),
                        photoKey = photoKey,
                        description = description.trim(),
                        category = category,
                        avatarColor = avatarColor,
                        idToken = token,
                    )
                }
                _state.update { st ->
                    val nextList = st.pages.toMutableList()
                    val idx = nextList.indexOfFirst { it.id == saved.id }
                    if (idx >= 0) nextList[idx] = saved else nextList.add(0, saved)
                    st.copy(
                        pages = nextList,
                        deckIndex = 0,
                        viewMode = AppViewMode.FEED,
                        showCreateDialog = false,
                        editingPage = null,
                        formSubmitting = false,
                        myVoterPage = if (saved.id == st.myVoterPage?.id) saved else st.myVoterPage,
                        snackbarMessage = if (editing != null) "Pehchaan update ho gayi!" else "@${saved.handle} deck me live ho gaya!",
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(formSubmitting = false, formError = e.message ?: "Save karne me dikkat aayi.")
                }
            }
        }
    }

    fun deletePage(pageId: String) {
        viewModelScope.launch {
            try {
                val token = getIdToken() ?: throw IllegalStateException("Sign in required.")
                repository.deletePage(pageId, token)
                _state.update { st ->
                    val next = st.pages.filterNot { it.id == pageId }
                    st.copy(
                        pages = next,
                        deckIndex = if (next.isEmpty()) 0 else st.deckIndex.coerceIn(0, next.lastIndex),
                        detailPageId = null,
                        myVoterPage = if (st.myVoterPage?.id == pageId) null else st.myVoterPage,
                        snackbarMessage = "Page delete ho gaya.",
                    )
                }
            } catch (e: Exception) {
                showMessage(e.message ?: "Delete nahi hua.")
            }
        }
    }

    fun signOut() {
        auth.signOut()
        showMessage("Sign out ho gaye.")
    }

    private suspend fun getIdToken(): String? = try {
        auth.currentUser?.getIdToken(false)?.await()?.token
    } catch (_: Exception) {
        null
    }
}

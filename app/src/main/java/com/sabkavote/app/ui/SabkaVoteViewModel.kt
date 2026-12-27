package com.sabkavote.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.sabkavote.app.data.MeStateResponse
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

data class SabkaVoteUiState(
    val user: FirebaseUser? = null,
    val pages: List<VotePage> = emptyList(),
    val stats: PlatformStats = PlatformStats(),
    val myVotes: Map<String, Int> = emptyMap(),
    val myVoterPage: VotePage? = null,
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val error: String? = null,
    val votingIds: Set<String> = emptySet(),
    val selectedTab: PageFilterTab = PageFilterTab.ALL,
    val selectedCategory: String = "All",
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
                } && (selectedCategory == "All" || p.category == selectedCategory) && (
                    q.isEmpty() ||
                        p.title.lowercase().contains(q) ||
                        p.handle.lowercase().contains(q) ||
                        p.description.lowercase().contains(q)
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
        if (nextUser != null) {
            loadMyState()
        } else {
            _state.update { it.copy(myVotes = emptyMap(), myVoterPage = null) }
        }
    }

    init {
        auth.addAuthStateListener(authListener)
        refreshFeed(isInitial = true)
    }

    override fun onCleared() {
        auth.removeAuthStateListener(authListener)
        super.onCleared()
    }

    fun refreshFeed(isInitial: Boolean = false) {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    loading = isInitial && it.pages.isEmpty(),
                    refreshing = !isInitial,
                    error = null,
                )
            }
            try {
                val pages = repository.fetchPages()
                val stats = repository.fetchStats()
                val uid = auth.currentUser?.uid
                val myVoter = uid?.let { u -> pages.firstOrNull { it.id == "u_$u" } }
                _state.update {
                    it.copy(
                        pages = pages,
                        stats = stats,
                        myVoterPage = myVoter ?: it.myVoterPage,
                        loading = false,
                        refreshing = false,
                        error = null,
                    )
                }
                if (auth.currentUser != null) {
                    loadMyState()
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        loading = false,
                        refreshing = false,
                        error = e.message ?: "Pages load nahi hue. Retry karo.",
                    )
                }
            }
        }
    }

    fun loadMyState() {
        viewModelScope.launch {
            val token = getIdToken() ?: return@launch
            try {
                val me: MeStateResponse = repository.fetchMyState(token)
                _state.update {
                    it.copy(
                        myVotes = me.votes,
                        myVoterPage = me.myVoterPage ?: it.myVoterPage,
                    )
                }
            } catch (_: Exception) {
                // Non-fatal: feed remains visible
            }
        }
    }

    fun selectTab(tab: PageFilterTab) = _state.update { it.copy(selectedTab = tab) }
    fun selectCategory(category: String) = _state.update { it.copy(selectedCategory = category) }
    fun selectSort(sort: PageSortOption) = _state.update { it.copy(selectedSort = sort) }
    fun updateSearch(query: String) = _state.update { it.copy(searchQuery = query) }
    fun clearSnackbar() = _state.update { it.copy(snackbarMessage = null) }
    fun showMessage(msg: String) = _state.update { it.copy(snackbarMessage = msg) }
    fun dismissCelebration() = _state.update { it.copy(celebrationPage = null) }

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
        if (auth.currentUser == null) {
            showMessage("Page banane ke liye pehle Sign in with Google karo.")
            return
        }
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

    fun voteOnPage(page: VotePage, targetValue: Int, onNeedSignIn: () -> Unit) {
        if (auth.currentUser == null) {
            onNeedSignIn()
            return
        }
        val currentVote = _state.value.myVotes[page.id] ?: 0
        val nextValue = if (currentVote == targetValue) 0 else targetValue

        viewModelScope.launch {
            _state.update { it.copy(votingIds = it.votingIds + page.id) }
            try {
                val token = getIdToken() ?: throw IllegalStateException("Session expired. Dobara sign in karo.")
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
                        snackbarMessage = when {
                            res.autoPageCreated && res.myVoterPage != null ->
                                "Aapka apna page @${res.myVoterPage.handle} auto-ban gaya!"
                            res.vote == 1 -> "Pasand vote diya: \"${page.title}\""
                            res.vote == -1 -> "Na Pasand vote diya: \"${page.title}\""
                            else -> "Vote hata diya: \"${page.title}\""
                        },
                    )
                }
            } catch (e: Exception) {
                showMessage(e.message ?: "Vote save nahi hua.")
            } finally {
                _state.update { it.copy(votingIds = it.votingIds - page.id) }
            }
        }
    }

    fun submitPage(
        title: String,
        handle: String,
        description: String,
        category: String,
        avatarColor: String,
    ) {
        val editing = _state.value.editingPage
        val cleanTitle = title.trim()
        val cleanHandle = handle.trim().lowercase().removePrefix("@")
        if (cleanTitle.length < 2) {
            _state.update { it.copy(formError = "Title kam se kam 2 characters ka hona chahiye.") }
            return
        }
        if (editing == null && !Regex("^[a-z0-9][a-z0-9_-]{1,47}$").matches(cleanHandle)) {
            _state.update {
                it.copy(formError = "Handle sirf lowercase letters, numbers, - aur _ use kare.")
            }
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
                        description = description.trim(),
                        category = if (editing.isAutoVoterPage) "Auto-Voter" else category,
                        avatarColor = avatarColor,
                        idToken = token,
                    )
                } else {
                    repository.createPage(
                        title = cleanTitle,
                        handle = cleanHandle,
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
                        showCreateDialog = false,
                        editingPage = null,
                        formSubmitting = false,
                        myVoterPage = if (saved.id == st.myVoterPage?.id) saved else st.myVoterPage,
                        detailPageId = if (editing == null) saved.id else st.detailPageId,
                        snackbarMessage = if (editing != null) {
                            "\"${saved.title}\" update ho gaya!"
                        } else {
                            "\"${saved.title}\" (@${saved.handle}) live ho gaya!"
                        },
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        formSubmitting = false,
                        formError = e.message ?: "Save karne me dikkat aayi.",
                    )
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
                    st.copy(
                        pages = st.pages.filterNot { it.id == pageId },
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

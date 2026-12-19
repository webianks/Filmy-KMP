package com.webianks.filmy.feature.details.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.webianks.filmy.core.domain.library.LibraryRepository
import com.webianks.filmy.core.domain.lists.UserListsRepository
import com.webianks.filmy.core.domain.session.SessionRepository
import com.webianks.filmy.core.domain.sync.AccountSyncRepository
import com.webianks.filmy.core.model.MediaDetails
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.model.UserList
import com.webianks.filmy.feature.details.domain.DetailsRepository
import com.webianks.filmy.feature.details.domain.RatingsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// A movie's or show's page, and its reviews page. The title and what the user saved about it
// show first; everything else fills in as it arrives.
class MediaDetailsViewModel(
    private val id: Int,
    private val type: MediaType,
    private val details: DetailsRepository,
    private val ratings: RatingsRepository,
    private val library: LibraryRepository,
    private val sync: AccountSyncRepository,
    private val session: SessionRepository,
    private val lists: UserListsRepository,
) : ViewModel() {

    private val parts = MutableStateFlow(DetailsParts())

    // Membership by list id, for the lists loaded so far.
    private val _listMembership = MutableStateFlow<Map<Int, Boolean>>(emptyMap())
    val listMembership: StateFlow<Map<Int, Boolean>> = _listMembership.asStateFlow()

    val uiState: StateFlow<DetailsUiState?> = combine(
        parts,
        library.observeItem(id, type),
        _listMembership.map { membership -> membership.values.any { it } },
    ) { parts, saved, isInList -> buildDetailsUiState(type, parts, saved, isInList) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // True when TMDB couldn't be reached and nothing is saved to show instead.
    private val _isError = MutableStateFlow(false)
    val isError: StateFlow<Boolean> = _isError.asStateFlow()

    private val _collectionChanges = Channel<CollectionChange>(Channel.BUFFERED)
    val collectionChanges: Flow<CollectionChange> = _collectionChanges.receiveAsFlow()

    val isLoggedIn: StateFlow<Boolean> = session.isLoggedIn
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val canManageLists: StateFlow<Boolean> = session.canManageLists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private val _userLists = MutableStateFlow<List<UserList>>(emptyList())
    val userLists: StateFlow<List<UserList>> = _userLists.asStateFlow()

    private val _userListsLoading = MutableStateFlow(false)
    val userListsLoading: StateFlow<Boolean> = _userListsLoading.asStateFlow()

    // Lists with a change on its way to TMDB, whose toggles wait for it.
    private val _pendingListIds = MutableStateFlow<Set<Int>>(emptySet())
    val pendingListIds: StateFlow<Set<Int>> = _pendingListIds.asStateFlow()

    private var ratingsRequestedFor: String? = null

    init {
        load()
    }

    fun load() {
        _isError.value = false
        viewModelScope.launch { loadTitle() }
        optional { parts.update { it.copy(credits = details.credits(id, type)) } }
        optional { parts.update { it.copy(similar = details.similar(id, type)) } }
        optional { parts.update { it.copy(recommendations = details.recommendations(id, type)) } }
        optional { parts.update { it.copy(reviews = details.reviews(id, type)) } }
        optional { parts.update { it.copy(watchProviders = details.watchProviders(id, type)) } }
        optional { parts.update { it.copy(certification = details.certification(id, type)) } }
        optional { parts.update { it.copy(keywords = details.keywords(id, type)) } }
        optional { parts.update { it.copy(images = details.images(id, type)) } }
        optional {
            val externalIds = details.externalIds(id, type)
            parts.update { it.copy(externalIds = externalIds) }
            externalIds.imdbId?.let { loadRatings(it) }
        }
    }

    // A saved title is refreshed with what TMDB has now, keeping what the user set.
    private suspend fun loadTitle() {
        val loaded = attempt {
            when (type) {
                MediaType.MOVIE -> {
                    val movie = details.movie(id)
                    parts.update { it.copy(movie = movie) }
                    movie.imdbId?.let { loadRatings(it) }
                }
                MediaType.TV -> {
                    val show = details.show(id)
                    parts.update { it.copy(show = show) }
                }
            }
        }
        val saved = library.getItem(id, type)
        if (loaded == null) {
            if (saved == null) _isError.value = true
        } else if (saved != null) {
            parts.value.libraryItem(type, saved)?.let { library.save(it) }
        }
    }

    private fun loadRatings(imdbId: String) {
        if (ratingsRequestedFor == imdbId) return
        ratingsRequestedFor = imdbId
        optional { parts.update { it.copy(ratings = ratings.ratings(imdbId)) } }
    }

    // A part that fails leaves its section out, as androidApp did.
    private fun optional(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    fun toggleWatched() = toggle(LibraryCollection.WATCHED)

    fun toggleWatchlist() = toggle(LibraryCollection.WATCHLIST)

    // Saved at once, and undone if TMDB doesn't take it.
    private fun toggle(collection: LibraryCollection) {
        viewModelScope.launch {
            val previous = library.getItem(id, type)
            val current = parts.value.libraryItem(type, previous) ?: return@launch
            val updated = when (collection) {
                LibraryCollection.WATCHED -> current.copy(watched = !current.watched)
                LibraryCollection.WATCHLIST -> current.copy(watchlist = !current.watchlist)
            }
            val added = if (collection == LibraryCollection.WATCHED) updated.watched else updated.watchlist
            library.save(updated)
            _collectionChanges.send(CollectionChange(collection, added))
            if (!sync.pushItemState(updated, previous)) {
                restore(previous)
                _collectionChanges.send(CollectionChange(collection, !added))
            }
        }
    }

    // Null clears the user's rating.
    fun rate(rating: Float?) {
        viewModelScope.launch {
            val previous = library.getItem(id, type)
            val current = parts.value.libraryItem(type, previous) ?: return@launch
            val updated = current.copy(userRating = rating)
            library.save(updated)
            if (!sync.pushRating(updated)) restore(previous)
        }
    }

    private suspend fun restore(previous: MediaDetails?) {
        if (previous != null) library.save(previous) else library.delete(id, type)
    }

    fun loadUserLists() {
        viewModelScope.launch {
            if (!session.canManageLists.first()) return@launch
            _userListsLoading.value = _userLists.value.isEmpty()
            val loaded = attempt { lists.getLists().items }
            _userListsLoading.value = false
            loaded ?: return@launch
            _userLists.value = loaded
            val listIds = loaded.map { it.id }.toSet()
            _listMembership.update { known -> known.filterKeys { it in listIds } }
            coroutineScope {
                loaded.forEach { list ->
                    launch {
                        val isMember = attempt { lists.isInList(list.id, id, type) } ?: false
                        _listMembership.update { it + (list.id to isMember) }
                    }
                }
            }
        }
    }

    // Shown at once, and undone if TMDB doesn't take it.
    fun toggleListMembership(listId: Int) {
        if (listId in _pendingListIds.value) return
        val currentlyIn = _listMembership.value[listId] == true
        _pendingListIds.update { it + listId }
        setMembership(listId, isMember = !currentlyIn)
        viewModelScope.launch {
            val changed = session.canManageLists.first() && attempt {
                if (currentlyIn) lists.removeFromList(listId, id, type) else lists.addToList(listId, id, type)
            } == true
            if (!changed) setMembership(listId, isMember = currentlyIn)
            _pendingListIds.update { it - listId }
        }
    }

    // Makes a list and adds this title to it.
    fun createList(name: String) {
        viewModelScope.launch {
            if (!session.canManageLists.first()) return@launch
            val created = attempt { lists.createList(name) } ?: return@launch
            _pendingListIds.update { it + created.id }
            _userLists.update { it + created.copy(itemCount = 0) }
            _listMembership.update { it + (created.id to false) }
            if (attempt { lists.addToList(created.id, id, type) } == true) setMembership(created.id, isMember = true)
            _pendingListIds.update { it - created.id }
        }
    }

    private fun setMembership(listId: Int, isMember: Boolean) {
        val wasMember = _listMembership.value[listId] == true
        _listMembership.update { it + (listId to isMember) }
        if (wasMember == isMember) return
        val delta = if (isMember) 1 else -1
        _userLists.update { current ->
            current.map { if (it.id == listId) it.copy(itemCount = (it.itemCount + delta).coerceAtLeast(0)) else it }
        }
    }
}

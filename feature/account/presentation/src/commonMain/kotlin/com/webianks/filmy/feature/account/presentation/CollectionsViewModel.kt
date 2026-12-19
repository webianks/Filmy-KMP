package com.webianks.filmy.feature.account.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.webianks.filmy.core.domain.library.LibraryRepository
import com.webianks.filmy.core.domain.sync.AccountSyncRepository
import com.webianks.filmy.core.model.MediaDetails
import com.webianks.filmy.feature.account.domain.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// What the user has watched and wants to watch.
class CollectionsViewModel(
    private val library: LibraryRepository,
    private val sync: AccountSyncRepository,
    auth: AuthRepository,
) : ViewModel() {

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    val watched: StateFlow<List<MediaDetails>> = library.observeWatched()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val watchlist: StateFlow<List<MediaDetails>> = library.observeWatchlist()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Whenever someone signs in, wherever they did it. The profile is saved after the session.
    init {
        viewModelScope.launch {
            auth.profile.map { it?.id }.distinctUntilChanged().filterNotNull().collect {
                _isSyncing.value = true
                sync.syncIfNeeded()
                _isSyncing.value = false
            }
        }
    }

    fun removeWatched(item: MediaDetails) = update(item, item.copy(watched = false))

    fun removeWatchlist(item: MediaDetails) = update(item, item.copy(watchlist = false))

    // Saved at once, and put back if TMDB doesn't take it.
    private fun update(previous: MediaDetails, updated: MediaDetails) {
        viewModelScope.launch {
            library.save(updated)
            if (!sync.pushItemState(updated, previous = previous)) library.save(previous)
        }
    }
}

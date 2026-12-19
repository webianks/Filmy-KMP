package com.webianks.filmy.feature.browse.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.webianks.filmy.core.domain.library.LibraryRepository
import com.webianks.filmy.core.domain.sync.AccountSyncRepository
import com.webianks.filmy.core.ui.component.QuickActionState
import com.webianks.filmy.feature.browse.domain.BrowseRepository
import com.webianks.filmy.feature.browse.domain.MovieCategory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalCoroutinesApi::class)
class MoviesViewModel(
    private val browse: BrowseRepository,
    library: LibraryRepository,
    sync: AccountSyncRepository,
) : ViewModel() {

    private val quickActions = QuickActions(library, sync, viewModelScope)

    private val _selectedCategory = MutableStateFlow(MovieCategory.TRENDING)
    val selectedCategory: StateFlow<MovieCategory> = _selectedCategory.asStateFlow()

    val movies: Flow<PagingData<MediaPreview>> = combine(_selectedCategory, browse.contentLocale) { category, _ -> category }
        .flatMapLatest { category -> browse.movies(category) }
        .map { page -> page.map { it.toPreview() } }
        .cachedIn(viewModelScope)

    fun onCategorySelected(category: MovieCategory) {
        _selectedCategory.value = category
    }

    fun onScreenStarted() = browse.refreshLocale()

    suspend fun quickActionState(item: MediaPreview): QuickActionState = quickActions.state(item)

    fun toggleWatchlist(item: MediaPreview) = quickActions.toggleWatchlist(item)

    fun toggleWatched(item: MediaPreview) = quickActions.toggleWatched(item)
}

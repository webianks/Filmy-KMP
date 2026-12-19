package com.webianks.filmy.feature.browse.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.webianks.filmy.core.domain.crash_reporting.reportNonFatal
import com.webianks.filmy.core.model.Genre
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.feature.browse.domain.BrowseRepository
import com.webianks.filmy.feature.browse.domain.DiscoverFilters
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// Discover for movies or shows, optionally starting from a keyword picked on a details page.
@OptIn(ExperimentalCoroutinesApi::class)
class DiscoverViewModel(
    val type: MediaType,
    keywordId: Int?,
    keywordName: String?,
    private val browse: BrowseRepository,
) : ViewModel() {

    private val _filters = MutableStateFlow(
        if (keywordId != null && keywordName != null) {
            DiscoverFilters(keywordId = keywordId, keywordName = keywordName)
        } else {
            DiscoverFilters()
        },
    )
    val filters: StateFlow<DiscoverFilters> = _filters.asStateFlow()

    private val _genres = MutableStateFlow<List<Genre>>(emptyList())
    val genres: StateFlow<List<Genre>> = _genres.asStateFlow()

    val results: Flow<PagingData<MediaPreview>> = _filters
        .flatMapLatest { filters -> browse.discover(type, filters) }
        .map { page -> page.map { it.toPreview() } }
        .cachedIn(viewModelScope)

    init {
        viewModelScope.launch {
            try {
                _genres.value = browse.genres(type)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.reportNonFatal()
            }
        }
    }

    fun applyFilters(filters: DiscoverFilters) {
        _filters.value = filters
    }
}

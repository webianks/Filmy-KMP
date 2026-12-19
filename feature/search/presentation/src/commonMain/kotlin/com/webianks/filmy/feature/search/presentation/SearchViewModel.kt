package com.webianks.filmy.feature.search.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.webianks.filmy.core.ui.toUserMessage
import com.webianks.filmy.feature.search.domain.RecentSearchesRepository
import com.webianks.filmy.feature.search.domain.SearchRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val searchRepository: SearchRepository,
    private val recentSearchesRepository: RecentSearchesRepository,
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val recentSearches: StateFlow<List<String>> = recentSearchesRepository.recentSearches
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val uiState: StateFlow<SearchScreenState> = _searchQuery
        .debounce(300)
        .distinctUntilChanged()
        .flatMapLatest { query -> if (query.isBlank()) flowOf(SearchScreenState.Idle) else search(query) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SearchScreenState.Idle)

    private fun search(query: String): Flow<SearchScreenState> = flow {
        emit(SearchScreenState.Loading)
        val result = try {
            SearchScreenState.Success(searchRepository.search(query).map { it.toPreview() })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            SearchScreenState.Error(e.toUserMessage())
        }
        emit(result)
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun commitSearch(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch { recentSearchesRepository.add(query) }
    }

    fun removeRecentSearch(query: String) {
        viewModelScope.launch { recentSearchesRepository.remove(query) }
    }

    fun clearRecentSearches() {
        viewModelScope.launch { recentSearchesRepository.clear() }
    }
}

package com.webianks.filmy.feature.details.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.feature.details.domain.DetailsRepository
import com.webianks.filmy.feature.details.domain.RatingsRepository
import com.webianks.filmy.feature.details.domain.SeasonDetails
import com.webianks.filmy.feature.details.domain.WatchProviders
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SeasonViewModel(
    private val showId: Int,
    private val seasonNumber: Int,
    private val details: DetailsRepository,
    private val ratings: RatingsRepository,
) : ViewModel() {

    private val _season = MutableStateFlow<SeasonDetails?>(null)
    val season: StateFlow<SeasonDetails?> = _season.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // IMDb ratings by episode number, for the episodes that have one.
    private val _episodeRatings = MutableStateFlow<Map<Int, String>>(emptyMap())
    val episodeRatings: StateFlow<Map<Int, String>> = _episodeRatings.asStateFlow()

    private val _watchProviders = MutableStateFlow<WatchProviders?>(null)
    val watchProviders: StateFlow<WatchProviders?> = _watchProviders.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _isLoading.value = true
            attempt { details.season(showId, seasonNumber) }?.let { _season.value = it }
            _isLoading.value = false
        }
        viewModelScope.launch {
            val imdbId = attempt { details.externalIds(showId, MediaType.TV).imdbId } ?: return@launch
            attempt { ratings.episodeRatings(imdbId, seasonNumber) }?.let { _episodeRatings.value = it }
        }
        viewModelScope.launch {
            _watchProviders.value = attempt { details.watchProviders(showId, MediaType.TV) }
        }
    }
}

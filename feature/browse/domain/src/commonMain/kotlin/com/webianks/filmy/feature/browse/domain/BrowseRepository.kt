package com.webianks.filmy.feature.browse.domain

import androidx.paging.PagingData
import com.webianks.filmy.core.model.Genre
import com.webianks.filmy.core.model.MediaType
import kotlinx.coroutines.flow.Flow

interface BrowseRepository {
    fun movies(category: MovieCategory): Flow<PagingData<MediaSummary>>

    fun shows(category: ShowCategory): Flow<PagingData<MediaSummary>>

    fun discover(type: MediaType, filters: DiscoverFilters): Flow<PagingData<MediaSummary>>

    // Throws DataException.
    suspend fun genres(type: MediaType): List<Genre>

    // The region and language lists are fetched in; emits again when either changes.
    val contentLocale: Flow<String>

    // Reads the app's language again. Nothing announces a language change, so screens call
    // this when they start, as a change restarts them.
    fun refreshLocale()
}

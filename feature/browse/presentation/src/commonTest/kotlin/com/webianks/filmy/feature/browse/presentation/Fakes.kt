package com.webianks.filmy.feature.browse.presentation

import androidx.paging.PagingData
import com.webianks.filmy.core.domain.error.DataError
import com.webianks.filmy.core.domain.error.DataException
import com.webianks.filmy.core.domain.library.LibraryRepository
import com.webianks.filmy.core.domain.sync.AccountSyncRepository
import com.webianks.filmy.core.model.Genre
import com.webianks.filmy.core.model.MediaDetails
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.feature.browse.domain.BrowseRepository
import com.webianks.filmy.feature.browse.domain.DiscoverFilters
import com.webianks.filmy.feature.browse.domain.MediaSummary
import com.webianks.filmy.feature.browse.domain.MovieCategory
import com.webianks.filmy.feature.browse.domain.ShowCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf

internal class FakeBrowseRepository : BrowseRepository {
    val requests = mutableListOf<String>()
    var genresFail = false
    var refreshes = 0
    override val contentLocale = MutableStateFlow("en-US US")

    override fun movies(category: MovieCategory): Flow<PagingData<MediaSummary>> {
        requests += "movies $category"
        return flowOf(PagingData.empty())
    }

    override fun shows(category: ShowCategory): Flow<PagingData<MediaSummary>> {
        requests += "shows $category"
        return flowOf(PagingData.empty())
    }

    override fun discover(type: MediaType, filters: DiscoverFilters): Flow<PagingData<MediaSummary>> {
        requests += "discover $type $filters"
        return flowOf(PagingData.empty())
    }

    override suspend fun genres(type: MediaType): List<Genre> {
        requests += "genres $type"
        if (genresFail) throw DataException(DataError.NO_INTERNET)
        return listOf(Genre(18, "Drama"))
    }

    override fun refreshLocale() {
        refreshes++
    }
}

internal class FakeLibrary : LibraryRepository {
    val items = mutableMapOf<Pair<Int, MediaType>, MediaDetails>()
    val saved = mutableListOf<MediaDetails>()

    override suspend fun getItem(id: Int, type: MediaType) = items[id to type]
    override suspend fun save(item: MediaDetails) {
        saved += item
        items[item.id to item.type] = item
    }
    override suspend fun saveAll(items: List<MediaDetails>) = items.forEach { save(it) }
    override suspend fun delete(id: Int, type: MediaType) { items.remove(id to type) }
    override fun observeItem(id: Int, type: MediaType): Flow<MediaDetails?> = emptyFlow()
    override fun observeWatched(): Flow<List<MediaDetails>> = emptyFlow()
    override fun observeWatchlist(): Flow<List<MediaDetails>> = emptyFlow()
    override fun observeRated(): Flow<List<MediaDetails>> = emptyFlow()
    override fun observeWatchedUnrated(): Flow<List<MediaDetails>> = emptyFlow()
    override val watchStateChanges: Flow<Unit> = emptyFlow()
}

internal class FakeSync(var accepts: Boolean = true) : AccountSyncRepository {
    val pushed = mutableListOf<Pair<MediaDetails, MediaDetails?>>()
    override suspend fun syncIfNeeded() = Unit
    override suspend fun pushItemState(item: MediaDetails, previous: MediaDetails?): Boolean {
        pushed += item to previous
        return accepts
    }
    override suspend fun pushRating(item: MediaDetails) = accepts
}

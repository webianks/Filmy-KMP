package com.webianks.filmy.feature.search.data

import com.webianks.filmy.core.datastore.FilmyPreferences
import com.webianks.filmy.feature.search.domain.RecentSearchesRepository
import kotlinx.coroutines.flow.Flow

internal class DataStoreRecentSearchesRepository(
    private val preferences: FilmyPreferences,
) : RecentSearchesRepository {

    override val recentSearches: Flow<List<String>> = preferences.recentSearches

    override suspend fun add(query: String) = preferences.addRecentSearch(query)

    override suspend fun remove(query: String) = preferences.removeRecentSearch(query)

    override suspend fun clear() = preferences.clearRecentSearches()
}

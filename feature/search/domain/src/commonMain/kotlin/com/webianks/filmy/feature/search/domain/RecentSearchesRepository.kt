package com.webianks.filmy.feature.search.domain

import kotlinx.coroutines.flow.Flow

interface RecentSearchesRepository {
    // Newest first, at most 8, without repeats that differ only in case.
    val recentSearches: Flow<List<String>>

    suspend fun add(query: String)
    suspend fun remove(query: String)
    suspend fun clear()
}

package com.webianks.filmy.feature.search.domain

interface SearchRepository {
    suspend fun search(query: String): List<SearchResult>
}

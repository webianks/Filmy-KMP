package com.webianks.filmy.feature.search.data

import com.webianks.filmy.core.data.network.safeCall
import com.webianks.filmy.feature.search.domain.SearchRepository
import com.webianks.filmy.feature.search.domain.SearchResult
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

internal class KtorSearchRepository(private val client: HttpClient) : SearchRepository {

    override suspend fun search(query: String): List<SearchResult> = safeCall {
        client.get("search/multi") {
            parameter("query", query)
            parameter("include_adult", false)
        }.body<SearchResultsPageDto>()
    }.results.mapNotNull { it.toModel() }
}

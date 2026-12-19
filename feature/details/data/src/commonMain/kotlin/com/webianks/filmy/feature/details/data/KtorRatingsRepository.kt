package com.webianks.filmy.feature.details.data

import com.webianks.filmy.core.data.network.safeCall
import com.webianks.filmy.feature.details.domain.ExternalRatings
import com.webianks.filmy.feature.details.domain.RatingsRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.parameter

internal class KtorRatingsRepository(
    private val client: HttpClient,
    private val apiKey: String,
) : RatingsRepository {

    override suspend fun ratings(imdbId: String): ExternalRatings = safeCall {
        client.get(OMDB_URL) {
            omdb(imdbId)
            parameter("tomatoes", true)
        }.body<OmdbRatingsDto>()
    }.toModel()

    override suspend fun episodeRatings(showImdbId: String, seasonNumber: Int): Map<Int, String> = safeCall {
        client.get(OMDB_URL) {
            omdb(showImdbId)
            parameter("Season", seasonNumber)
        }.body<OmdbSeasonDto>()
    }.toRatings()

    private fun HttpRequestBuilder.omdb(imdbId: String) {
        parameter("i", imdbId)
        parameter("apikey", apiKey)
        parameter("r", "json")
    }

    private companion object {
        const val OMDB_URL = "https://www.omdbapi.com/"
    }
}

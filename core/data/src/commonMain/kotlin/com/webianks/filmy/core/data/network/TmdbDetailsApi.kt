package com.webianks.filmy.core.data.network

import com.webianks.filmy.core.data.dtos.MovieDetailsDto
import com.webianks.filmy.core.data.dtos.TvDetailsDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.parameter

internal class TmdbDetailsApi(private val client: HttpClient) {

    suspend fun movie(id: Int): MovieDetailsDto = safeCall {
        client.get("movie/$id") { withVideos() }.body()
    }

    suspend fun tv(id: Int): TvDetailsDto = safeCall {
        client.get("tv/$id") { withVideos() }.body()
    }

    private fun HttpRequestBuilder.withVideos() {
        parameter("append_to_response", "videos")
        parameter("include_video_language", "en,null")
    }
}

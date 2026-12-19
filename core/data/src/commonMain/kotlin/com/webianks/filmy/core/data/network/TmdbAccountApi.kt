package com.webianks.filmy.core.data.network

import com.webianks.filmy.core.data.dtos.AccountMediaPageDto
import com.webianks.filmy.core.data.dtos.FavoriteRequestDto
import com.webianks.filmy.core.data.dtos.RatingRequestDto
import com.webianks.filmy.core.data.dtos.WatchlistRequestDto
import com.webianks.filmy.core.data.mappers.toTmdbMediaType
import com.webianks.filmy.core.model.MediaType
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

internal data class TmdbAccount(val id: Int, val sessionId: String)

internal class TmdbAccountApi(private val client: HttpClient) {

    suspend fun favorites(account: TmdbAccount, type: MediaType, page: Int): AccountMediaPageDto =
        accountPage(account, "favorite", type, page)

    suspend fun watchlist(account: TmdbAccount, type: MediaType, page: Int): AccountMediaPageDto =
        accountPage(account, "watchlist", type, page)

    suspend fun rated(account: TmdbAccount, type: MediaType, page: Int): AccountMediaPageDto =
        accountPage(account, "rated", type, page)

    suspend fun markFavorite(account: TmdbAccount, type: MediaType, mediaId: Int, favorite: Boolean) {
        safeCall {
            client.post("account/${account.id}/favorite") {
                parameter("session_id", account.sessionId)
                contentType(ContentType.Application.Json)
                setBody(FavoriteRequestDto(type.toTmdbMediaType(), mediaId, favorite))
            }
        }
    }

    suspend fun markWatchlist(account: TmdbAccount, type: MediaType, mediaId: Int, watchlist: Boolean) {
        safeCall {
            client.post("account/${account.id}/watchlist") {
                parameter("session_id", account.sessionId)
                contentType(ContentType.Application.Json)
                setBody(WatchlistRequestDto(type.toTmdbMediaType(), mediaId, watchlist))
            }
        }
    }

    suspend fun rate(sessionId: String, type: MediaType, mediaId: Int, value: Float) {
        safeCall {
            client.post("${type.toTmdbMediaType()}/$mediaId/rating") {
                parameter("session_id", sessionId)
                contentType(ContentType.Application.Json)
                setBody(RatingRequestDto(value))
            }
        }
    }

    suspend fun deleteRating(sessionId: String, type: MediaType, mediaId: Int) {
        safeCall {
            client.delete("${type.toTmdbMediaType()}/$mediaId/rating") {
                parameter("session_id", sessionId)
            }
        }
    }

    // TMDB's account lists say "movies" where everything else says "movie".
    private suspend fun accountPage(
        account: TmdbAccount,
        list: String,
        type: MediaType,
        page: Int,
    ): AccountMediaPageDto = safeCall {
        val kind = when (type) {
            MediaType.MOVIE -> "movies"
            MediaType.TV -> "tv"
        }
        client.get("account/${account.id}/$list/$kind") {
            parameter("session_id", account.sessionId)
            parameter("page", page)
        }.body()
    }
}

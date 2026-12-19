package com.webianks.filmy.core.data.dtos

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class AccountMediaPageDto(
    @SerialName("page") val page: Int? = null,
    @SerialName("results") val results: List<AccountMediaDto> = emptyList(),
    @SerialName("total_pages") val totalPages: Int? = null,
)

// Favorites and the watchlist leave rating out; rated lists carry it.
@Serializable
internal data class AccountMediaDto(
    @SerialName("id") val id: Int? = null,
    @SerialName("rating") val rating: Float? = null,
)

@Serializable
internal data class FavoriteRequestDto(
    @SerialName("media_type") val mediaType: String,
    @SerialName("media_id") val mediaId: Int,
    @SerialName("favorite") val favorite: Boolean,
)

@Serializable
internal data class WatchlistRequestDto(
    @SerialName("media_type") val mediaType: String,
    @SerialName("media_id") val mediaId: Int,
    @SerialName("watchlist") val watchlist: Boolean,
)

@Serializable
internal data class RatingRequestDto(
    @SerialName("value") val value: Float,
)

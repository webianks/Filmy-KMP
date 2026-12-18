package com.webianks.filmy.core.data.dtos

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class TmdbListsPageDto(
    @SerialName("page") val page: Int? = null,
    @SerialName("results") val results: List<TmdbListDto> = emptyList(),
    @SerialName("total_pages") val totalPages: Int? = null,
)

@Serializable
internal data class TmdbListDetailsDto(
    @SerialName("page") val page: Int? = null,
    @SerialName("results") val results: List<TmdbListItemDto> = emptyList(),
    @SerialName("total_pages") val totalPages: Int? = null,
)

@Serializable
internal data class TmdbListItemDto(
    @SerialName("id") val id: Int? = null,
    @SerialName("media_type") val mediaType: String? = null,
    @SerialName("title") val title: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("first_air_date") val firstAirDate: String? = null,
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
internal data class CreateListRequestDto(
    @SerialName("name") val name: String,
    @SerialName("description") val description: String = "",
    // TMDB requires it, and kotlinx leaves out values equal to their default.
    @EncodeDefault @SerialName("iso_639_1") val language: String = "en",
)

@Serializable
internal data class CreateListResponseDto(
    @SerialName("id") val id: Int? = null,
    @SerialName("success") val success: Boolean? = null,
)

@Serializable
internal data class ListItemsRequestDto(
    @SerialName("items") val items: List<ListItemRefDto>,
)

@Serializable
internal data class ListItemRefDto(
    @SerialName("media_type") val mediaType: String,
    @SerialName("media_id") val mediaId: Int,
)

// TMDB answers 200 even when it rejects an item, and reports that per item.
@Serializable
internal data class ListItemsResponseDto(
    @SerialName("success") val success: Boolean? = null,
    @SerialName("results") val results: List<ListItemResultDto> = emptyList(),
) {
    val allSucceeded: Boolean get() = success != false && results.all { it.success != false }
}

@Serializable
internal data class ListItemResultDto(
    @SerialName("media_id") val mediaId: Int? = null,
    @SerialName("media_type") val mediaType: String? = null,
    @SerialName("success") val success: Boolean? = null,
)

package com.webianks.filmy.feature.browse.data

import com.webianks.filmy.core.data.dtos.GenreDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class MediaPageDto(
    val results: List<MediaSummaryDto> = emptyList(),
    @SerialName("total_pages") val totalPages: Int? = null,
)

@Serializable
internal data class MediaSummaryDto(
    val id: Int? = null,
    val title: String? = null,
    val name: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("first_air_date") val firstAirDate: String? = null,
)

@Serializable
internal data class GenresDto(
    val genres: List<GenreDto> = emptyList(),
)

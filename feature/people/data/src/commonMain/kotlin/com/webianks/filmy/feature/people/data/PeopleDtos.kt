package com.webianks.filmy.feature.people.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class PeoplePageDto(
    val page: Int? = null,
    val results: List<PersonDto> = emptyList(),
    @SerialName("total_pages") val totalPages: Int? = null,
)

@Serializable
internal data class PersonDto(
    val id: Int? = null,
    val name: String? = null,
    @SerialName("profile_path") val profilePath: String? = null,
    @SerialName("known_for_department") val knownForDepartment: String? = null,
)

@Serializable
internal data class PersonDetailsDto(
    val id: Int? = null,
    val name: String? = null,
    val biography: String? = null,
    val birthday: String? = null,
    val deathday: String? = null,
    @SerialName("place_of_birth") val placeOfBirth: String? = null,
    @SerialName("profile_path") val profilePath: String? = null,
    @SerialName("known_for_department") val knownForDepartment: String? = null,
    val homepage: String? = null,
    @SerialName("imdb_id") val imdbId: String? = null,
)

@Serializable
internal data class CombinedCreditsDto(
    val cast: List<CombinedCreditDto> = emptyList(),
    val crew: List<CombinedCreditDto> = emptyList(),
)

@Serializable
internal data class CombinedCreditDto(
    val id: Int? = null,
    @SerialName("media_type") val mediaType: String? = null,
    val title: String? = null,
    val name: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("first_air_date") val firstAirDate: String? = null,
    val character: String? = null,
    val job: String? = null,
    val department: String? = null,
    val popularity: Double? = null,
    @SerialName("vote_count") val voteCount: Int? = null,
    @SerialName("episode_count") val episodeCount: Int? = null,
    @SerialName("genre_ids") val genreIds: List<Int> = emptyList(),
    val order: Int? = null,
)

@Serializable
internal data class FilmographyDto(
    val cast: List<FilmographyItemDto> = emptyList(),
)

@Serializable
internal data class FilmographyItemDto(
    val id: Int? = null,
    val title: String? = null,
    val name: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("first_air_date") val firstAirDate: String? = null,
)

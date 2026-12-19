package com.webianks.filmy.feature.details.data

import com.webianks.filmy.core.data.dtos.GenreDto
import com.webianks.filmy.core.data.dtos.VideosDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ShowDetailsDto(
    val id: Int? = null,
    val name: String? = null,
    val overview: String? = null,
    val tagline: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    @SerialName("first_air_date") val firstAirDate: String? = null,
    @SerialName("episode_run_time") val episodeRunTime: List<Int> = emptyList(),
    @SerialName("vote_average") val voteAverage: Double? = null,
    @SerialName("vote_count") val voteCount: Long? = null,
    @SerialName("original_language") val originalLanguage: String? = null,
    val homepage: String? = null,
    val genres: List<GenreDto> = emptyList(),
    val networks: List<NetworkDto> = emptyList(),
    val seasons: List<SeasonSummaryDto> = emptyList(),
    val videos: VideosDto? = null,
)

@Serializable
internal data class NetworkDto(
    val id: Int? = null,
    val name: String? = null,
    @SerialName("logo_path") val logoPath: String? = null,
    @SerialName("origin_country") val originCountry: String? = null,
)

@Serializable
internal data class SeasonSummaryDto(
    val id: Int? = null,
    @SerialName("season_number") val seasonNumber: Int? = null,
    val name: String? = null,
    @SerialName("episode_count") val episodeCount: Int? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("air_date") val airDate: String? = null,
)

@Serializable
internal data class SeasonDetailsDto(
    val id: Int? = null,
    @SerialName("season_number") val seasonNumber: Int? = null,
    val name: String? = null,
    val overview: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    val episodes: List<EpisodeDto> = emptyList(),
)

@Serializable
internal data class EpisodeDto(
    val id: Int? = null,
    @SerialName("episode_number") val episodeNumber: Int? = null,
    @SerialName("season_number") val seasonNumber: Int? = null,
    val name: String? = null,
    val overview: String? = null,
    @SerialName("still_path") val stillPath: String? = null,
    @SerialName("air_date") val airDate: String? = null,
    val runtime: Int? = null,
    @SerialName("vote_average") val voteAverage: Double? = null,
)

@Serializable
internal data class RelatedPageDto(val results: List<RelatedTitleDto> = emptyList())

@Serializable
internal data class RelatedTitleDto(
    val id: Int? = null,
    val title: String? = null,
    val name: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("first_air_date") val firstAirDate: String? = null,
)

@Serializable
internal data class ReviewsDto(val results: List<ReviewDto> = emptyList())

@Serializable
internal data class ReviewDto(
    val id: String? = null,
    val author: String? = null,
    val content: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("author_details") val authorDetails: AuthorDetailsDto? = null,
)

@Serializable
internal data class AuthorDetailsDto(@SerialName("avatar_path") val avatarPath: String? = null)

@Serializable
internal data class WatchProvidersDto(val results: Map<String, WatchProviderCountryDto> = emptyMap())

@Serializable
internal data class WatchProviderCountryDto(
    val link: String? = null,
    val flatrate: List<WatchProviderDto> = emptyList(),
    val buy: List<WatchProviderDto> = emptyList(),
    val rent: List<WatchProviderDto> = emptyList(),
)

@Serializable
internal data class WatchProviderDto(
    @SerialName("provider_id") val providerId: Int? = null,
    @SerialName("provider_name") val providerName: String? = null,
    @SerialName("logo_path") val logoPath: String? = null,
)

@Serializable
internal data class ReleaseDatesDto(val results: List<CountryReleaseDatesDto> = emptyList())

@Serializable
internal data class CountryReleaseDatesDto(
    @SerialName("iso_3166_1") val country: String? = null,
    @SerialName("release_dates") val releaseDates: List<ReleaseDateDto> = emptyList(),
)

@Serializable
internal data class ReleaseDateDto(val certification: String? = null)

@Serializable
internal data class ContentRatingsDto(val results: List<ContentRatingDto> = emptyList())

@Serializable
internal data class ContentRatingDto(
    @SerialName("iso_3166_1") val country: String? = null,
    val rating: String? = null,
)

// Movies list their keywords under "keywords", shows under "results".
@Serializable
internal data class KeywordsDto(
    val keywords: List<KeywordDto>? = null,
    val results: List<KeywordDto>? = null,
)

@Serializable
internal data class KeywordDto(val id: Int? = null, val name: String? = null)

@Serializable
internal data class ImagesDto(
    val backdrops: List<ImageDto> = emptyList(),
    val posters: List<ImageDto> = emptyList(),
)

@Serializable
internal data class ImageDto(@SerialName("file_path") val filePath: String? = null)

@Serializable
internal data class FranchiseDto(
    val id: Int? = null,
    val name: String? = null,
    val overview: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    val parts: List<RelatedTitleDto> = emptyList(),
)

@Serializable
internal data class OmdbRatingsDto(
    @SerialName("imdbID") val imdbId: String? = null,
    @SerialName("Ratings") val ratings: List<OmdbScoreDto> = emptyList(),
    @SerialName("Awards") val awards: String? = null,
    val tomatoURL: String? = null,
)

@Serializable
internal data class OmdbScoreDto(
    @SerialName("Source") val source: String? = null,
    @SerialName("Value") val value: String? = null,
)

@Serializable
internal data class OmdbSeasonDto(@SerialName("Episodes") val episodes: List<OmdbEpisodeDto> = emptyList())

// OMDb sends the episode number as a string.
@Serializable
internal data class OmdbEpisodeDto(
    @SerialName("Episode") val episode: String? = null,
    val imdbRating: String? = null,
)

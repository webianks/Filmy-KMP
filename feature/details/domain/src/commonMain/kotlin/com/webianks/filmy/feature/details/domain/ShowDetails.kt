package com.webianks.filmy.feature.details.domain

import com.webianks.filmy.core.model.Genre
import com.webianks.filmy.core.model.ProductionCompany
import com.webianks.filmy.core.model.Video

// A show as its details page shows it. What the user saved about it is a MediaDetails in the library.
data class ShowDetails(
    val id: Int,
    val name: String?,
    val overview: String?,
    val tagline: String?,
    val posterPath: String?,
    val backdropPath: String?,
    val firstAirDate: String?,
    val episodeRunTime: Int?,
    val voteAverage: Double?,
    val voteCount: Long?,
    val originalLanguage: String?,
    val homepage: String?,
    val genres: List<Genre>,
    val networks: List<ProductionCompany>,
    val seasons: List<SeasonSummary>,
    val videos: List<Video>,
)

data class SeasonSummary(
    val id: Int,
    val seasonNumber: Int,
    val name: String?,
    val episodeCount: Int,
    val posterPath: String?,
    val airDate: String?,
)

data class SeasonDetails(
    val id: Int,
    val seasonNumber: Int,
    val name: String?,
    val overview: String?,
    val posterPath: String?,
    val episodes: List<Episode>,
)

data class Episode(
    val id: Int,
    val episodeNumber: Int,
    val seasonNumber: Int,
    val name: String?,
    val overview: String?,
    val stillPath: String?,
    val airDate: String?,
    val runtime: Int?,
    val voteAverage: Double?,
)

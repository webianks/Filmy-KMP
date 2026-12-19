package com.webianks.filmy.core.database.entity

import androidx.room.Entity

@Entity(tableName = "movie_details", primaryKeys = ["id", "type"])
data class MovieDetailsEntity(
    val id: Int = 0,
    val adult: Boolean? = null,
    val backdropPath: String? = null,
    val belongsToCollection: StoredCollection? = null,
    val budget: Long? = null,
    val genres: List<StoredGenre> = emptyList(),
    val homepage: String? = null,
    val imdbId: String? = null,
    val originalLanguage: String? = null,
    val originalTitle: String? = null,
    val overview: String? = null,
    val popularity: Double? = null,
    val posterPath: String? = null,
    val productionCompanies: List<StoredProductionCompany> = emptyList(),
    val productionCountries: List<StoredProductionCountry> = emptyList(),
    val releaseDate: String? = null,
    val revenue: Long? = null,
    val runtime: Int? = null,
    val spokenLanguages: List<StoredSpokenLanguage> = emptyList(),
    val status: String? = null,
    val tagline: String? = null,
    val title: String? = null,
    val video: Boolean? = null,
    val voteAverage: Double? = null,
    val voteCount: Long? = null,
    val trailers: StoredTrailers? = null,
    val videos: StoredVideos? = null,
    val type: Int = 0,
    val watched: Boolean = false,
    val watchlist: Boolean = false,
    val userRating: Float? = null,
)

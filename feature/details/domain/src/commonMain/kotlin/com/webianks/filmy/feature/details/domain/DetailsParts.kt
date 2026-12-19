package com.webianks.filmy.feature.details.domain

import com.webianks.filmy.core.model.MediaType

data class RelatedTitle(
    val id: Int,
    val type: MediaType,
    val title: String,
    val posterPath: String?,
    val releaseDate: String?,
)

data class Review(
    val id: String,
    val author: String,
    val content: String,
    val createdAt: String?,
    val avatarPath: String?,
)

// Where to stream, buy or rent a title in the user's region, falling back to the US.
data class WatchProviders(
    val link: String?,
    val providers: List<WatchProvider>,
)

data class WatchProvider(
    val id: Int,
    val name: String,
    val logoPath: String,
)

data class Keyword(val id: Int, val name: String)

data class MediaImages(
    val backdrops: List<String>,
    val posters: List<String>,
)

// A movie franchise (TMDB's collection) with its movies.
data class Franchise(
    val id: Int,
    val name: String?,
    val overview: String?,
    val posterPath: String?,
    val backdropPath: String?,
    val parts: List<RelatedTitle>,
)

// IMDb, Rotten Tomatoes and Metacritic scores from OMDb.
data class ExternalRatings(
    val imdbId: String?,
    val scores: List<ExternalScore>,
    val rottenTomatoesUrl: String?,
    val awards: String?,
)

data class ExternalScore(val source: String, val value: String)

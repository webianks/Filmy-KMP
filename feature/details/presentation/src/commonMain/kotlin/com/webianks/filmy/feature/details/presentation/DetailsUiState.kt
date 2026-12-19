package com.webianks.filmy.feature.details.presentation

import com.webianks.filmy.core.model.Credits
import com.webianks.filmy.core.model.ExternalIds
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.model.MovieCollection
import com.webianks.filmy.core.model.ProductionCompany
import com.webianks.filmy.core.model.Video
import com.webianks.filmy.feature.details.domain.Keyword
import com.webianks.filmy.feature.details.domain.RelatedTitle
import com.webianks.filmy.feature.details.domain.SeasonSummary
import com.webianks.filmy.feature.details.domain.WatchProviders

// Runtime and dates stay raw or locale-formatted; the screen words them ("2h 15m", "Season 3").
data class DetailsUiState(
    val mediaId: Int,
    val type: MediaType,
    val title: String,
    val overview: String,
    val tagline: String,
    val posterPath: String?,
    val backdropPath: String?,
    val genres: String,
    val runtimeMinutes: Int?,
    val releaseDate: String,
    val releaseYear: String,
    val videos: List<Video>,
    val isWatched: Boolean,
    val isWatchlist: Boolean,
    val userRating: Float?,
    val isInList: Boolean,
    val imdbId: String?,
    val certification: String?,
    val ratings: List<RatingItem>,
    val awards: String?,
    val reviews: List<ReviewItem>,
    val watchProviders: WatchProviders?,
    val credits: Credits?,
    val similar: List<RelatedTitle>,
    val recommendations: List<RelatedTitle>,
    val collection: MovieCollection?,
    val seasons: List<SeasonSummary>,
    val budget: Long?,
    val revenue: Long?,
    val studios: List<ProductionCompany>,
    val keywords: List<Keyword>,
    val backdropImages: List<String>,
    val homepage: String?,
    val externalIds: ExternalIds?,
)

enum class RatingSource { USER, TMDB, IMDB, ROTTEN_TOMATOES, METACRITIC, OTHER }

data class RatingItem(
    val source: RatingSource,
    val value: String,
    val url: String? = null,
)

data class ReviewItem(
    val id: String,
    val author: String,
    val content: String,
    val createdAt: String,
    val avatarUrl: String?,
)

enum class LibraryCollection { WATCHED, WATCHLIST }

// Shown as a snackbar. A change TMDB refuses is undone and announced again the other way.
data class CollectionChange(val collection: LibraryCollection, val added: Boolean)

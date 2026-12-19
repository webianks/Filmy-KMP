package tech.salroid.filmy.ui.home

import tech.salroid.filmy.data.local.db.entity.MovieDetails
import tech.salroid.filmy.data.local.model.tv.TvDetails

fun TvDetails.toMovieDetails(
    existing: MovieDetails?,
    watched: Boolean,
    watchlist: Boolean
): MovieDetails = (existing ?: MovieDetails(id = this.id ?: 0, type = 1)).copy(
    title = this.name,
    overview = this.overview,
    tagline = this.tagline,
    backdropPath = this.backdropPath,
    posterPath = this.posterPath,
    voteAverage = this.voteAverage,
    voteCount = this.voteCount?.toLong(),
    originalLanguage = this.originalLanguage,
    releaseDate = this.firstAirDate
).apply {
    this.watched = watched
    this.watchlist = watchlist
}

package com.webianks.filmy.feature.details.presentation

import com.webianks.filmy.core.model.Credits
import com.webianks.filmy.core.model.ExternalIds
import com.webianks.filmy.core.model.MediaDetails
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.model.Video
import com.webianks.filmy.core.ui.ImageConfig
import com.webianks.filmy.core.ui.formatReleaseDate
import com.webianks.filmy.feature.details.domain.ExternalRatings
import com.webianks.filmy.feature.details.domain.Keyword
import com.webianks.filmy.feature.details.domain.MediaImages
import com.webianks.filmy.feature.details.domain.RelatedTitle
import com.webianks.filmy.feature.details.domain.Review
import com.webianks.filmy.feature.details.domain.ShowDetails
import com.webianks.filmy.feature.details.domain.WatchProviders
import kotlin.math.roundToInt

// What has loaded so far. Each part arrives on its own, and a part that fails stays empty.
internal data class DetailsParts(
    val movie: MediaDetails? = null,
    val show: ShowDetails? = null,
    val credits: Credits? = null,
    val similar: List<RelatedTitle> = emptyList(),
    val recommendations: List<RelatedTitle> = emptyList(),
    val reviews: List<Review> = emptyList(),
    val watchProviders: WatchProviders? = null,
    val certification: String? = null,
    val keywords: List<Keyword> = emptyList(),
    val images: MediaImages? = null,
    val externalIds: ExternalIds? = null,
    val ratings: ExternalRatings? = null,
)

internal const val MAX_BACKDROPS = 8

// The title with what the user saved about it, from TMDB when it has answered, else from the library.
internal fun DetailsParts.libraryItem(type: MediaType, saved: MediaDetails?): MediaDetails? = when (type) {
    MediaType.MOVIE -> movie?.copy(
        watched = saved?.watched ?: false,
        watchlist = saved?.watchlist ?: false,
        userRating = saved?.userRating,
    ) ?: saved
    MediaType.TV -> show?.toMediaDetails(saved) ?: saved
}

internal fun ShowDetails.toMediaDetails(existing: MediaDetails?): MediaDetails =
    (existing ?: MediaDetails(id = id, type = MediaType.TV)).copy(
        title = name,
        overview = overview,
        tagline = tagline,
        backdropPath = backdropPath,
        posterPath = posterPath,
        voteAverage = voteAverage,
        voteCount = voteCount,
        originalLanguage = originalLanguage,
        releaseDate = firstAirDate,
    )

internal fun buildDetailsUiState(
    type: MediaType,
    parts: DetailsParts,
    saved: MediaDetails?,
    isInList: Boolean,
): DetailsUiState? {
    val item = parts.libraryItem(type, saved) ?: return null
    val show = parts.show
    val releaseDate = item.releaseDate.orEmpty()
    val imdbId = item.imdbId ?: parts.externalIds?.imdbId
    return DetailsUiState(
        mediaId = item.id,
        type = type,
        title = item.title.orEmpty(),
        overview = item.overview.orEmpty().stripHtml(),
        tagline = item.tagline.orEmpty(),
        posterPath = item.posterPath,
        backdropPath = item.backdropPath,
        genres = (show?.genres ?: item.genres).joinToString(" / ") { it.name },
        runtimeMinutes = (if (show != null) show.episodeRunTime else item.runtime)?.takeIf { it > 0 },
        releaseDate = formatReleaseDate(releaseDate),
        releaseYear = releaseDate.take(4).takeIf { it.length == 4 && it.all(Char::isDigit) }.orEmpty(),
        videos = youtubeVideos(show?.videos ?: item.videos),
        isWatched = item.watched,
        isWatchlist = item.watchlist,
        userRating = item.userRating,
        isInList = isInList,
        imdbId = imdbId,
        certification = parts.certification,
        ratings = ratingItems(type, item, parts.ratings),
        awards = parts.ratings?.awards,
        reviews = parts.reviews.map { it.toItem() },
        watchProviders = parts.watchProviders,
        credits = parts.credits,
        similar = parts.similar,
        recommendations = parts.recommendations,
        collection = item.collection,
        seasons = show?.seasons.orEmpty(),
        budget = item.budget?.takeIf { it > 0 },
        revenue = item.revenue?.takeIf { it > 0 },
        studios = show?.networks ?: item.productionCompanies,
        keywords = parts.keywords,
        backdropImages = parts.images?.backdrops.orEmpty().take(MAX_BACKDROPS),
        homepage = (show?.homepage ?: item.homepage)?.takeIf { it.isNotBlank() },
        externalIds = parts.externalIds,
    )
}

private fun ratingItems(type: MediaType, item: MediaDetails, external: ExternalRatings?): List<RatingItem> = buildList {
    item.userRating?.let { add(RatingItem(RatingSource.USER, "$it/10")) }
    item.voteAverage?.takeIf { it > 0 }?.let { average ->
        val path = if (type == MediaType.TV) "tv" else "movie"
        add(RatingItem(RatingSource.TMDB, average.oneDecimal(), "https://www.themoviedb.org/$path/${item.id}"))
    }
    external?.scores?.forEach { score ->
        val source = when (score.source) {
            "Internet Movie Database" -> RatingSource.IMDB
            "Rotten Tomatoes" -> RatingSource.ROTTEN_TOMATOES
            "Metacritic" -> RatingSource.METACRITIC
            else -> RatingSource.OTHER
        }
        val url = when (source) {
            RatingSource.IMDB -> external.imdbId?.let { "https://www.imdb.com/title/$it" }
            RatingSource.ROTTEN_TOMATOES -> external.rottenTomatoesUrl
            RatingSource.METACRITIC -> item.title?.let { title ->
                val path = if (type == MediaType.TV) "tv" else "movie"
                "https://www.metacritic.com/$path/${title.metacriticSlug()}"
            }
            else -> null
        }
        add(RatingItem(source, score.value, url))
    }
}

private fun String.metacriticSlug(): String = replace(' ', '-').lowercase().replace(Regex("[^\\d\\-a-z]"), "")

private val videoTypeOrder = listOf("Trailer", "Teaser", "Clip", "Featurette", "Behind the Scenes", "Bloopers")

internal fun youtubeVideos(videos: List<Video>): List<Video> = videos
    .filter { it.site == Video.SITE_YOUTUBE }
    .distinctBy { it.key }
    .sortedBy { video -> videoTypeOrder.indexOf(video.type).takeIf { it >= 0 } ?: videoTypeOrder.size }

// TMDB keeps Gravatar avatars as "/https://www.gravatar.com/…".
internal fun Review.toItem(): ReviewItem = ReviewItem(
    id = id,
    author = author,
    content = content.stripHtml(),
    createdAt = createdAt?.let { formatReleaseDate(it.take(10)) }.orEmpty(),
    avatarUrl = avatarPath?.let { path ->
        if ("www.gravatar.com" in path) path.removePrefix("/") else ImageConfig.BASE_URL + path
    },
)

internal fun Double.oneDecimal(): String {
    val tenths = (this * 10).roundToInt()
    return "${tenths / 10}.${tenths % 10}"
}

private val htmlEntities = listOf(
    "&nbsp;" to " ",
    "&quot;" to "\"",
    "&#39;" to "'",
    "&apos;" to "'",
    "&lt;" to "<",
    "&gt;" to ">",
    "&amp;" to "&",
)

// Overviews and reviews can carry HTML. Line breaks are kept, tags dropped and entities decoded.
internal fun String.stripHtml(): String {
    var text = replace(Regex("(?i)<br\\s*/?>"), "\n")
        .replace(Regex("(?i)</p>"), "\n\n")
        .replace(Regex("<[^>]+>"), "")
    htmlEntities.forEach { (entity, character) -> text = text.replace(entity, character) }
    return text.trim()
}

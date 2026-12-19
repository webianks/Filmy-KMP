package com.webianks.filmy.feature.details.data

import com.webianks.filmy.core.data.mappers.toModel
import com.webianks.filmy.core.data.mappers.toModels
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.model.ProductionCompany
import com.webianks.filmy.feature.details.domain.Episode
import com.webianks.filmy.feature.details.domain.ExternalRatings
import com.webianks.filmy.feature.details.domain.ExternalScore
import com.webianks.filmy.feature.details.domain.Franchise
import com.webianks.filmy.feature.details.domain.Keyword
import com.webianks.filmy.feature.details.domain.MediaImages
import com.webianks.filmy.feature.details.domain.RelatedTitle
import com.webianks.filmy.feature.details.domain.Review
import com.webianks.filmy.feature.details.domain.SeasonDetails
import com.webianks.filmy.feature.details.domain.SeasonSummary
import com.webianks.filmy.feature.details.domain.ShowDetails
import com.webianks.filmy.feature.details.domain.WatchProvider
import com.webianks.filmy.feature.details.domain.WatchProviders

internal const val FALLBACK_REGION = "US"

internal val MediaType.path: String
    get() = when (this) {
        MediaType.MOVIE -> "movie"
        MediaType.TV -> "tv"
    }

internal fun ShowDetailsDto.toModel(): ShowDetails? = ShowDetails(
    id = id ?: return null,
    name = name,
    overview = overview,
    tagline = tagline,
    posterPath = posterPath,
    backdropPath = backdropPath,
    firstAirDate = firstAirDate,
    episodeRunTime = episodeRunTime.firstOrNull { it > 0 },
    voteAverage = voteAverage,
    voteCount = voteCount,
    originalLanguage = originalLanguage,
    homepage = homepage,
    genres = genres.mapNotNull { it.toModel() },
    networks = networks.mapNotNull { network ->
        ProductionCompany(
            id = network.id ?: return@mapNotNull null,
            name = network.name ?: return@mapNotNull null,
            logoPath = network.logoPath,
            originCountry = network.originCountry,
        )
    },
    seasons = seasons.mapNotNull { it.toModel() },
    videos = videos?.toModels().orEmpty(),
)

private fun SeasonSummaryDto.toModel(): SeasonSummary? = SeasonSummary(
    id = id ?: return null,
    seasonNumber = seasonNumber ?: return null,
    name = name?.takeIf { it.isNotBlank() },
    episodeCount = episodeCount ?: 0,
    posterPath = posterPath,
    airDate = airDate,
)

internal fun SeasonDetailsDto.toModel(): SeasonDetails? = SeasonDetails(
    id = id ?: return null,
    seasonNumber = seasonNumber ?: return null,
    name = name,
    overview = overview,
    posterPath = posterPath,
    episodes = episodes.mapNotNull { episode ->
        Episode(
            id = episode.id ?: return@mapNotNull null,
            episodeNumber = episode.episodeNumber ?: return@mapNotNull null,
            seasonNumber = episode.seasonNumber ?: seasonNumber,
            name = episode.name,
            overview = episode.overview,
            stillPath = episode.stillPath,
            airDate = episode.airDate,
            runtime = episode.runtime,
            voteAverage = episode.voteAverage,
        )
    },
)

internal fun RelatedTitleDto.toModel(type: MediaType): RelatedTitle? = RelatedTitle(
    id = id ?: return null,
    type = type,
    title = (title ?: name)?.takeIf { it.isNotBlank() } ?: return null,
    posterPath = posterPath,
    releaseDate = releaseDate ?: firstAirDate,
)

internal fun ReviewDto.toModel(): Review? = Review(
    id = id ?: return null,
    author = author.orEmpty(),
    content = content.orEmpty(),
    createdAt = createdAt,
    avatarPath = authorDetails?.avatarPath,
)

// Streaming first, then buying, then renting, each provider once.
internal fun WatchProvidersDto.forRegion(region: String): WatchProviders? {
    val country = results[region] ?: results[FALLBACK_REGION] ?: return null
    val providers = (country.flatrate + country.buy + country.rent)
        .mapNotNull { provider ->
            WatchProvider(
                id = provider.providerId ?: return@mapNotNull null,
                name = provider.providerName.orEmpty(),
                logoPath = provider.logoPath?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null,
            )
        }
        .distinctBy { it.id }
    if (providers.isEmpty() && country.link.isNullOrEmpty()) return null
    return WatchProviders(link = country.link, providers = providers)
}

internal fun ReleaseDatesDto.certification(region: String): String? =
    (results.find { it.country == region } ?: results.find { it.country == FALLBACK_REGION })
        ?.releaseDates
        ?.firstOrNull { !it.certification.isNullOrBlank() }
        ?.certification

internal fun ContentRatingsDto.certification(region: String): String? =
    (results.find { it.country == region } ?: results.find { it.country == FALLBACK_REGION })
        ?.rating
        ?.takeIf { it.isNotBlank() }

internal fun KeywordsDto.toModels(): List<Keyword> = (keywords ?: results).orEmpty().mapNotNull { keyword ->
    Keyword(
        id = keyword.id ?: return@mapNotNull null,
        name = keyword.name?.takeIf { it.isNotBlank() } ?: return@mapNotNull null,
    )
}

internal fun ImagesDto.toModel(): MediaImages = MediaImages(
    backdrops = backdrops.mapNotNull { it.filePath },
    posters = posters.mapNotNull { it.filePath },
)

internal fun FranchiseDto.toModel(): Franchise? = Franchise(
    id = id ?: return null,
    name = name,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    parts = parts.mapNotNull { it.toModel(MediaType.MOVIE) },
)

internal fun OmdbRatingsDto.toModel(): ExternalRatings = ExternalRatings(
    imdbId = imdbId,
    scores = ratings.mapNotNull { score ->
        ExternalScore(
            source = score.source ?: return@mapNotNull null,
            value = score.value?.takeIf { it.isNotEmpty() && it != OMDB_MISSING } ?: return@mapNotNull null,
        )
    },
    rottenTomatoesUrl = tomatoURL?.takeIf { it.isNotBlank() && it != OMDB_MISSING },
    awards = awards?.takeIf { it.isNotBlank() && it != OMDB_MISSING },
)

internal fun OmdbSeasonDto.toRatings(): Map<Int, String> = episodes
    .filter { !it.imdbRating.isNullOrEmpty() && it.imdbRating != OMDB_MISSING }
    .mapNotNull { episode -> episode.episode?.toIntOrNull()?.let { it to "${episode.imdbRating}/10" } }
    .toMap()

private const val OMDB_MISSING = "N/A"

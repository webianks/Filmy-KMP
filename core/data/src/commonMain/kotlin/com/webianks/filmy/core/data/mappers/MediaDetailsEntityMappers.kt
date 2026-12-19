package com.webianks.filmy.core.data.mappers

import com.webianks.filmy.core.database.entity.MovieDetailsEntity
import com.webianks.filmy.core.database.entity.StoredCollection
import com.webianks.filmy.core.database.entity.StoredGenre
import com.webianks.filmy.core.database.entity.StoredProductionCompany
import com.webianks.filmy.core.database.entity.StoredProductionCountry
import com.webianks.filmy.core.database.entity.StoredSpokenLanguage
import com.webianks.filmy.core.database.entity.StoredVideo
import com.webianks.filmy.core.database.entity.StoredVideos
import com.webianks.filmy.core.model.Genre
import com.webianks.filmy.core.model.MediaDetails
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.model.MovieCollection
import com.webianks.filmy.core.model.ProductionCompany
import com.webianks.filmy.core.model.ProductionCountry
import com.webianks.filmy.core.model.SpokenLanguage
import com.webianks.filmy.core.model.Video

// androidApp stores movies as 0 and TV shows as 1.
internal fun MediaType.toStored(): Int = when (this) {
    MediaType.MOVIE -> 0
    MediaType.TV -> 1
}

internal fun mediaTypeFromStored(type: Int): MediaType =
    if (type == 1) MediaType.TV else MediaType.MOVIE

internal fun MovieDetailsEntity.toModel(): MediaDetails = MediaDetails(
    id = id,
    type = mediaTypeFromStored(type),
    title = title,
    originalTitle = originalTitle,
    originalLanguage = originalLanguage,
    overview = overview,
    tagline = tagline,
    status = status,
    posterPath = posterPath,
    backdropPath = backdropPath,
    releaseDate = releaseDate,
    runtime = runtime,
    budget = budget,
    revenue = revenue,
    adult = adult,
    popularity = popularity,
    voteAverage = voteAverage,
    voteCount = voteCount,
    homepage = homepage,
    imdbId = imdbId,
    genres = genres.mapNotNull { it.toModel() },
    collection = belongsToCollection?.toModel(),
    productionCompanies = productionCompanies.mapNotNull { it.toModel() },
    productionCountries = productionCountries.mapNotNull { it.toModel() },
    spokenLanguages = spokenLanguages.mapNotNull { it.toModel() },
    videos = storedVideos(),
    watched = watched,
    watchlist = watchlist,
    userRating = userRating,
)

// Rows saved before TMDB's videos field keep YouTube links in the old trailers field.
private fun MovieDetailsEntity.storedVideos(): List<Video> {
    val current = videos?.results.orEmpty().mapNotNull { it.toModel() }
    val legacy = trailers?.youtube.orEmpty().mapNotNull { trailer ->
        Video(
            key = trailer.source?.takeIf { it.isNotBlank() } ?: return@mapNotNull null,
            name = trailer.name.orEmpty(),
            site = Video.SITE_YOUTUBE,
            type = trailer.type,
        )
    }.filter { old -> current.none { it.site == Video.SITE_YOUTUBE && it.key == old.key } }
    return current + legacy
}

internal fun MediaDetails.toEntity(): MovieDetailsEntity = MovieDetailsEntity(
    id = id,
    type = type.toStored(),
    title = title,
    originalTitle = originalTitle,
    originalLanguage = originalLanguage,
    overview = overview,
    tagline = tagline,
    status = status,
    posterPath = posterPath,
    backdropPath = backdropPath,
    releaseDate = releaseDate,
    runtime = runtime,
    budget = budget,
    revenue = revenue,
    adult = adult,
    popularity = popularity,
    voteAverage = voteAverage,
    voteCount = voteCount,
    homepage = homepage,
    imdbId = imdbId,
    genres = genres.map { StoredGenre(it.id, it.name) },
    belongsToCollection = collection?.let {
        StoredCollection(it.id, it.name, it.posterPath, it.backdropPath)
    },
    productionCompanies = productionCompanies.map {
        StoredProductionCompany(it.id, it.logoPath, it.name, it.originCountry)
    },
    productionCountries = productionCountries.map {
        StoredProductionCountry(
            it.countryCode,
            it.name
        )
    },
    spokenLanguages = spokenLanguages.map {
        StoredSpokenLanguage(
            englishName = it.englishName,
            iso6391 = it.languageCode,
            name = it.name
        )
    },
    videos = StoredVideos(videos.map {
        StoredVideo(
            key = it.key,
            name = it.name,
            site = it.site,
            type = it.type
        )
    }),
    watched = watched,
    watchlist = watchlist,
    userRating = userRating,
)

private fun StoredGenre.toModel(): Genre? = Genre(id = id ?: return null, name = name.orEmpty())

private fun StoredCollection.toModel(): MovieCollection? = MovieCollection(
    id = id ?: return null,
    name = name.orEmpty(),
    posterPath = posterPath,
    backdropPath = backdropPath,
)

private fun StoredProductionCompany.toModel(): ProductionCompany? = ProductionCompany(
    id = id ?: return null,
    name = name.orEmpty(),
    logoPath = logoPath,
    originCountry = originCountry?.takeIf { it.isNotBlank() },
)

private fun StoredProductionCountry.toModel(): ProductionCountry? = ProductionCountry(
    countryCode = iso31661?.takeIf { it.isNotBlank() } ?: return null,
    name = name.orEmpty(),
)

private fun StoredSpokenLanguage.toModel(): SpokenLanguage? = SpokenLanguage(
    languageCode = iso6391?.takeIf { it.isNotBlank() } ?: return null,
    name = name.orEmpty(),
    englishName = englishName?.takeIf { it.isNotBlank() },
)

private fun StoredVideo.toModel(): Video? = Video(
    key = key?.takeIf { it.isNotBlank() } ?: return null,
    name = name.orEmpty(),
    site = site?.takeIf { it.isNotBlank() } ?: return null,
    type = type,
)

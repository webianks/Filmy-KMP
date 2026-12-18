package com.webianks.filmy.core.data.mappers

import com.webianks.filmy.core.data.dtos.MovieDetailsDto
import com.webianks.filmy.core.data.dtos.TvDetailsDto
import com.webianks.filmy.core.model.MediaDetails
import com.webianks.filmy.core.model.MediaType

fun MovieDetailsDto.toModel(): MediaDetails? = MediaDetails(
    id = id ?: return null,
    type = MediaType.MOVIE,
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
    videos = videos?.toModels().orEmpty(),
)

// A show keeps the rest of what's already saved for it; TMDB's show fields only cover these.
fun TvDetailsDto.toModel(existing: MediaDetails?): MediaDetails? {
    val id = id ?: return null
    return (existing ?: MediaDetails(id = id, type = MediaType.TV)).copy(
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
}

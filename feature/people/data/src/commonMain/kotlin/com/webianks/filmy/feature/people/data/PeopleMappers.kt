package com.webianks.filmy.feature.people.data

import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.feature.people.domain.CreditedTitle
import com.webianks.filmy.feature.people.domain.Person
import com.webianks.filmy.feature.people.domain.PersonCredit
import com.webianks.filmy.feature.people.domain.PersonCredits
import com.webianks.filmy.feature.people.domain.PersonDetails

internal fun PersonDto.toModel(): Person? = Person(
    id = id ?: return null,
    name = name.orEmpty(),
    profilePath = profilePath,
    knownForDepartment = knownForDepartment,
)

internal fun PersonDetailsDto.toModel(requestedId: Int): PersonDetails = PersonDetails(
    id = id ?: requestedId,
    name = name.orEmpty(),
    biography = biography?.takeIf { it.isNotBlank() },
    birthday = birthday?.takeIf { it.isNotBlank() },
    deathday = deathday?.takeIf { it.isNotBlank() },
    placeOfBirth = placeOfBirth?.takeIf { it.isNotBlank() },
    profilePath = profilePath,
    knownForDepartment = knownForDepartment,
    homepage = homepage?.takeIf { it.isNotBlank() },
    imdbId = imdbId?.takeIf { it.isNotBlank() },
)

internal fun CombinedCreditsDto.toModel(): PersonCredits = PersonCredits(
    cast = cast.mapNotNull { it.toModel() },
    crew = crew.mapNotNull { it.toModel() },
)

internal fun CombinedCreditDto.toModel(): PersonCredit? = PersonCredit(
    id = id ?: return null,
    type = when (mediaType) {
        "movie" -> MediaType.MOVIE
        "tv" -> MediaType.TV
        else -> return null
    },
    title = (title ?: name).orEmpty(),
    posterPath = posterPath,
    date = releaseDate ?: firstAirDate,
    character = character,
    job = job,
    department = department,
    popularity = popularity,
    voteCount = voteCount,
    episodeCount = episodeCount,
    genreIds = genreIds,
    order = order,
)

internal fun FilmographyItemDto.toModel(): CreditedTitle? = CreditedTitle(
    id = id ?: return null,
    title = (title ?: name).orEmpty(),
    posterPath = posterPath,
    releaseDate = releaseDate ?: firstAirDate,
)

internal val MediaType.path: String
    get() = when (this) {
        MediaType.MOVIE -> "movie"
        MediaType.TV -> "tv"
    }

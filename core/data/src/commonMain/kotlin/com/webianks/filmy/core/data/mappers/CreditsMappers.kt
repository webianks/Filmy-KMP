package com.webianks.filmy.core.data.mappers

import com.webianks.filmy.core.data.dtos.CastDto
import com.webianks.filmy.core.data.dtos.CreditsDto
import com.webianks.filmy.core.data.dtos.CrewDto
import com.webianks.filmy.core.data.dtos.ExternalIdsDto
import com.webianks.filmy.core.model.CastMember
import com.webianks.filmy.core.model.Credits
import com.webianks.filmy.core.model.CrewMember
import com.webianks.filmy.core.model.ExternalIds

fun CreditsDto.toModel(): Credits = Credits(
    cast = cast.mapNotNull { it.toModel() },
    crew = crew.mapNotNull { it.toModel() },
)

fun CastDto.toModel(): CastMember? = CastMember(
    id = id ?: return null,
    creditId = creditId,
    name = name.orEmpty(),
    originalName = originalName,
    character = character?.takeIf { it.isNotBlank() },
    profilePath = profilePath,
    order = order,
    knownForDepartment = knownForDepartment,
    gender = gender,
    popularity = popularity,
    adult = adult ?: false,
)

fun CrewDto.toModel(): CrewMember? = CrewMember(
    id = id ?: return null,
    creditId = creditId,
    name = name.orEmpty(),
    originalName = originalName,
    department = department,
    job = job?.takeIf { it.isNotBlank() },
    profilePath = profilePath,
    knownForDepartment = knownForDepartment,
    gender = gender,
    popularity = popularity,
    adult = adult ?: false,
)

fun ExternalIdsDto.toModel(): ExternalIds = ExternalIds(
    imdbId = imdbId?.takeIf { it.isNotBlank() },
    facebookId = facebookId?.takeIf { it.isNotBlank() },
    instagramId = instagramId?.takeIf { it.isNotBlank() },
    twitterId = twitterId?.takeIf { it.isNotBlank() },
)

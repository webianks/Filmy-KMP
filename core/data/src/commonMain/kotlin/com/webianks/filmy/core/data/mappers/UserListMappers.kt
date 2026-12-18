package com.webianks.filmy.core.data.mappers

import com.webianks.filmy.core.data.dtos.TmdbListItemDto
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.model.UserListItem

internal fun MediaType.toTmdbMediaType(): String = when (this) {
    MediaType.MOVIE -> "movie"
    MediaType.TV -> "tv"
}

internal fun TmdbListItemDto.toModel(): UserListItem? = UserListItem(
    id = id ?: return null,
    type = if (mediaType == "tv") MediaType.TV else MediaType.MOVIE,
    title = title ?: name ?: "",
    posterPath = posterPath,
    releaseDate = releaseDate ?: firstAirDate,
)

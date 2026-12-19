package com.webianks.filmy.feature.search.data

import com.webianks.filmy.feature.search.domain.SearchResult
import com.webianks.filmy.feature.search.domain.SearchResultType

internal fun SearchResultDto.toModel(): SearchResult? {
    val type = when (mediaType) {
        "movie" -> SearchResultType.MOVIE
        "tv" -> SearchResultType.TV
        "person" -> SearchResultType.PERSON
        else -> return null
    }
    return SearchResult(
        id = id ?: return null,
        type = type,
        title = (title ?: name).orEmpty(),
        imagePath = posterPath ?: profilePath,
        releaseDate = releaseDate ?: firstAirDate,
    )
}

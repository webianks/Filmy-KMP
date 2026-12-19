package com.webianks.filmy.feature.search.presentation

import com.webianks.filmy.core.ui.ImageConfig
import com.webianks.filmy.core.ui.formatReleaseDate
import com.webianks.filmy.core.ui.model.SearchPreview
import com.webianks.filmy.feature.search.domain.SearchResult
import com.webianks.filmy.feature.search.domain.SearchResultType

internal fun SearchResult.toPreview(): SearchPreview = SearchPreview(
    id = id,
    title = title,
    posterUrl = ImageConfig.BASE_URL + imagePath.orEmpty(),
    readableReleaseDate = releaseDate?.let(::formatReleaseDate).orEmpty(),
    mediaType = when (type) {
        SearchResultType.MOVIE -> "movie"
        SearchResultType.TV -> "tv"
        SearchResultType.PERSON -> "person"
    },
)

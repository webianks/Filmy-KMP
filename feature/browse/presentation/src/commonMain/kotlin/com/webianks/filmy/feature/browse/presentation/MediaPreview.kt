package com.webianks.filmy.feature.browse.presentation

import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.ui.ImageConfig
import com.webianks.filmy.core.ui.formatReleaseDate
import com.webianks.filmy.feature.browse.domain.MediaSummary

data class MediaPreview(
    val id: Int,
    val type: MediaType,
    val title: String,
    val posterPath: String?,
    val posterUrl: String,
    val readableDate: String,
)

internal fun MediaSummary.toPreview(): MediaPreview = MediaPreview(
    id = id,
    type = type,
    title = title,
    posterPath = posterPath,
    posterUrl = ImageConfig.BASE_URL + posterPath.orEmpty(),
    readableDate = releaseDate?.let(::formatReleaseDate).orEmpty(),
)

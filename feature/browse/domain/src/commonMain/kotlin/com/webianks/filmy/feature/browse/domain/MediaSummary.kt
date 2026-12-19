package com.webianks.filmy.feature.browse.domain

import com.webianks.filmy.core.model.MediaType

// A movie or show in a list: enough for its poster card.
data class MediaSummary(
    val id: Int,
    val type: MediaType,
    val title: String,
    val posterPath: String?,
    val releaseDate: String?,
)

package com.webianks.filmy.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TvKeywordsResponse(
    @SerialName("results")
    var results: List<Keyword> = emptyList()
)

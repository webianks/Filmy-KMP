package com.webianks.filmy.core.model.discover

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.webianks.filmy.core.model.Genre

@Serializable
data class GenreResponse(
    @SerialName("genres")
    var genres: List<Genre> = emptyList()
)

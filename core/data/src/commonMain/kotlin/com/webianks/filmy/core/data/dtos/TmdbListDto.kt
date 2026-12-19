package com.webianks.filmy.core.data.dtos

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class TmdbListDto(
    @SerialName("id") val id: Int? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("description") val description: String? = null,
    @SerialName("number_of_items") val itemCount: Int? = null,
    @SerialName("poster_path") val posterPath: String? = null,
)

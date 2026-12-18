package com.webianks.filmy.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Keyword(
    @SerialName("id")
    var id: Int,

    @SerialName("name")
    var name: String? = null
)

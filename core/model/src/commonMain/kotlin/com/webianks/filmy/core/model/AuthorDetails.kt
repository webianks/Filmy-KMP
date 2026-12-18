package com.webianks.filmy.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AuthorDetails(

    @SerialName("name")
    var name: String? = null,

    @SerialName("username")
    var username: String? = null,

    @SerialName("avatar_path")
    var avatarPath: String? = null,

    @SerialName("rating")
    var rating: Int? = null
)

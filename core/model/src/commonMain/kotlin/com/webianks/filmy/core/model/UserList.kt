package com.webianks.filmy.core.model

/** A list the signed-in user made on TMDB. */
data class UserList(
    val id: Int,
    val name: String,
    val description: String?,
    val itemCount: Int,
    val posterPath: String?,
)

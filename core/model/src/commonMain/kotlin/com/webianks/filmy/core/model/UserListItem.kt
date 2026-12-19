package com.webianks.filmy.core.model

data class UserListItem(
    val id: Int,
    val type: MediaType,
    val title: String,
    val posterPath: String?,
    val releaseDate: String?,
)

package com.webianks.filmy.core.model

/**
 * The franchise a movie belongs to (TMDB's "collection"). Not called Collection, which would
 * shadow kotlin.collections.Collection in every file that imports it.
 */
data class MovieCollection(
    val id: Int,
    val name: String,
    val posterPath: String?,
    val backdropPath: String?,
)

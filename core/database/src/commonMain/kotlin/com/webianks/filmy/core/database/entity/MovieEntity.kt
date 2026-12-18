package com.webianks.filmy.core.database.entity

import androidx.room.Entity

@Entity(tableName = "movies", primaryKeys = ["id", "type"])
data class MovieEntity(
    val id: Int = 0,
    val adult: Boolean? = null,
    val backdropPath: String? = null,
    val genreIds: List<Int> = emptyList(),
    val originalLanguage: String? = null,
    val originalTitle: String? = null,
    val overview: String? = null,
    val popularity: Double? = null,
    val posterPath: String? = null,
    val releaseDate: String? = null,
    val title: String? = null,
    val video: Boolean? = null,
    val voteAverage: Double? = null,
    val voteCount: Int? = null,
    val type: Int = 0,
)

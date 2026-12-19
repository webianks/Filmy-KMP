package com.webianks.filmy.feature.search.domain

data class SearchResult(
    val id: Int,
    val type: SearchResultType,
    val title: String,
    val imagePath: String?,
    val releaseDate: String?,
)

enum class SearchResultType { MOVIE, TV, PERSON }

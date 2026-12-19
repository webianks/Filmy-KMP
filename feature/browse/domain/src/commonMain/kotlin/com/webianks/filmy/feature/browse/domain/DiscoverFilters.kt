package com.webianks.filmy.feature.browse.domain

data class DiscoverFilters(
    val genreIds: Set<Int> = emptySet(),
    val year: Int? = null,
    val minRating: Float? = null,
    val sortBy: DiscoverSort = DiscoverSort.POPULARITY_DESC,
    val keywordId: Int? = null,
    val keywordName: String? = null,
)

enum class DiscoverSort { POPULARITY_DESC, VOTE_AVERAGE_DESC, RELEASE_DATE_DESC, RELEASE_DATE_ASC }

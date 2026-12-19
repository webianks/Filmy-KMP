package com.webianks.filmy.feature.people.domain

import com.webianks.filmy.core.model.MediaType

// One of a person's roles or jobs, from TMDB's combined credits.
data class PersonCredit(
    val id: Int,
    val type: MediaType,
    val title: String,
    val posterPath: String? = null,
    val date: String? = null,
    val character: String? = null,
    val job: String? = null,
    val department: String? = null,
    val popularity: Double? = null,
    val voteCount: Int? = null,
    val episodeCount: Int? = null,
    val genreIds: List<Int> = emptyList(),
    val order: Int? = null,
) {
    val role: String? get() = character?.takeIf { it.isNotBlank() } ?: job?.takeIf { it.isNotBlank() }
}

data class PersonCredits(
    val cast: List<PersonCredit> = emptyList(),
    val crew: List<PersonCredit> = emptyList(),
)

// A movie or show in a person's filmography.
data class CreditedTitle(
    val id: Int,
    val title: String,
    val posterPath: String?,
    val releaseDate: String?,
)

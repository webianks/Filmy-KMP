package com.webianks.filmy.feature.people.domain

data class PersonDetails(
    val id: Int,
    val name: String,
    val biography: String?,
    val birthday: String?,
    val deathday: String?,
    val placeOfBirth: String?,
    val profilePath: String?,
    val knownForDepartment: String?,
    val homepage: String?,
    val imdbId: String?,
)

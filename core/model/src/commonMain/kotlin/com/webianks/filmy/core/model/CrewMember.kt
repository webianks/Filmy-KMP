package com.webianks.filmy.core.model

data class CrewMember(
    val id: Int,
    /** Unique per job: the same person can direct and write. */
    val creditId: String?,
    val name: String,
    val originalName: String?,
    val department: String?,
    val job: String?,
    val profilePath: String?,
    val knownForDepartment: String?,
    val gender: Int?,
    val popularity: Double?,
    val adult: Boolean,
)

package com.webianks.filmy.core.model

data class CastMember(
    val id: Int,
    /** Unique per appearance: the same person can play two characters. */
    val creditId: String?,
    val name: String,
    val originalName: String?,
    val character: String?,
    val profilePath: String?,
    /** Billing order, lowest first. */
    val order: Int?,
    val knownForDepartment: String?,
    val gender: Int?,
    val popularity: Double?,
    val adult: Boolean,
)

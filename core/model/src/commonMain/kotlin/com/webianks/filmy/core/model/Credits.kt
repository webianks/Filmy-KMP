package com.webianks.filmy.core.model

/** Who is in a movie or show, and who made it. */
data class Credits(
    val cast: List<CastMember>,
    val crew: List<CrewMember>,
)

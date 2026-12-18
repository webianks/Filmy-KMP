package com.webianks.filmy.core.model

/** A movie's, show's or person's ids on other sites. Any of them can be missing. */
data class ExternalIds(
    val imdbId: String?,
    val facebookId: String?,
    val instagramId: String?,
    val twitterId: String?,
)

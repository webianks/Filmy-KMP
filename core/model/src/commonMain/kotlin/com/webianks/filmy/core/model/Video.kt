package com.webianks.filmy.core.model

/** A trailer, teaser, clip and so on, hosted on [site]. */
data class Video(
    /** The id on the hosting site: for YouTube, the part after watch?v=. */
    val key: String,
    val name: String,
    /** Where it's hosted, such as [SITE_YOUTUBE]. */
    val site: String,
    /** TMDB's kind of video: "Trailer", "Teaser", "Clip", "Featurette", … */
    val type: String?,
) {
    companion object {
        const val SITE_YOUTUBE = "YouTube"
    }
}

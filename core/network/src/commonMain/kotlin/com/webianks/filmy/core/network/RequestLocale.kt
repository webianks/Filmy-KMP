package com.webianks.filmy.core.network

/**
 * The region and language TMDB requests ask for. Read on every request, so a change in
 * settings applies to the next call. Suspending, because the settings live in DataStore.
 */
interface RequestLocale {
    /** ISO 3166-1 country code, such as "US". */
    suspend fun region(): String

    /** TMDB language tag, such as "en-US". */
    suspend fun language(): String
}

/**
 * TMDB's `include_image_language` for [languageTag]. `language` alone limits images to that
 * language, which drops nearly every backdrop (they have none) and all images for languages
 * with little artwork, so English and untagged images are allowed too.
 */
internal fun imageLanguagesFor(languageTag: String): String =
    listOf(languageTag.substringBefore('-'), "en", "null").distinct().joinToString(",")

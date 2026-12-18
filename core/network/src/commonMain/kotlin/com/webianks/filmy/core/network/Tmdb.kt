package com.webianks.filmy.core.network

import kotlinx.serialization.json.Json

object Tmdb {
    const val HOST = "api.themoviedb.org"

    /**
     * Relative paths resolve against v3: `movie/popular` is `/3/movie/popular`. Calls to v4
     * (auth, lists) use an absolute path instead: `/4/auth/request_token`.
     */
    const val BASE_URL = "https://$HOST/3/"

    /** Lenient on purpose: TMDB adds fields and sends nulls where a default would do. */
    val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }
}

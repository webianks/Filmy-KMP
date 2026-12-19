package com.webianks.filmy.core.network

import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.http.HttpHeaders
import io.ktor.http.encodedPath

internal class TmdbAuthConfig {
    var accessToken: String = ""
}

/**
 * Authorises TMDB requests as the app. A request that already has an Authorization header
 * (v4 calls made with the user's own token) keeps it. Other hosts, such as OMDb, never see
 * the app's token.
 */
internal val TmdbAuth = createClientPlugin("TmdbAuth", ::TmdbAuthConfig) {
    val accessToken = pluginConfig.accessToken
    onRequest { request, _ ->
        if (request.url.host == Tmdb.HOST && !request.headers.contains(HttpHeaders.Authorization)) {
            request.headers[HttpHeaders.Authorization] = "Bearer $accessToken"
        }
    }
}

internal class TmdbLocaleConfig {
    var locale: RequestLocale? = null
}

/**
 * Sets `region` and `language` on every TMDB request, replacing any already there, and
 * `include_image_language` on image requests.
 */
internal val TmdbLocale = createClientPlugin("TmdbLocale", ::TmdbLocaleConfig) {
    val locale = requireNotNull(pluginConfig.locale) { "TmdbLocale needs a RequestLocale" }
    onRequest { request, _ ->
        if (request.url.host != Tmdb.HOST) return@onRequest
        val language = locale.language()
        request.url.parameters["region"] = locale.region()
        request.url.parameters["language"] = language
        if (request.url.encodedPath.endsWith("/images")) {
            request.url.parameters["include_image_language"] = imageLanguagesFor(language)
        }
    }
}

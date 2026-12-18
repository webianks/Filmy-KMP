package com.webianks.filmy.core.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.SIMPLE
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json

fun createHttpClient(
    engine: HttpClientEngine,
    config: TmdbConfig,
    locale: RequestLocale,
    logger: Logger = Logger.SIMPLE,
): HttpClient = HttpClient(engine) {
    // Non-2xx responses throw, as Retrofit's suspend functions do.
    expectSuccess = true

    install(ContentNegotiation) { json(Tmdb.json) }
    defaultRequest { url(Tmdb.BASE_URL) }
    install(TmdbAuth) { accessToken = config.accessToken }
    install(TmdbLocale) { this.locale = locale }
    install(Logging) {
        this.logger = logger
        // URLs can carry a session_id, so nothing is logged outside debug builds.
        level = if (config.isDebug) LogLevel.HEADERS else LogLevel.NONE
        sanitizeHeader { it == HttpHeaders.Authorization }
    }
}

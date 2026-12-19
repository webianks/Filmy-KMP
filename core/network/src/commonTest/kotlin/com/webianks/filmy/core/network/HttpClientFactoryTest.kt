package com.webianks.filmy.core.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull

/** The rules androidApp's OkHttp interceptors apply today (AppModuleInterceptorTest), on Ktor. */
class HttpClientFactoryTest {

    private class FakeLocale(var region: String = "US", var language: String = "en-US") : RequestLocale {
        override suspend fun region() = region
        override suspend fun language() = language
    }

    private val requests = mutableListOf<HttpRequestData>()
    private val lastRequest get() = requests.last()

    private fun client(
        locale: RequestLocale = FakeLocale(),
        status: HttpStatusCode = HttpStatusCode.OK,
    ): HttpClient = createHttpClient(
        engine = MockEngine { request ->
            requests += request
            respond("{}", status, headersOf(HttpHeaders.ContentType, "application/json"))
        },
        config = TmdbConfig(accessToken = "app-token", isDebug = false),
        locale = locale,
    )

    @Test
    fun relativePathsGoToV3() = runTest {
        client().get("movie/popular")

        assertEquals("https://api.themoviedb.org/3/movie/popular", lastRequest.url.toString().substringBefore('?'))
    }

    @Test
    fun absolutePathsGoToV4() = runTest {
        client().get("/4/auth/request_token")

        assertEquals("/4/auth/request_token", lastRequest.url.encodedPath)
    }

    @Test
    fun tmdbRequestsAreAuthorisedAsTheApp() = runTest {
        client().get("movie/popular")

        assertEquals("Bearer app-token", lastRequest.headers[HttpHeaders.Authorization])
    }

    @Test
    fun aCallMadeWithTheUsersOwnTokenKeepsIt() = runTest {
        client().get("/4/list/7") { header(HttpHeaders.Authorization, "Bearer user-token") }

        assertEquals(listOf("Bearer user-token"), lastRequest.headers.getAll(HttpHeaders.Authorization))
    }

    @Test
    fun otherHostsNeverSeeTheAppToken() = runTest {
        client().get("https://www.omdbapi.com/?i=tt1")

        assertFalse(lastRequest.headers.contains(HttpHeaders.Authorization))
    }

    @Test
    fun regionAndLanguageComeFromTheLocale() = runTest {
        client(FakeLocale(region = "IN", language = "hi-IN")).get("movie/popular")

        assertEquals("IN", lastRequest.url.parameters["region"])
        assertEquals("hi-IN", lastRequest.url.parameters["language"])
    }

    @Test
    fun aLocaleChangeAppliesToTheNextRequest() = runTest {
        val locale = FakeLocale(region = "US")
        val client = client(locale)

        client.get("movie/popular")
        locale.region = "DE"
        client.get("movie/popular")

        assertEquals(listOf("US", "DE"), requests.map { it.url.parameters["region"] })
    }

    @Test
    fun aRegionAlreadyOnTheRequestIsReplacedNotDuplicated() = runTest {
        client(FakeLocale(region = "IN")).get("movie/popular?region=US&language=xx")

        assertEquals(listOf("IN"), lastRequest.url.parameters.getAll("region"))
        assertEquals(1, lastRequest.url.parameters.getAll("language")?.size)
    }

    @Test
    fun imageRequestsAlsoAskForEnglishAndUntaggedImages() = runTest {
        client(FakeLocale(language = "de-DE")).get("movie/550/images")

        assertEquals("de,en,null", lastRequest.url.parameters["include_image_language"])
    }

    @Test
    fun otherRequestsCarryNoImageLanguageFilter() = runTest {
        client().get("movie/550")

        assertNull(lastRequest.url.parameters["include_image_language"])
    }

    @Test
    fun otherHostsGetNoRegionOrLanguage() = runTest {
        client().get("https://www.omdbapi.com/?i=tt1")

        assertNull(lastRequest.url.parameters["region"])
        assertNull(lastRequest.url.parameters["language"])
    }

    @Test
    fun errorResponsesThrow() = runTest {
        assertFailsWith<ClientRequestException> {
            client(status = HttpStatusCode.NotFound).get("movie/0")
        }
    }

    @Test
    fun englishAsksForEnglishOnce() {
        assertEquals("en,null", imageLanguagesFor("en-US"))
    }

    private fun flakyClient(failures: Int, status: HttpStatusCode = HttpStatusCode.OK): HttpClient {
        var left = failures
        return createHttpClient(
            engine = MockEngine { request ->
                requests += request
                if (left-- > 0) throw kotlinx.io.IOException("handshake failed")
                respond("{}", status, headersOf(HttpHeaders.ContentType, "application/json"))
            },
            config = TmdbConfig(accessToken = "app-token", isDebug = false),
            locale = FakeLocale(),
        )
    }

    @Test
    fun aGetThatFailsToConnectIsTriedOnceMore() = runTest {
        flakyClient(failures = 1).get("movie/popular")

        assertEquals(2, requests.size)
    }

    @Test
    fun aGetIsNotTriedAThirdTime() = runTest {
        assertFailsWith<kotlinx.io.IOException> { flakyClient(failures = 2).get("movie/popular") }

        assertEquals(2, requests.size)
    }

    @Test
    fun errorAnswersAreNotRetried() = runTest {
        assertFailsWith<ClientRequestException> { client(status = HttpStatusCode.NotFound).get("movie/1") }

        assertEquals(1, requests.size)
    }

    @Test
    fun postsAreNotRetried() = runTest {
        assertFailsWith<kotlinx.io.IOException> { flakyClient(failures = 1).post("movie/1/rating") }

        assertEquals(1, requests.size)
    }
}

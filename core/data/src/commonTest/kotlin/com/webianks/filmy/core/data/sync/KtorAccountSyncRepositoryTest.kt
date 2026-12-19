package com.webianks.filmy.core.data.sync

import com.webianks.filmy.core.data.FakeAccountDao
import com.webianks.filmy.core.data.FakeLibraryRepository
import com.webianks.filmy.core.data.FakeSessionStore
import com.webianks.filmy.core.data.network.TmdbAccountApi
import com.webianks.filmy.core.data.network.TmdbDetailsApi
import com.webianks.filmy.core.database.entity.ProfileEntity
import com.webianks.filmy.core.model.MediaDetails
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.network.RequestLocale
import com.webianks.filmy.core.network.TmdbConfig
import com.webianks.filmy.core.network.createHttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class KtorAccountSyncRepositoryTest {

    private object FakeLocale : RequestLocale {
        override suspend fun region() = "US"
        override suspend fun language() = "en-US"
    }

    private data class Call(val method: String, val path: String, val query: String, val body: String) {
        override fun toString() = "$method $path${if (query.isEmpty()) "" else "?$query"} $body"
    }

    // Answers by "METHOD /path"; account lists default to one empty page, writes to {}.
    private val responses = mutableMapOf<String, String>()
    private val failing = mutableSetOf<String>()
    private val calls = mutableListOf<Call>()

    private val writes get() = calls.filter { it.method != "GET" }.map { "${it.method} ${it.path} ${it.body}" }

    private fun repository(
        library: FakeLibraryRepository = FakeLibraryRepository(),
        sessionId: String? = "session",
        profile: ProfileEntity? = ProfileEntity(id = 7),
        sessionStore: FakeSessionStore = FakeSessionStore(sessionId = sessionId),
    ): KtorAccountSyncRepository {
        val client = createHttpClient(
            engine = MockEngine { request ->
                val key = "${request.method.value} ${request.url.encodedPath}"
                val query = request.url.parameters.entries()
                    .filter { it.key == "page" || it.key == "session_id" }
                    .sortedBy { it.key }
                    .joinToString("&") { "${it.key}=${it.value.single()}" }
                calls += Call(request.method.value, request.url.encodedPath, query, request.body.toByteArray().decodeToString())
                val headers = headersOf(HttpHeaders.ContentType, "application/json")
                when {
                    key in failing -> respond("{}", HttpStatusCode.InternalServerError, headers)
                    else -> respond(responses[key] ?: EMPTY_PAGE, HttpStatusCode.OK, headers)
                }
            },
            config = TmdbConfig(accessToken = "app-token", isDebug = false),
            locale = FakeLocale,
        )
        return KtorAccountSyncRepository(
            accountApi = TmdbAccountApi(client),
            detailsApi = TmdbDetailsApi(client),
            library = library,
            sessionStore = sessionStore,
            accountDao = profile?.let { FakeAccountDao(it) } ?: FakeAccountDao(),
        )
    }

    @Test
    fun `signed out nothing is sent and pushes count as done`() = runTest {
        val repository = repository(sessionId = null)
        val item = MediaDetails(id = 1, type = MediaType.MOVIE, watched = true, userRating = 7f)

        repository.syncIfNeeded()

        assertTrue(repository.pushItemState(item, previous = null))
        assertTrue(repository.pushRating(item))
        assertEquals(emptyList(), calls)
    }

    @Test
    fun `without a saved profile there is no account to push to`() = runTest {
        val repository = repository(profile = null)

        assertTrue(repository.pushItemState(MediaDetails(id = 1, type = MediaType.MOVIE, watched = true), null))
        assertEquals(emptyList(), calls)
    }

    @Test
    fun `sync pulls every page of TMDB's lists into the library in one batch`() = runTest {
        responses["GET /3/account/7/favorite/movies"] = page(results = """{"id": 550}""", totalPages = 2)
        responses["GET /3/account/7/watchlist/tv"] = page(results = """{"id": 1399}""")
        responses["GET /3/account/7/rated/movies"] = page(results = """{"id": 550, "rating": 8.0}""")
        responses["GET /3/movie/550"] = """{"id": 550, "title": "Fight Club"}"""
        responses["GET /3/tv/1399"] = """{"id": 1399, "name": "Game of Thrones"}"""
        val library = FakeLibraryRepository()

        repository(library).syncIfNeeded()

        assertTrue(calls.any { it.path == "/3/account/7/favorite/movies" && it.query == "page=2&session_id=session" })
        assertEquals(
            setOf(
                MediaDetails(id = 550, type = MediaType.MOVIE, title = "Fight Club", watched = true, userRating = 8f),
                MediaDetails(id = 1399, type = MediaType.TV, title = "Game of Thrones", watchlist = true),
            ),
            library.all.toSet(),
        )
        assertEquals(1, library.savedBatches.size)
    }

    @Test
    fun `items the library already matches are not fetched again`() = runTest {
        responses["GET /3/account/7/watchlist/movies"] = page(results = """{"id": 550}""")
        val library = FakeLibraryRepository(MediaDetails(id = 550, type = MediaType.MOVIE, watchlist = true))

        repository(library).syncIfNeeded()

        assertFalse(calls.any { it.path == "/3/movie/550" })
    }

    @Test
    fun `sync pushes what only the library has`() = runTest {
        responses["GET /3/account/7/favorite/movies"] = page(results = """{"id": 1}""")
        responses["GET /3/movie/1"] = """{"id": 1}"""
        val library = FakeLibraryRepository(
            MediaDetails(id = 1, type = MediaType.MOVIE, watched = true),
            MediaDetails(id = 10, type = MediaType.MOVIE, watched = true),
            MediaDetails(id = 20, type = MediaType.TV, watchlist = true),
            MediaDetails(id = 30, type = MediaType.MOVIE, userRating = 6f),
        )

        repository(library).syncIfNeeded()

        assertEquals(
            setOf(
                """POST /3/account/7/favorite {"media_type":"movie","media_id":10,"favorite":true}""",
                """POST /3/account/7/watchlist {"media_type":"tv","media_id":20,"watchlist":true}""",
                """POST /3/movie/30/rating {"value":6.0}""",
            ),
            writes.toSet(),
        )
    }

    @Test
    fun `sync runs once per sign-in`() = runTest {
        val sessionStore = FakeSessionStore(sessionId = "session")
        val repository = repository(sessionStore = sessionStore)
        repository.syncIfNeeded()
        val first = calls.size

        repository.syncIfNeeded()
        assertEquals(first, calls.size)

        sessionStore.setSessionId("next session")
        repository.syncIfNeeded()
        assertEquals(2 * first, calls.size)
    }

    @Test
    fun `only the field that changed is pushed`() = runTest {
        val before = MediaDetails(id = 550, type = MediaType.MOVIE, watched = true)

        val pushed = repository().pushItemState(before.copy(watchlist = true), previous = before)

        assertTrue(pushed)
        assertEquals(
            listOf("""POST /3/account/7/watchlist {"media_type":"movie","media_id":550,"watchlist":true}"""),
            writes,
        )
    }

    @Test
    fun `when one push fails the other is put back`() = runTest {
        failing += "POST /3/account/7/watchlist"
        val item = MediaDetails(id = 1399, type = MediaType.TV, watched = true, watchlist = true)

        val pushed = repository().pushItemState(item, previous = null)

        assertFalse(pushed)
        assertEquals(
            listOf(
                """POST /3/account/7/favorite {"media_type":"tv","media_id":1399,"favorite":true}""",
                """POST /3/account/7/favorite {"media_type":"tv","media_id":1399,"favorite":false}""",
            ),
            writes.filter { "favorite" in it },
        )
    }

    @Test
    fun `a rating is set or deleted`() = runTest {
        val repository = repository()

        assertTrue(repository.pushRating(MediaDetails(id = 550, type = MediaType.MOVIE, userRating = 9f)))
        assertTrue(repository.pushRating(MediaDetails(id = 1399, type = MediaType.TV)))

        assertEquals(
            listOf("""POST /3/movie/550/rating {"value":9.0}""", "DELETE /3/tv/1399/rating "),
            writes,
        )
        assertTrue(calls.all { it.query == "session_id=session" })
    }

    @Test
    fun `a failed rating push is reported to the caller`() = runTest {
        failing += "POST /3/movie/550/rating"

        assertFalse(repository().pushRating(MediaDetails(id = 550, type = MediaType.MOVIE, userRating = 9f)))
    }

    private companion object {
        const val EMPTY_PAGE = """{"page": 1, "total_pages": 1, "results": []}"""

        fun page(results: String, totalPages: Int = 1) =
            """{"page": 1, "total_pages": $totalPages, "results": [$results]}"""
    }
}

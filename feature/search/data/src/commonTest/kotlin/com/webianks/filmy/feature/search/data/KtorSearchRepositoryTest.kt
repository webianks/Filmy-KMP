package com.webianks.filmy.feature.search.data

import com.webianks.filmy.core.domain.error.DataError
import com.webianks.filmy.core.domain.error.DataException
import com.webianks.filmy.core.network.RequestLocale
import com.webianks.filmy.core.network.TmdbConfig
import com.webianks.filmy.core.network.createHttpClient
import com.webianks.filmy.feature.search.domain.SearchResult
import com.webianks.filmy.feature.search.domain.SearchResultType
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.Url
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class KtorSearchRepositoryTest {

    private object FakeLocale : RequestLocale {
        override suspend fun region() = "US"
        override suspend fun language() = "en-US"
    }

    private val requests = mutableListOf<Url>()

    private fun repository(body: String, status: HttpStatusCode = HttpStatusCode.OK) = KtorSearchRepository(
        createHttpClient(
            engine = MockEngine { request ->
                requests += request.url
                respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))
            },
            config = TmdbConfig(accessToken = "token", isDebug = false),
            locale = FakeLocale,
        ),
    )

    @Test
    fun `searches movies and shows and people without adult results`() = runTest {
        repository("""{"results": []}""").search("star wars")

        val url = requests.single()
        assertEquals("/3/search/multi", url.encodedPath)
        assertEquals("star wars", url.parameters["query"])
        assertEquals("false", url.parameters["include_adult"])
    }

    @Test
    fun `maps each kind of result`() = runTest {
        val results = repository(
            """
            {"results": [
              {"id": 11, "media_type": "movie", "title": "Star Wars", "poster_path": "/sw.jpg", "release_date": "1977-05-25"},
              {"id": 1399, "media_type": "tv", "name": "Game of Thrones", "poster_path": "/got.jpg", "first_air_date": "2011-04-17"},
              {"id": 2, "media_type": "person", "name": "Mark Hamill", "profile_path": "/mh.jpg"}
            ]}
            """,
        ).search("star")

        assertEquals(
            listOf(
                SearchResult(11, SearchResultType.MOVIE, "Star Wars", "/sw.jpg", "1977-05-25"),
                SearchResult(1399, SearchResultType.TV, "Game of Thrones", "/got.jpg", "2011-04-17"),
                SearchResult(2, SearchResultType.PERSON, "Mark Hamill", "/mh.jpg", null),
            ),
            results,
        )
    }

    @Test
    fun `results without an id or a known type are dropped`() = runTest {
        val results = repository(
            """{"results": [{"media_type": "movie", "title": "No id"}, {"id": 5, "media_type": "collection"}, {"id": 6}]}""",
        ).search("x")

        assertEquals(emptyList(), results)
    }

    @Test
    fun `a server error is a DataException`() = runTest {
        val error = assertFailsWith<DataException> {
            repository("{}", HttpStatusCode.InternalServerError).search("x")
        }

        assertEquals(DataError.SERVER, error.error)
    }
}

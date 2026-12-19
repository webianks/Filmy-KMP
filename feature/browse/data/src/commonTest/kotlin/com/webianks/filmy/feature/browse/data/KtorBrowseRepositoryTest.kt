package com.webianks.filmy.feature.browse.data

import androidx.paging.PagingConfig
import androidx.paging.PagingSource.LoadResult
import androidx.paging.testing.TestPager
import androidx.paging.testing.asSnapshot
import com.webianks.filmy.core.domain.error.DataError
import com.webianks.filmy.core.domain.error.DataException
import com.webianks.filmy.core.model.Genre
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.network.RequestLocale
import com.webianks.filmy.core.network.TmdbConfig
import com.webianks.filmy.core.network.createHttpClient
import com.webianks.filmy.feature.browse.domain.DiscoverFilters
import com.webianks.filmy.feature.browse.domain.DiscoverSort
import com.webianks.filmy.feature.browse.domain.MediaSummary
import com.webianks.filmy.feature.browse.domain.MovieCategory
import com.webianks.filmy.feature.browse.domain.ShowCategory
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.Url
import io.ktor.http.headersOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class KtorBrowseRepositoryTest {

    private object FakeLocale : RequestLocale {
        override suspend fun region() = "US"
        override suspend fun language() = "en-US"
    }

    private val responses = mutableMapOf<String, String>()
    private val requests = mutableListOf<Url>()
    private val region = MutableStateFlow("US")
    private var language = "en-US"

    private val repository = KtorBrowseRepository(
        client = createHttpClient(
            engine = MockEngine { request ->
                requests += request.url
                respond(
                    responses[request.url.encodedPath] ?: """{"total_pages": 1, "results": [{"id": 1, "title": "One"}]}""",
                    HttpStatusCode.OK,
                    headersOf(HttpHeaders.ContentType, "application/json"),
                )
            },
            config = TmdbConfig(accessToken = "token", isDebug = false),
            locale = FakeLocale,
        ),
        region = region,
        languageTag = { language },
    )

    @Test
    fun `each category has its own list`() = runTest {
        MovieCategory.entries.forEach { repository.movies(it).asSnapshot() }
        ShowCategory.entries.forEach { repository.shows(it).asSnapshot() }

        assertEquals(
            listOf(
                "/3/trending/movie/day", "/3/movie/popular", "/3/movie/now_playing", "/3/movie/upcoming", "/3/movie/top_rated",
                "/3/trending/tv/day", "/3/tv/popular", "/3/tv/airing_today", "/3/tv/on_the_air", "/3/tv/top_rated",
            ),
            requests.map { it.encodedPath },
        )
        assertEquals(setOf("1"), requests.map { it.parameters["page"] }.toSet())
    }

    @Test
    fun `shows are titled by their name and dated by their first air date`() = runTest {
        responses["/3/tv/popular"] = """{"total_pages": 1, "results": [{"id": 1399, "name": "Game of Thrones", "first_air_date": "2011-04-17"}]}"""

        assertEquals(
            listOf(MediaSummary(1399, MediaType.TV, "Game of Thrones", null, "2011-04-17")),
            repository.shows(ShowCategory.POPULAR).asSnapshot(),
        )
    }

    @Test
    fun `discover sends only the filters that are set`() = runTest {
        repository.discover(MediaType.MOVIE, DiscoverFilters()).asSnapshot()

        val url = requests.single()
        assertEquals("/3/discover/movie", url.encodedPath)
        assertEquals(setOf("sort_by", "page", "include_adult", "region", "language"), url.parameters.names())
        assertEquals("popularity.desc", url.parameters["sort_by"])
    }

    @Test
    fun `discover for shows uses the show date fields`() = runTest {
        val filters = DiscoverFilters(
            genreIds = setOf(18, 80), year = 2008, minRating = 7.5f,
            sortBy = DiscoverSort.RELEASE_DATE_ASC, keywordId = 9715,
        )
        repository.discover(MediaType.TV, filters).asSnapshot()

        val url = requests.single()
        assertEquals("/3/discover/tv", url.encodedPath)
        assertEquals("18|80", url.parameters["with_genres"])
        assertEquals("2008", url.parameters["first_air_date_year"])
        assertNull(url.parameters["primary_release_year"])
        assertEquals("7.5", url.parameters["vote_average.gte"])
        assertEquals("9715", url.parameters["with_keywords"])
        assertEquals("first_air_date.asc", url.parameters["sort_by"])
    }

    @Test
    fun `genres come from the type's genre list`() = runTest {
        responses["/3/genre/tv/list"] = """{"genres": [{"id": 18, "name": "Drama"}]}"""

        assertEquals(listOf(Genre(18, "Drama")), repository.genres(MediaType.TV))
    }

    @Test
    fun `the content locale follows the region and a refreshed language`() = runTest {
        assertEquals("en-US US", repository.contentLocale.first())

        region.value = "DE"
        assertEquals("en-US DE", repository.contentLocale.first())

        language = "de-DE"
        assertEquals("en-US DE", repository.contentLocale.first())
        repository.refreshLocale()
        assertEquals("de-DE DE", repository.contentLocale.first())
    }

    @Test
    fun `a page pages on until the last one and fails as a load error`() = runTest {
        var failing = false
        val source = MediaPagingSource(MediaType.MOVIE) { page ->
            if (failing) throw DataException(DataError.NO_INTERNET)
            MediaPageDto(results = listOf(MediaSummaryDto(id = page, title = "Page $page"), MediaSummaryDto()), totalPages = 2)
        }
        val pager = TestPager(PagingConfig(pageSize = 20), source)

        val first = assertIs<LoadResult.Page<Int, MediaSummary>>(pager.refresh())
        assertEquals(listOf("Page 1"), first.data.map { it.title })
        assertEquals(2, first.nextKey)
        assertNull(assertIs<LoadResult.Page<Int, MediaSummary>>(pager.append()).nextKey)

        failing = true
        val error = assertIs<LoadResult.Error<Int, MediaSummary>>(TestPager(PagingConfig(pageSize = 20), source).refresh())
        assertEquals(DataError.NO_INTERNET, assertIs<DataException>(error.throwable).error)
    }
}

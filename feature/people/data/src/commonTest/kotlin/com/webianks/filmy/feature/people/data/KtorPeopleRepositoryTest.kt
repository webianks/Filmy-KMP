package com.webianks.filmy.feature.people.data

import androidx.paging.PagingSource.LoadResult
import androidx.paging.testing.TestPager
import androidx.paging.PagingConfig
import com.webianks.filmy.core.domain.error.DataError
import com.webianks.filmy.core.domain.error.DataException
import com.webianks.filmy.core.model.ExternalIds
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.network.RequestLocale
import com.webianks.filmy.core.network.TmdbConfig
import com.webianks.filmy.core.network.createHttpClient
import com.webianks.filmy.feature.people.domain.CreditedTitle
import com.webianks.filmy.feature.people.domain.Person
import com.webianks.filmy.feature.people.domain.PersonCredit
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull

class KtorPeopleRepositoryTest {

    private object FakeLocale : RequestLocale {
        override suspend fun region() = "US"
        override suspend fun language() = "en-US"
    }

    // Answers by path; anything else is a 404.
    private val responses = mutableMapOf<String, String>()
    private val requested = mutableListOf<String>()

    private val client: HttpClient = createHttpClient(
        engine = MockEngine { request ->
            val path = request.url.encodedPath
            requested += path + (request.url.parameters["page"]?.let { "?page=$it" } ?: "")
            val body = responses[path]
            respond(
                body ?: "{}",
                if (body == null) HttpStatusCode.NotFound else HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType, "application/json"),
            )
        },
        config = TmdbConfig(accessToken = "token", isDebug = false),
        locale = FakeLocale,
    )
    private val repository = KtorPeopleRepository(client)

    @Test
    fun `a show's cast and crew come from its credits`() = runTest {
        responses["/3/tv/1399/credits"] = """
            {"cast": [{"id": 22970, "name": "Peter Dinklage", "character": "Tyrion"}],
             "crew": [{"id": 9813, "name": "David Benioff", "job": "Creator"}]}
        """

        val credits = repository.credits(1399, MediaType.TV)

        assertEquals(listOf("Tyrion"), credits.cast.map { it.character })
        assertEquals(listOf("Creator"), credits.crew.map { it.job })
    }

    @Test
    fun `a person's details keep blank fields out`() = runTest {
        responses["/3/person/287"] = """{"id": 287, "name": "Brad Pitt", "biography": "", "birthday": "1963-12-18", "homepage": " "}"""

        val details = repository.personDetails(287)

        assertEquals("Brad Pitt", details.name)
        assertEquals("1963-12-18", details.birthday)
        assertNull(details.biography)
        assertNull(details.homepage)
    }

    @Test
    fun `combined credits keep movies and shows and drop the rest`() = runTest {
        responses["/3/person/287/combined_credits"] = """
            {"cast": [
              {"id": 550, "media_type": "movie", "title": "Fight Club", "release_date": "1999-10-15", "character": "Tyler Durden"},
              {"id": 1, "media_type": "tv", "name": "Friends", "first_air_date": "1994-09-22", "episode_count": 4},
              {"id": 2, "media_type": "person"}
            ],
             "crew": [{"id": 3, "media_type": "movie", "title": "Moneyball", "job": "Producer", "department": "Production"}]}
        """

        val credits = repository.personCredits(287)

        assertEquals(
            listOf(
                PersonCredit(550, MediaType.MOVIE, "Fight Club", date = "1999-10-15", character = "Tyler Durden"),
                PersonCredit(1, MediaType.TV, "Friends", date = "1994-09-22", episodeCount = 4),
            ),
            credits.cast,
        )
        assertEquals(listOf("Producer"), credits.crew.map { it.role })
    }

    @Test
    fun `external ids and filmography come from the person's endpoints`() = runTest {
        responses["/3/person/287/external_ids"] = """{"imdb_id": "nm0000093", "twitter_id": ""}"""
        responses["/3/person/287/tv_credits"] = """{"cast": [{"id": 1, "name": "Friends", "poster_path": "/f.jpg", "first_air_date": "1994-09-22"}]}"""

        assertEquals(ExternalIds("nm0000093", null, null, null), repository.externalIds(287))
        assertEquals(listOf(CreditedTitle(1, "Friends", "/f.jpg", "1994-09-22")), repository.filmography(287, MediaType.TV))
    }

    @Test
    fun `a missing person is a DataException`() = runTest {
        val error = assertFailsWith<DataException> { repository.personDetails(404) }

        assertEquals(DataError.SERVER, error.error)
    }

    @Test
    fun `popular people page through until the last page`() = runTest {
        responses["/3/person/popular"] = """{"page": 1, "total_pages": 2, "results": [{"id": 287, "name": "Brad Pitt", "known_for_department": "Acting"}, {"name": "No id"}]}"""
        val pager = TestPager(PagingConfig(pageSize = 20), PopularPeoplePagingSource(client))

        val first = assertIs<LoadResult.Page<Int, Person>>(pager.refresh())
        assertEquals(listOf(Person(287, "Brad Pitt", null, "Acting")), first.data)
        assertNull(first.prevKey)
        assertEquals(2, first.nextKey)

        val second = assertIs<LoadResult.Page<Int, Person>>(pager.append())
        assertEquals(1, second.prevKey)
        assertNull(second.nextKey)
        assertEquals(listOf("/3/person/popular?page=1", "/3/person/popular?page=2"), requested)
    }

    @Test
    fun `a failed page is a load error`() = runTest {
        val result = TestPager(PagingConfig(pageSize = 20), PopularPeoplePagingSource(client)).refresh()

        val error = assertIs<LoadResult.Error<Int, Person>>(result).throwable
        assertEquals(DataError.SERVER, assertIs<DataException>(error).error)
    }
}

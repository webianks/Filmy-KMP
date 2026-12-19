package com.webianks.filmy.feature.details.data

import com.webianks.filmy.core.domain.error.DataException
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.model.ProductionCompany
import com.webianks.filmy.core.network.RequestLocale
import com.webianks.filmy.core.network.TmdbConfig
import com.webianks.filmy.core.network.createHttpClient
import com.webianks.filmy.feature.details.domain.ExternalScore
import com.webianks.filmy.feature.details.domain.Keyword
import com.webianks.filmy.feature.details.domain.SeasonSummary
import com.webianks.filmy.feature.details.domain.WatchProvider
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.Url
import io.ktor.http.headersOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class DetailsRepositoriesTest {

    private object FakeLocale : RequestLocale {
        override suspend fun region() = "US"
        override suspend fun language() = "en-US"
    }

    // Answers by host and path; anything else fails with a 500.
    private val responses = mutableMapOf<String, String>()
    private val requests = mutableListOf<Url>()
    private val authHeaders = mutableListOf<String?>()

    private val client = createHttpClient(
        engine = MockEngine { request ->
            requests += request.url
            authHeaders += request.headers[HttpHeaders.Authorization]
            val response = responses["${request.url.host}${request.url.encodedPath}"]
            respond(
                response ?: "{}",
                if (response == null) HttpStatusCode.InternalServerError else HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType, "application/json"),
            )
        },
        config = TmdbConfig(accessToken = "app-token", isDebug = false),
        locale = FakeLocale,
    )

    private val region = MutableStateFlow("DE")
    private val details = KtorDetailsRepository(client, region)
    private val ratings = KtorRatingsRepository(client, apiKey = "omdb-key")

    private fun tmdb(path: String, json: String) {
        responses["api.themoviedb.org/3/$path"] = json
    }

    @Test
    fun `a movie comes with its videos in English too`() = runTest {
        tmdb("movie/550", """{"id": 550, "title": "Fight Club", "imdb_id": "tt0137523",
            "videos": {"results": [{"key": "abc", "name": "Trailer", "site": "YouTube", "type": "Trailer"}]}}""")

        val movie = details.movie(550)

        assertEquals("Fight Club", movie.title)
        assertEquals(listOf("abc"), movie.videos.map { it.key })
        assertEquals("videos", requests.single().parameters["append_to_response"])
        assertEquals("en,null", requests.single().parameters["include_video_language"])
    }

    @Test
    fun `a show keeps its networks and numbered seasons`() = runTest {
        tmdb("tv/1399", """{"id": 1399, "name": "GoT", "episode_run_time": [0, 60],
            "networks": [{"id": 49, "name": "HBO", "logo_path": "/hbo.png", "origin_country": "US"}, {"name": "No id"}],
            "seasons": [{"id": 1, "season_number": 0, "name": "Specials", "episode_count": 3}, {"id": 2, "name": "No number"}]}""")

        val show = details.show(1399)

        assertEquals(60, show.episodeRunTime)
        assertEquals(listOf(ProductionCompany(49, "HBO", "/hbo.png", "US")), show.networks)
        assertEquals(listOf(SeasonSummary(1, 0, "Specials", 3, null, null)), show.seasons)
    }

    @Test
    fun `watch providers are the user's region's then the US's`() = runTest {
        tmdb("movie/550/watch/providers", """{"results": {
            "DE": {"link": "de-link", "flatrate": [{"provider_id": 8, "provider_name": "Netflix", "logo_path": "/n.png"}],
                   "buy": [{"provider_id": 8, "provider_name": "Netflix", "logo_path": "/n.png"}, {"provider_id": 2, "provider_name": "No logo"}]},
            "US": {"link": "us-link"}}}""")

        val germany = details.watchProviders(550, MediaType.MOVIE)
        assertEquals("de-link", germany?.link)
        assertEquals(listOf(WatchProvider(8, "Netflix", "/n.png")), germany?.providers)

        region.value = "FR"
        assertEquals("us-link", details.watchProviders(550, MediaType.MOVIE)?.link)

        tmdb("movie/550/watch/providers", """{"results": {"FR": {}}}""")
        assertNull(details.watchProviders(550, MediaType.MOVIE))
    }

    @Test
    fun `the certification is the region's first non-blank one`() = runTest {
        tmdb("movie/550/release_dates", """{"results": [
            {"iso_3166_1": "US", "release_dates": [{"certification": "R"}]},
            {"iso_3166_1": "DE", "release_dates": [{"certification": ""}, {"certification": "18"}]}]}""")
        tmdb("tv/1399/content_ratings", """{"results": [{"iso_3166_1": "US", "rating": "TV-MA"}]}""")

        assertEquals("18", details.certification(550, MediaType.MOVIE))
        assertEquals("TV-MA", details.certification(1399, MediaType.TV))
    }

    @Test
    fun `keywords come from either shape`() = runTest {
        tmdb("movie/550/keywords", """{"keywords": [{"id": 1, "name": "fight"}, {"id": 2, "name": ""}]}""")
        tmdb("tv/1399/keywords", """{"results": [{"id": 3, "name": "dragon"}]}""")

        assertEquals(listOf(Keyword(1, "fight")), details.keywords(550, MediaType.MOVIE))
        assertEquals(listOf(Keyword(3, "dragon")), details.keywords(1399, MediaType.TV))
    }

    @Test
    fun `a franchise lists its movies`() = runTest {
        tmdb("collection/10", """{"id": 10, "name": "Star Wars", "parts": [{"id": 11, "title": "A New Hope", "release_date": "1977-05-25"}, {"id": 12}]}""")

        val franchise = details.franchise(10)

        assertEquals(listOf("A New Hope"), franchise.parts.map { it.title })
        assertEquals(MediaType.MOVIE, franchise.parts.single().type)
    }

    @Test
    fun `OMDb ratings skip what OMDb doesn't have and send no TMDB token`() = runTest {
        responses["www.omdbapi.com/"] = """{"imdbID": "tt0137523", "Awards": "N/A", "tomatoURL": "https://rt",
            "Ratings": [{"Source": "Internet Movie Database", "Value": "8.8/10"}, {"Source": "Metacritic", "Value": "N/A"}]}"""

        val result = ratings.ratings("tt0137523")

        assertEquals(listOf(ExternalScore("Internet Movie Database", "8.8/10")), result.scores)
        assertNull(result.awards)
        assertEquals("https://rt", result.rottenTomatoesUrl)
        val request = requests.single()
        assertEquals("tt0137523", request.parameters["i"])
        assertEquals("omdb-key", request.parameters["apikey"])
        assertEquals("true", request.parameters["tomatoes"])
        assertNull(authHeaders.single())
    }

    @Test
    fun `episode ratings are keyed by episode number`() = runTest {
        responses["www.omdbapi.com/"] = """{"Episodes": [{"Episode": "1", "imdbRating": "8.9"}, {"Episode": "2", "imdbRating": "N/A"}, {"Episode": "x", "imdbRating": "7"}]}"""

        assertEquals(mapOf(1 to "8.9/10"), ratings.episodeRatings("tt0944947", 1))
        assertEquals("1", requests.single().parameters["Season"])
    }

    @Test
    fun `a failed call throws DataException`() = runTest {
        assertFailsWith<DataException> { details.season(1399, 1) }
    }
}

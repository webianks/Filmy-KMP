package com.webianks.filmy.core.data.lists

import com.webianks.filmy.core.data.FakeSessionStore
import com.webianks.filmy.core.datastore.UserAccess
import com.webianks.filmy.core.domain.error.DataError
import com.webianks.filmy.core.domain.error.DataException
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.model.Page
import com.webianks.filmy.core.model.UserList
import com.webianks.filmy.core.model.UserListItem
import com.webianks.filmy.core.network.RequestLocale
import com.webianks.filmy.core.network.TmdbConfig
import com.webianks.filmy.core.network.createHttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class KtorUserListsRepositoryTest {

    private object FakeLocale : RequestLocale {
        override suspend fun region() = "US"
        override suspend fun language() = "en-US"
    }

    private val requests = mutableListOf<HttpRequestData>()
    private val bodies = mutableListOf<String>()

    private fun repository(
        status: HttpStatusCode = HttpStatusCode.OK,
        response: String = "{}",
        access: UserAccess? = UserAccess(accessToken = "user-token", accountObjectId = "acc"),
    ) = KtorUserListsRepository(
        client = createHttpClient(
            engine = MockEngine { request ->
                requests += request
                bodies += request.body.toByteArray().decodeToString()
                respond(response, status, headersOf(HttpHeaders.ContentType, "application/json"))
            },
            config = TmdbConfig(accessToken = "app-token", isDebug = false),
            locale = FakeLocale,
        ),
        sessionStore = FakeSessionStore(sessionId = "session", userAccess = access),
    )

    private val lastRequest get() = requests.last()
    private val lastBody: JsonObject get() = Json.parseToJsonElement(bodies.last()).jsonObject

    @Test
    fun `lists are fetched for the account with the user's own token`() = runTest {
        val lists = repository(
            response = """
                {"page": 2, "total_pages": 3, "results": [
                  {"id": 8, "name": "Faves", "description": "", "number_of_items": 4, "poster_path": "/p.jpg"},
                  {"name": "No id"}
                ]}
            """.trimIndent(),
        ).getLists(page = 2)

        assertEquals("/4/account/acc/lists", lastRequest.url.encodedPath)
        assertEquals("2", lastRequest.url.parameters["page"])
        assertEquals("Bearer user-token", lastRequest.headers[HttpHeaders.Authorization])
        assertEquals(Page(listOf(UserList(8, "Faves", null, 4, "/p.jpg")), page = 2, totalPages = 3), lists)
    }

    @Test
    fun `list items hold movies and shows`() = runTest {
        val items = repository(
            response = """
                {"results": [
                  {"id": 550, "media_type": "movie", "title": "Fight Club", "release_date": "1999-10-15"},
                  {"id": 1399, "media_type": "tv", "name": "Game of Thrones", "first_air_date": "2011-04-17"},
                  {"media_type": "movie", "title": "No id"}
                ]}
            """.trimIndent(),
        ).getListItems(listId = 8)

        assertEquals("/4/list/8", lastRequest.url.encodedPath)
        assertEquals("1", lastRequest.url.parameters["page"])
        assertEquals(
            Page(
                listOf(
                    UserListItem(550, MediaType.MOVIE, "Fight Club", null, "1999-10-15"),
                    UserListItem(1399, MediaType.TV, "Game of Thrones", null, "2011-04-17"),
                ),
                page = 1,
                totalPages = 1,
            ),
            items,
        )
    }

    @Test
    fun `creating a list sends its language and returns it empty`() = runTest {
        val list = repository(response = """{"id": 42, "success": true}""").createList("Weekend")

        assertEquals(HttpMethod.Post, lastRequest.method)
        assertEquals("/4/list", lastRequest.url.encodedPath)
        assertEquals("\"Weekend\"", lastBody["name"].toString())
        assertEquals("\"en\"", lastBody["iso_639_1"].toString())
        assertEquals(UserList(42, "Weekend", null, 0, null), list)
    }

    @Test
    fun `a created list without an id is a server error`() = runTest {
        val error = assertFailsWith<DataException> {
            repository(response = """{"success": false}""").createList("Weekend")
        }

        assertEquals(DataError.SERVER, error.error)
    }

    @Test
    fun `deleting a list`() = runTest {
        repository().deleteList(8)

        assertEquals(HttpMethod.Delete, lastRequest.method)
        assertEquals("/4/list/8", lastRequest.url.encodedPath)
    }

    @Test
    fun `an item is in a list when TMDB finds it`() = runTest {
        assertTrue(repository().isInList(8, 1399, MediaType.TV))

        assertEquals("/4/list/8/item_status", lastRequest.url.encodedPath)
        assertEquals("1399", lastRequest.url.parameters["media_id"])
        assertEquals("tv", lastRequest.url.parameters["media_type"])
    }

    @Test
    fun `a 404 means the item is not in the list`() = runTest {
        assertFalse(repository(status = HttpStatusCode.NotFound).isInList(8, 550, MediaType.MOVIE))
    }

    @Test
    fun `other failures checking an item are errors`() = runTest {
        val error = assertFailsWith<DataException> {
            repository(status = HttpStatusCode.InternalServerError).isInList(8, 550, MediaType.MOVIE)
        }

        assertEquals(DataError.SERVER, error.error)
    }

    @Test
    fun `adding posts the item`() = runTest {
        val added = repository(
            response = """{"success": true, "results": [{"media_id": 550, "media_type": "movie", "success": true}]}""",
        ).addToList(8, 550, MediaType.MOVIE)

        assertTrue(added)
        assertEquals(HttpMethod.Post, lastRequest.method)
        assertEquals("/4/list/8/items", lastRequest.url.encodedPath)
        assertEquals("""{"items":[{"media_type":"movie","media_id":550}]}""", bodies.last())
    }

    @Test
    fun `an item TMDB rejects is not added`() = runTest {
        val added = repository(
            response = """{"success": true, "results": [{"media_id": 550, "media_type": "movie", "success": false}]}""",
        ).addToList(8, 550, MediaType.MOVIE)

        assertFalse(added)
    }

    @Test
    fun `removing deletes the item with a body`() = runTest {
        val removed = repository(response = """{"success": true}""").removeFromList(8, 1399, MediaType.TV)

        assertTrue(removed)
        assertEquals(HttpMethod.Delete, lastRequest.method)
        assertEquals("""{"items":[{"media_type":"tv","media_id":1399}]}""", bodies.last())
    }

    @Test
    fun `without the v4 access nothing is sent`() = runTest {
        assertFailsWith<IllegalStateException> { repository(access = null).getLists() }

        assertTrue(requests.isEmpty())
    }
}

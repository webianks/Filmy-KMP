package com.webianks.filmy.feature.account.data

import com.webianks.filmy.core.database.entity.ProfileEntity
import com.webianks.filmy.core.database.entity.StoredAvatar
import com.webianks.filmy.core.database.entity.StoredTmdbAvatar
import com.webianks.filmy.core.datastore.UserAccess
import com.webianks.filmy.core.domain.error.DataException
import com.webianks.filmy.core.network.RequestLocale
import com.webianks.filmy.core.network.TmdbConfig
import com.webianks.filmy.core.network.createHttpClient
import com.webianks.filmy.feature.account.domain.Profile
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AccountRepositoriesTest {

    private object FakeLocale : RequestLocale {
        override suspend fun region() = "US"
        override suspend fun language() = "en-US"
    }

    // Answers by "METHOD host/path"; anything else fails with a 500.
    private val responses = mutableMapOf<String, String>()
    private val calls = mutableListOf<String>()
    private val authHeaders = mutableMapOf<String, String?>()

    private val client = createHttpClient(
        engine = MockEngine { request ->
            val key = "${request.method.value} ${request.url.host}${request.url.encodedPath}"
            val body = request.body.toByteArray().decodeToString()
            calls += if (body.isEmpty()) key else "$key $body"
            authHeaders[key] = request.headers[HttpHeaders.Authorization]
            val response = responses[key]
            respond(
                response ?: "{}",
                if (response == null) HttpStatusCode.InternalServerError else HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType, "application/json"),
            )
        },
        config = TmdbConfig(accessToken = "app-token", isDebug = false),
        locale = FakeLocale,
    )

    private val sessionStore = FakeSessionStore()
    private val accountDao = FakeAccountDao()
    private val auth = KtorAuthRepository(client, sessionStore, accountDao)

    private fun signInResponses() {
        responses["POST api.themoviedb.org/4/auth/access_token"] = """{"access_token": "user-token", "account_id": "obj-1"}"""
        responses["POST api.themoviedb.org/3/authentication/session/convert/4"] = """{"session_id": "new-session"}"""
        responses["GET api.themoviedb.org/3/account"] =
            """{"id": 7, "name": "Ada", "username": "ada", "avatar": {"tmdb": {"avatar_path": "/a.png"}, "gravatar": {"hash": ""}}}"""
    }

    @Test
    fun `a request token is created on v4 with TMDB as the redirect`() = runTest {
        responses["POST api.themoviedb.org/4/auth/request_token"] = """{"request_token": "req"}"""

        assertEquals("req", auth.createRequestToken())
        assertEquals(
            listOf("""POST api.themoviedb.org/4/auth/request_token {"redirect_to":"https://www.themoviedb.org/"}"""),
            calls,
        )
    }

    @Test
    fun `signing in saves the session and profile and list access`() = runTest {
        signInResponses()

        auth.completeLogin("req")

        assertEquals("new-session", sessionStore.sessionId.value)
        assertEquals(UserAccess("user-token", "obj-1"), sessionStore.userAccess.value)
        assertEquals(Profile(7, "Ada", "ada", "/a.png", gravatarHash = null), auth.profile.first())
        assertEquals(
            listOf(
                """POST api.themoviedb.org/4/auth/access_token {"request_token":"req"}""",
                """POST api.themoviedb.org/3/authentication/session/convert/4 {"access_token":"user-token"}""",
                "GET api.themoviedb.org/3/account",
            ),
            calls,
        )
    }

    @Test
    fun `signing in again revokes the old session`() = runTest {
        signInResponses()
        responses["DELETE api.themoviedb.org/3/authentication/session"] = """{"success": true}"""
        sessionStore.sessionId.value = "old-session"

        auth.completeLogin("req")

        assertTrue("""DELETE api.themoviedb.org/3/authentication/session {"session_id":"old-session"}""" in calls)
        assertEquals("new-session", sessionStore.sessionId.value)
    }

    @Test
    fun `an unapproved token fails without signing in`() = runTest {
        assertFailsWith<DataException> { auth.completeLogin("req") }

        assertNull(sessionStore.sessionId.value)
        assertNull(sessionStore.userAccess.value)
    }

    @Test
    fun `signing out clears everything even when TMDB can't be reached`() = runTest {
        sessionStore.sessionId.value = "session"
        sessionStore.userAccess.value = UserAccess("user-token", "obj-1")
        accountDao.insert(ProfileEntity(id = 7))

        auth.logout()

        assertEquals(
            listOf(
                """DELETE api.themoviedb.org/3/authentication/session {"session_id":"session"}""",
                """DELETE api.themoviedb.org/4/auth/access_token {"access_token":"user-token"}""",
            ),
            calls,
        )
        assertNull(sessionStore.sessionId.value)
        assertNull(sessionStore.userAccess.value)
        assertNull(auth.profile.first())
    }

    @Test
    fun `a profile without a session is dropped`() = runTest {
        accountDao.insert(ProfileEntity(id = 7, avatar = StoredAvatar(tmdb = StoredTmdbAvatar("/a.png"))))
        sessionStore.sessionId.value = "session"
        auth.clearStaleProfile()
        assertEquals(7, auth.profile.first()?.id)

        sessionStore.sessionId.value = null
        auth.clearStaleProfile()
        assertNull(auth.profile.first())
    }

    @Test
    fun `onboarding gets today's trending posters`() = runTest {
        responses["GET api.themoviedb.org/3/trending/movie/day"] =
            """{"results": [{"poster_path": "/a.jpg"}, {"poster_path": null}, {"poster_path": "/b.jpg"}]}"""

        assertEquals(listOf("/a.jpg", "/b.jpg"), KtorOnboardingRepository(client).trendingPosterPaths())
    }

    @Test
    fun `the country comes from the IP lookup without TMDB's token`() = runTest {
        val onboarding = KtorOnboardingRepository(client)
        responses["GET ipwho.is/"] = """{"success": true, "country_code": "de"}"""
        assertEquals("DE", onboarding.detectCountry())
        assertNull(authHeaders["GET ipwho.is/"])

        responses["GET ipwho.is/"] = """{"success": false}"""
        assertNull(onboarding.detectCountry())

        responses.remove("GET ipwho.is/")
        assertNull(onboarding.detectCountry())
    }
}

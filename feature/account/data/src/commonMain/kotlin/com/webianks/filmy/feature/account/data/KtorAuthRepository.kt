package com.webianks.filmy.feature.account.data

import com.webianks.filmy.core.data.network.safeCall
import com.webianks.filmy.core.database.dao.AccountDao
import com.webianks.filmy.core.datastore.SessionStore
import com.webianks.filmy.core.datastore.UserAccess
import com.webianks.filmy.core.domain.crash_reporting.reportNonFatal
import com.webianks.filmy.core.domain.error.DataError
import com.webianks.filmy.core.domain.error.DataException
import com.webianks.filmy.feature.account.domain.AuthRepository
import com.webianks.filmy.feature.account.domain.Profile
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

internal class KtorAuthRepository(
    private val client: HttpClient,
    private val sessionStore: SessionStore,
    private val accountDao: AccountDao,
) : AuthRepository {

    override val profile: Flow<Profile?> = accountDao.getProfileFlow().map { it.firstOrNull()?.toModel() }

    override suspend fun createRequestToken(): String = safeCall {
        client.post("/4/auth/request_token") {
            contentType(ContentType.Application.Json)
            setBody(CreateRequestTokenDto(redirectTo = "https://www.themoviedb.org/"))
        }.body<AuthResponseDto>()
    }.requestToken ?: throw DataException(DataError.SERVER)

    override suspend fun completeLogin(requestToken: String) {
        val access = safeCall {
            client.post("/4/auth/access_token") {
                contentType(ContentType.Application.Json)
                setBody(RequestTokenDto(requestToken))
            }.body<AuthResponseDto>()
        }
        val accessToken = access.accessToken ?: throw DataException(DataError.SERVER)
        val accountObjectId = access.accountId ?: throw DataException(DataError.SERVER)

        val sessionId = safeCall {
            client.post("authentication/session/convert/4") {
                contentType(ContentType.Application.Json)
                setBody(AccessTokenDto(accessToken))
            }.body<AuthResponseDto>()
        }.sessionId ?: throw DataException(DataError.SERVER)

        // Signing in again over a session, to pick up list access, leaves the old one behind.
        val previousSessionId = sessionStore.sessionId.first()
        sessionStore.setSessionId(sessionId)
        if (previousSessionId != null && previousSessionId != sessionId) bestEffort { deleteSession(previousSessionId) }

        val account = safeCall {
            client.get("account") { parameter("session_id", sessionId) }.body<AccountDto>()
        }
        accountDao.insert(account.toEntity())
        // Last, so list access only ever appears alongside a complete sign-in.
        sessionStore.setUserAccess(UserAccess(accessToken, accountObjectId))
    }

    override suspend fun logout() {
        sessionStore.sessionId.first()?.let { bestEffort { deleteSession(it) } }
        sessionStore.userAccess.first()?.let { access ->
            bestEffort {
                client.delete("/4/auth/access_token") {
                    contentType(ContentType.Application.Json)
                    setBody(AccessTokenDto(access.accessToken))
                }
            }
        }
        accountDao.deleteAll()
        sessionStore.clear()
    }

    override suspend fun clearStaleProfile() {
        if (sessionStore.sessionId.first() == null) accountDao.deleteAll()
    }

    private suspend fun deleteSession(sessionId: String) {
        client.delete("authentication/session") {
            contentType(ContentType.Application.Json)
            setBody(SessionIdDto(sessionId))
        }
    }

    private suspend fun bestEffort(block: suspend () -> Unit) {
        try {
            safeCall { block() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.reportNonFatal()
        }
    }
}

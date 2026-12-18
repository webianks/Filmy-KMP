package com.webianks.filmy.core.data.session

import com.webianks.filmy.core.datastore.SessionStore
import com.webianks.filmy.core.datastore.UserAccess
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private class FakeSessionStore : SessionStore {
    override val sessionId = MutableStateFlow<String?>(null)
    override val userAccess = MutableStateFlow<UserAccess?>(null)

    override suspend fun setSessionId(sessionId: String?) {
        this.sessionId.value = sessionId
    }

    override suspend fun setUserAccess(userAccess: UserAccess?) {
        this.userAccess.value = userAccess
    }

    override suspend fun clear() {
        sessionId.value = null
        userAccess.value = null
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class DataStoreSessionRepositoryTest {

    private val store = FakeSessionStore()
    private val repository = DataStoreSessionRepository(store)

    @Test
    fun `signed out by default`() = runTest {
        assertFalse(repository.isLoggedIn.first())
        assertFalse(repository.canManageLists.first())
    }

    @Test
    fun `a session id signs in`() = runTest {
        store.setSessionId("session")

        assertTrue(repository.isLoggedIn.first())
        assertFalse(repository.canManageLists.first())
    }

    @Test
    fun `lists need the v4 user access`() = runTest {
        store.setSessionId("session")
        store.setUserAccess(UserAccess(accessToken = "token", accountObjectId = "account"))

        assertTrue(repository.canManageLists.first())
    }

    @Test
    fun `signing out turns both off`() = runTest {
        store.setSessionId("session")
        store.setUserAccess(UserAccess(accessToken = "token", accountObjectId = "account"))

        store.clear()

        assertFalse(repository.isLoggedIn.first())
        assertFalse(repository.canManageLists.first())
    }

    @Test
    fun `a new token for the same account does not re-emit`() = runTest {
        val values = mutableListOf<Boolean>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            repository.canManageLists.toList(values)
        }

        store.setUserAccess(UserAccess(accessToken = "one", accountObjectId = "account"))
        store.setUserAccess(UserAccess(accessToken = "two", accountObjectId = "account"))
        store.setUserAccess(null)

        assertEquals(listOf(false, true, false), values)
    }
}

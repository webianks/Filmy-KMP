package com.webianks.filmy.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SessionStoreTest {

    private val stores = TestDataStores()
    private lateinit var dataStore: DataStore<Preferences>

    @AfterTest
    fun deleteFiles() = stores.deleteAll()

    private fun TestScope.sessionStore(): SessionStore {
        dataStore = with(stores) { newDataStore() }
        return DataStoreSessionStore(dataStore)
    }

    @Test
    fun signedOutByDefault() = runTest {
        val store = sessionStore()

        assertNull(store.sessionId.first())
        assertNull(store.userAccess.first())
    }

    @Test
    fun keepsTheSessionAndUserAccess() = runTest {
        val store = sessionStore()

        store.setSessionId("session")
        store.setUserAccess(UserAccess(accessToken = "token", accountObjectId = "account"))

        assertEquals("session", store.sessionId.first())
        assertEquals(UserAccess("token", "account"), store.userAccess.first())
    }

    @Test
    fun userAccessNeedsBothValues() = runTest {
        val store = sessionStore()
        // Someone signed in before lists moved to v4 has neither; a half-written pair is no better.
        dataStore.edit { it[DataStoreSessionStore.Keys.USER_ACCESS_TOKEN] = "token" }

        assertNull(store.userAccess.first())
    }

    @Test
    fun clearSignsOut() = runTest {
        val store = sessionStore()
        store.setSessionId("session")
        store.setUserAccess(UserAccess("token", "account"))

        store.clear()

        assertNull(store.sessionId.first())
        assertNull(store.userAccess.first())
    }

    @Test
    fun theTokenStaysOutOfLogs() {
        assertEquals("UserAccess(accessToken=██, accountObjectId=account)", UserAccess("secret", "account").toString())
    }
}

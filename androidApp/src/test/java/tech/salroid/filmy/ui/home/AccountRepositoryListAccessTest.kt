package tech.salroid.filmy.ui.home

import app.cash.turbine.test
import com.webianks.filmy.core.datastore.UserAccess
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import tech.salroid.filmy.FakeSessionStore
import tech.salroid.filmy.data.local.model.account.TmdbListsResponse
import tech.salroid.filmy.data.network.AccountApiHelper

/**
 * Lists run on TMDB v4 with the user's own access token, stored separately
 * from the v3 session - these cover that storage and the gating around it.
 */
class AccountRepositoryListAccessTest {

    private val sessionStore = FakeSessionStore()
    private val accountApiHelper: AccountApiHelper = mockk()
    private val repository = AccountRepository(sessionStore, mockk(), accountApiHelper)

    @Test
    fun `list access needs both the user token and the v4 account id`() = runTest {
        assertFalse(repository.canManageLists())

        repository.storeUserAccessToken("token", null)
        assertFalse(repository.canManageLists())

        repository.storeUserAccessToken("token", "account-object-id")
        assertTrue(repository.canManageLists())
        assertEquals("token", repository.getUserAccessToken())
    }

    @Test
    fun `a session on its own does not grant list access`() = runTest {
        repository.storeSessionId("session")

        assertTrue(repository.isLoggedIn())
        assertFalse(repository.canManageLists())
    }

    @Test
    fun `clearing the token on logout removes list access`() = runTest {
        repository.storeUserAccessToken("token", "account-object-id")

        repository.storeUserAccessToken(null, null)

        assertFalse(repository.canManageLists())
        assertNull(repository.getUserAccessToken())
    }

    @Test
    fun `canManageListsFlow follows login and logout`() = runTest {
        repository.canManageListsFlow().test {
            assertFalse(awaitItem())

            repository.storeUserAccessToken("token", "account-object-id")
            assertTrue(awaitItem())

            // An unrelated change must not re-emit.
            repository.storeSessionId("session")

            repository.storeUserAccessToken(null, null)
            assertFalse(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `list calls are made with the stored token and account id`() = runTest {
        sessionStore.setUserAccess(UserAccess("token", "account-object-id"))
        val response = TmdbListsResponse()
        every { accountApiHelper.getLists("token", "account-object-id", 1) } returns flowOf(response)

        assertEquals(response, repository.getLists().first())
        verify { accountApiHelper.getLists("token", "account-object-id", 1) }
    }

    @Test
    fun `a list call without list access fails loudly instead of silently doing nothing`() = runTest {
        assertTrue(runCatching { repository.getLists().first() }.exceptionOrNull() is IllegalStateException)
        assertTrue(runCatching { repository.addToList(1, 550, isTv = false).first() }.exceptionOrNull() is IllegalStateException)
    }
}

package com.webianks.filmy.feature.account.presentation

import com.webianks.filmy.core.model.MediaDetails
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.model.ThemeMode
import com.webianks.filmy.core.model.UserList
import com.webianks.filmy.core.model.UserListItem
import com.webianks.filmy.core.ui.ImageConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.flow.Flow
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AccountViewModelsTest {

    private val auth = FakeAuth()
    private val lists = FakeLists()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.collect(flow: Flow<*>) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { flow.collect {} }
    }

    @Test
    fun `signing in opens TMDB's page and finishes on return`() = runTest {
        val viewModel = LoginViewModel(auth, FakeSession())
        collect(viewModel.profile)
        advanceUntilIdle()

        viewModel.login()
        advanceUntilIdle()
        assertTrue(viewModel.isAuthenticating.value)
        assertEquals("https://www.themoviedb.org/auth/access?request_token=req", viewModel.approvalUrl.value)

        viewModel.onApprovalPageOpened()
        viewModel.onReturnedFromApproval()
        advanceUntilIdle()

        assertNull(viewModel.approvalUrl.value)
        assertFalse(viewModel.isAuthenticating.value)
        assertEquals("Ada", viewModel.profile.value?.name)
        assertEquals(listOf("clearStaleProfile", "createRequestToken", "completeLogin req"), auth.calls)
    }

    @Test
    fun `a sign-in that fails at any step stops authenticating`() = runTest {
        auth.failing += "createRequestToken"
        val viewModel = LoginViewModel(auth, FakeSession())
        viewModel.login()
        advanceUntilIdle()
        assertFalse(viewModel.isAuthenticating.value)

        auth.failing.clear()
        auth.failing += "completeLogin req"
        viewModel.login()
        advanceUntilIdle()
        viewModel.onReturnedFromApproval()
        advanceUntilIdle()
        assertFalse(viewModel.isAuthenticating.value)

        viewModel.onReturnedFromApproval()
        advanceUntilIdle()
        assertEquals(1, auth.calls.count { it.startsWith("completeLogin") })
    }

    @Test
    fun `signing out ends with logging out false`() = runTest {
        val viewModel = LoginViewModel(auth, FakeSession())
        viewModel.logout()
        assertTrue(viewModel.isLoggingOut.value)
        advanceUntilIdle()

        assertFalse(viewModel.isLoggingOut.value)
        assertTrue("logout" in auth.calls)
    }

    @Test
    fun `settings change the theme and region`() = runTest {
        val settings = FakeSettings()
        val viewModel = SettingsViewModel(settings)
        collect(viewModel.themeMode)
        collect(viewModel.region)

        viewModel.setThemeMode(ThemeMode.Dark)
        viewModel.setRegion("IN")
        advanceUntilIdle()

        assertEquals(ThemeMode.Dark, viewModel.themeMode.value)
        assertEquals("IN", viewModel.region.value)
    }

    @Test
    fun `onboarding shows posters and the detected country then finishes`() = runTest {
        val settings = FakeSettings()
        val viewModel = OnboardingViewModel(FakeOnboarding(), settings)
        advanceUntilIdle()

        assertEquals(listOf(ImageConfig.BASE_URL + "/a.jpg"), viewModel.posterUrls.value)
        assertEquals("DE", viewModel.detectedCountry.value)
        assertEquals(settings.region.value, viewModel.storedRegion.value)

        viewModel.complete("AT")
        assertEquals("AT", settings.region.value)
        assertTrue(settings.isOnboarded.value)
    }

    @Test
    fun `onboarding works without posters`() = runTest {
        val viewModel = OnboardingViewModel(FakeOnboarding(posters = null, country = null), FakeSettings())
        advanceUntilIdle()

        assertEquals(emptyList<String>(), viewModel.posterUrls.value)
        assertNull(viewModel.detectedCountry.value)
    }

    @Test
    fun `a collection removal TMDB refuses is put back`() = runTest {
        val library = FakeLibrary()
        val sync = FakeSync(accepts = false)
        val viewModel = CollectionsViewModel(library, sync, FakeAuth())
        val movie = MediaDetails(550, MediaType.MOVIE, watched = true, watchlist = true)

        viewModel.removeWatched(movie)
        advanceUntilIdle()

        assertEquals(listOf(movie.copy(watched = false), movie), library.saved)
    }

    @Test
    fun `collections sync each time someone signs in`() = runTest {
        val auth = FakeAuth()
        val sync = FakeSync()
        val viewModel = CollectionsViewModel(FakeLibrary(), sync, auth)
        advanceUntilIdle()
        assertEquals(0, sync.syncs)

        auth.completeLogin("req")
        advanceUntilIdle()
        assertEquals(1, sync.syncs)

        auth.logout()
        advanceUntilIdle()
        auth.completeLogin("req")
        advanceUntilIdle()
        assertEquals(2, sync.syncs)
        assertFalse(viewModel.isSyncing.value)
    }

    @Test
    fun `my lists load with a preview of their titles`() = runTest {
        lists.lists += listOf(UserList(1, "Faves", null, 3, null), UserList(2, "Empty", null, 0, null))
        lists.items[1] = listOf("A", "", "B").mapIndexed { i, t -> UserListItem(i, MediaType.MOVIE, t, null, null) }
        lists.pageSize = 10
        val viewModel = MyListsViewModel(lists, FakeSession())
        advanceUntilIdle()

        assertEquals(listOf(1, 2), viewModel.userLists.value.map { it.id })
        assertEquals(mapOf(1 to listOf("A", "B")), viewModel.itemPreviews.value)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun `without list access nothing is asked of TMDB`() = runTest {
        MyListsViewModel(lists, FakeSession(canManageLists = false)).createList("New")
        advanceUntilIdle()

        assertEquals(emptyList<String>(), lists.calls)
    }

    @Test
    fun `a new list is added and a failed delete is put back`() = runTest {
        lists.lists += UserList(1, "Faves", null, 0, null)
        lists.failing += "deleteList 1"
        val viewModel = MyListsViewModel(lists, FakeSession())
        advanceUntilIdle()

        viewModel.createList("New")
        advanceUntilIdle()
        viewModel.deleteList(1)
        assertEquals(listOf(99), viewModel.userLists.value.map { it.id })
        advanceUntilIdle()

        assertEquals(listOf(1, 99), viewModel.userLists.value.map { it.id })
    }

    @Test
    fun `a list loads every page and removes items`() = runTest {
        lists.items[5] = (1..5).map { UserListItem(it, MediaType.MOVIE, "T$it", null, null) }
        val viewModel = ListDetailsViewModel(5, lists, FakeSession())
        advanceUntilIdle()
        assertEquals((1..5).toList(), viewModel.items.value.map { it.id })
        assertEquals(3, lists.calls.count { it.startsWith("getListItems 5") })

        viewModel.removeItem(viewModel.items.value.first())
        advanceUntilIdle()
        assertEquals((2..5).toList(), viewModel.items.value.map { it.id })
        assertTrue("removeFromList 5 1" in lists.calls)
    }
}

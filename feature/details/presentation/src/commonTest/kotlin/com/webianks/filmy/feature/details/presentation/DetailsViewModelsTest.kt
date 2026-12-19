package com.webianks.filmy.feature.details.presentation

import com.webianks.filmy.core.model.MediaDetails
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.model.ExternalIds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DetailsViewModelsTest {

    private val details = FakeDetails()
    private val ratings = FakeRatings()
    private val sync = FakeSync()
    private val lists = FakeLists()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.collect(flow: Flow<*>) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { flow.collect {} }
    }

    private fun movieViewModel(library: FakeLibrary = FakeLibrary(), session: FakeSession = FakeSession()) =
        MediaDetailsViewModel(550, MediaType.MOVIE, details, ratings, library, sync, session, lists)

    @Test
    fun `a movie loads every part and asks OMDb once`() = runTest {
        val viewModel = movieViewModel()
        collect(viewModel.uiState)
        advanceUntilIdle()

        val state = viewModel.uiState.value!!
        assertEquals("Fight Club", state.title)
        assertEquals("R", state.certification)
        assertEquals(listOf("Similar"), state.similar.map { it.title })
        assertEquals("Great", state.reviews.single().content)
        assertEquals(MAX_BACKDROPS, state.backdropImages.size)
        assertEquals(RatingSource.IMDB, state.ratings.last().source)
        assertEquals(listOf("tt0137523"), ratings.requested)
        assertFalse(viewModel.isError.value)
    }

    @Test
    fun `offline with nothing saved is an error`() = runTest {
        details.offline = true
        val viewModel = movieViewModel()
        collect(viewModel.uiState)
        advanceUntilIdle()

        assertTrue(viewModel.isError.value)
        assertNull(viewModel.uiState.value)
    }

    @Test
    fun `offline with the title saved shows the saved one`() = runTest {
        details.offline = true
        val viewModel = movieViewModel(FakeLibrary(MediaDetails(550, MediaType.MOVIE, title = "Saved", watched = true)))
        collect(viewModel.uiState)
        advanceUntilIdle()

        assertFalse(viewModel.isError.value)
        assertEquals("Saved", viewModel.uiState.value?.title)
    }

    @Test
    fun `a saved title is refreshed and keeps what the user set`() = runTest {
        val library = FakeLibrary(MediaDetails(550, MediaType.MOVIE, title = "Old", watchlist = true, userRating = 7f))
        movieViewModel(library)
        advanceUntilIdle()

        val saved = library.getItem(550, MediaType.MOVIE)!!
        assertEquals("Fight Club", saved.title)
        assertTrue(saved.watchlist)
        assertEquals(7f, saved.userRating)
    }

    @Test
    fun `a watched toggle TMDB refuses is undone and announced`() = runTest {
        sync.accepts = false
        val library = FakeLibrary()
        val viewModel = movieViewModel(library)
        val changes = mutableListOf<CollectionChange>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.collectionChanges.collect { changes += it } }
        advanceUntilIdle()

        viewModel.toggleWatched()
        advanceUntilIdle()

        assertTrue(sync.pushed.single().watched)
        assertNull(library.getItem(550, MediaType.MOVIE))
        assertEquals(
            listOf(CollectionChange(LibraryCollection.WATCHED, true), CollectionChange(LibraryCollection.WATCHED, false)),
            changes,
        )
    }

    @Test
    fun `a rating is saved and put back if TMDB refuses it`() = runTest {
        val library = FakeLibrary(MediaDetails(550, MediaType.MOVIE, title = "Fight Club", userRating = 6f))
        val viewModel = movieViewModel(library)
        advanceUntilIdle()

        viewModel.rate(9f)
        advanceUntilIdle()
        assertEquals(9f, library.getItem(550, MediaType.MOVIE)?.userRating)

        sync.accepts = false
        viewModel.rate(null)
        advanceUntilIdle()
        assertEquals(9f, library.getItem(550, MediaType.MOVIE)?.userRating)
    }

    @Test
    fun `lists show membership and a refused change is undone`() = runTest {
        val viewModel = movieViewModel()
        collect(viewModel.uiState)
        advanceUntilIdle()

        viewModel.loadUserLists()
        advanceUntilIdle()
        assertEquals(mapOf(1 to true, 2 to false), viewModel.listMembership.value)
        assertTrue(viewModel.uiState.value!!.isInList)

        lists.accepts = false
        viewModel.toggleListMembership(1)
        assertEquals(1, viewModel.userLists.value.first().itemCount)
        assertEquals(setOf(1), viewModel.pendingListIds.value)
        advanceUntilIdle()

        assertEquals(true, viewModel.listMembership.value[1])
        assertEquals(2, viewModel.userLists.value.first().itemCount)
        assertEquals(emptySet<Int>(), viewModel.pendingListIds.value)
    }

    @Test
    fun `a new list gets this title`() = runTest {
        val viewModel = movieViewModel()
        advanceUntilIdle()

        viewModel.createList("Cult")
        advanceUntilIdle()

        assertEquals(true, viewModel.listMembership.value[9])
        assertEquals(1, viewModel.userLists.value.single { it.id == 9 }.itemCount)
    }

    @Test
    fun `without list access lists aren't loaded`() = runTest {
        val viewModel = movieViewModel(session = FakeSession(canManageLists = false))
        viewModel.loadUserLists()
        viewModel.createList("Cult")
        advanceUntilIdle()

        assertEquals(emptyList<Any>(), viewModel.userLists.value)
    }

    @Test
    fun `a season gets its episode ratings through the show's IMDb id`() = runTest {
        details.externalIds = ExternalIds("tt0944947", null, null, null)
        val viewModel = SeasonViewModel(1399, 1, details, ratings)
        advanceUntilIdle()

        assertEquals("Season 1", viewModel.season.value?.name)
        assertEquals(mapOf(1 to "8.9/10"), viewModel.episodeRatings.value)
        assertEquals("link", viewModel.watchProviders.value?.link)
        assertEquals(listOf("tt0944947/1"), ratings.requested)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun `the gallery and franchise load their parts`() = runTest {
        val gallery = GalleryViewModel(550, MediaType.MOVIE, details)
        val franchise = FranchiseViewModel(10, details)
        advanceUntilIdle()

        assertEquals(10, gallery.images.value?.backdrops?.size)
        assertEquals("Star Wars", franchise.franchise.value?.name)
        assertFalse(franchise.isLoading.value)
    }
}

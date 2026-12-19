package com.webianks.filmy.feature.browse.presentation

import com.webianks.filmy.core.model.Genre
import com.webianks.filmy.core.model.MediaDetails
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.ui.component.QuickActionState
import com.webianks.filmy.feature.browse.domain.DiscoverFilters
import com.webianks.filmy.feature.browse.domain.MovieCategory
import com.webianks.filmy.feature.browse.domain.ShowCategory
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

@OptIn(ExperimentalCoroutinesApi::class)
class BrowseViewModelsTest {

    private val browse = FakeBrowseRepository()
    private val library = FakeLibrary()
    private val sync = FakeSync()
    private val fightClub = MediaPreview(550, MediaType.MOVIE, "Fight Club", "/fc.jpg", "url", "")

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.collect(flow: Flow<*>) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { flow.collect {} }
    }

    @Test
    fun `movies start on trending and switch with the category`() = runTest {
        val viewModel = MoviesViewModel(browse, library, sync)
        collect(viewModel.movies)
        advanceUntilIdle()

        viewModel.onCategorySelected(MovieCategory.TOP_RATED)
        advanceUntilIdle()

        assertEquals(listOf("movies TRENDING", "movies TOP_RATED"), browse.requests)
    }

    @Test
    fun `shows load again when the region or language changes`() = runTest {
        val viewModel = ShowsViewModel(browse, library, sync)
        collect(viewModel.shows)
        advanceUntilIdle()

        browse.contentLocale.value = "de-DE DE"
        advanceUntilIdle()

        assertEquals(listOf("shows TRENDING", "shows TRENDING"), browse.requests)
    }

    @Test
    fun `starting the screen reads the language again`() = runTest {
        MoviesViewModel(browse, library, sync).onScreenStarted()

        assertEquals(1, browse.refreshes)
    }

    @Test
    fun `the quick action state comes from the library`() = runTest {
        val viewModel = MoviesViewModel(browse, library, sync)
        assertEquals(QuickActionState(isWatchlisted = false, isWatched = false), viewModel.quickActionState(fightClub))

        library.items[550 to MediaType.MOVIE] = MediaDetails(550, MediaType.MOVIE, watched = true)
        assertEquals(QuickActionState(isWatchlisted = false, isWatched = true), viewModel.quickActionState(fightClub))
    }

    @Test
    fun `a quick toggle keeps the saved details and is pushed to TMDB`() = runTest {
        library.items[550 to MediaType.MOVIE] = MediaDetails(550, MediaType.MOVIE, overview = "Mischief", watched = true)
        val viewModel = MoviesViewModel(browse, library, sync)

        viewModel.toggleWatchlist(fightClub)
        advanceUntilIdle()

        val before = MediaDetails(550, MediaType.MOVIE, title = "Fight Club", overview = "Mischief", posterPath = "/fc.jpg", watched = true)
        val after = before.copy(watchlist = true)
        assertEquals(listOf<Pair<MediaDetails, MediaDetails?>>(after to before), sync.pushed)
        assertEquals(after, library.items[550 to MediaType.MOVIE])
    }

    @Test
    fun `a quick toggle TMDB refuses is put back`() = runTest {
        sync.accepts = false
        val viewModel = ShowsViewModel(browse, library, sync)
        val show = fightClub.copy(id = 1399, type = MediaType.TV, title = "Game of Thrones")

        viewModel.toggleWatched(show)
        advanceUntilIdle()

        assertEquals(listOf(true, false), library.saved.map { it.watched })
        assertEquals(false, library.items[1399 to MediaType.TV]?.watched)
    }

    @Test
    fun `discover loads the type's genres and starts from a keyword`() = runTest {
        val viewModel = DiscoverViewModel(MediaType.TV, keywordId = 9715, keywordName = "superhero", browse = browse)
        collect(viewModel.results)
        advanceUntilIdle()

        val filters = DiscoverFilters(keywordId = 9715, keywordName = "superhero")
        assertEquals(filters, viewModel.filters.value)
        assertEquals(listOf(Genre(18, "Drama")), viewModel.genres.value)
        assertEquals(setOf("genres TV", "discover TV $filters"), browse.requests.toSet())
    }

    @Test
    fun `discover loads again with new filters and works without genres`() = runTest {
        browse.genresFail = true
        val viewModel = DiscoverViewModel(MediaType.MOVIE, keywordId = null, keywordName = null, browse = browse)
        collect(viewModel.results)
        advanceUntilIdle()

        viewModel.applyFilters(DiscoverFilters(year = 1999))
        advanceUntilIdle()

        assertEquals(emptyList<Genre>(), viewModel.genres.value)
        assertEquals(
            listOf("discover MOVIE ${DiscoverFilters()}", "discover MOVIE ${DiscoverFilters(year = 1999)}"),
            browse.requests.filter { it.startsWith("discover") },
        )
    }
}

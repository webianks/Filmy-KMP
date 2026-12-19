package com.webianks.filmy.feature.search.presentation

import com.webianks.filmy.core.domain.error.DataError
import com.webianks.filmy.core.domain.error.DataException
import com.webianks.filmy.core.ui.ImageConfig
import com.webianks.filmy.core.ui.model.SearchPreview
import com.webianks.filmy.core.ui.toUserMessage
import com.webianks.filmy.feature.search.domain.RecentSearchesRepository
import com.webianks.filmy.feature.search.domain.SearchRepository
import com.webianks.filmy.feature.search.domain.SearchResult
import com.webianks.filmy.feature.search.domain.SearchResultType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private class FakeSearchRepository : SearchRepository {
        val queries = mutableListOf<String>()
        var results: List<SearchResult> = emptyList()
        var failure: Exception? = null

        override suspend fun search(query: String): List<SearchResult> {
            queries += query
            delay(100)
            failure?.let { throw it }
            return results
        }
    }

    private class FakeRecentSearches : RecentSearchesRepository {
        override val recentSearches = MutableStateFlow(listOf<String>())
        override suspend fun add(query: String) { recentSearches.value = listOf(query) + recentSearches.value }
        override suspend fun remove(query: String) { recentSearches.value -= query }
        override suspend fun clear() { recentSearches.value = emptyList() }
    }

    private val search = FakeSearchRepository()
    private val recent = FakeRecentSearches()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.statesOf(viewModel: SearchViewModel): List<SearchScreenState> {
        val states = mutableListOf<SearchScreenState>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.toList(states) }
        return states
    }

    @Test
    fun `a query is searched 300 ms after typing stops`() = runTest {
        search.results = listOf(SearchResult(11, SearchResultType.MOVIE, "Star Wars", "/sw.jpg", null))
        val viewModel = SearchViewModel(search, recent)
        val states = statesOf(viewModel)

        viewModel.onSearchQueryChange("star")
        advanceTimeBy(299)
        runCurrent()
        assertEquals(emptyList(), search.queries)

        advanceUntilIdle()
        assertEquals(
            listOf(
                SearchScreenState.Idle,
                SearchScreenState.Loading,
                SearchScreenState.Success(
                    listOf(SearchPreview(11, "Star Wars", ImageConfig.BASE_URL + "/sw.jpg", "", "movie")),
                ),
            ),
            states,
        )
    }

    @Test
    fun `only the last of quickly typed queries is searched`() = runTest {
        val viewModel = SearchViewModel(search, recent)
        statesOf(viewModel)

        viewModel.onSearchQueryChange("s")
        advanceTimeBy(100)
        viewModel.onSearchQueryChange("st")
        advanceTimeBy(100)
        viewModel.onSearchQueryChange("star")
        advanceUntilIdle()

        assertEquals(listOf("star"), search.queries)
    }

    @Test
    fun `a blank query goes back to idle without searching`() = runTest {
        val viewModel = SearchViewModel(search, recent)
        val states = statesOf(viewModel)

        viewModel.onSearchQueryChange("star")
        advanceUntilIdle()
        viewModel.onSearchQueryChange("  ")
        advanceUntilIdle()

        assertEquals(listOf("star"), search.queries)
        assertEquals(SearchScreenState.Idle, states.last())
    }

    @Test
    fun `a failed search shows the error's message`() = runTest {
        search.failure = DataException(DataError.NO_INTERNET)
        val viewModel = SearchViewModel(search, recent)
        val states = statesOf(viewModel)

        viewModel.onSearchQueryChange("star")
        advanceUntilIdle()

        assertEquals(SearchScreenState.Error(DataException(DataError.NO_INTERNET).toUserMessage()), states.last())
    }

    @Test
    fun `recent searches are added and removed and cleared but blank ones are ignored`() = runTest {
        val viewModel = SearchViewModel(search, recent)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.recentSearches.collect {} }

        viewModel.commitSearch("dune")
        viewModel.commitSearch(" ")
        viewModel.commitSearch("alien")
        advanceUntilIdle()
        assertEquals(listOf("alien", "dune"), viewModel.recentSearches.value)

        viewModel.removeRecentSearch("alien")
        advanceUntilIdle()
        assertEquals(listOf("dune"), viewModel.recentSearches.value)

        viewModel.clearRecentSearches()
        advanceUntilIdle()
        assertEquals(emptyList(), viewModel.recentSearches.value)
    }

    @Test
    fun `each kind of result keeps the media type the screens route on`() {
        val previews = SearchResultType.entries.map { SearchResult(1, it, "t", null, null).toPreview().mediaType }

        assertEquals(listOf("movie", "tv", "person"), previews)
    }
}

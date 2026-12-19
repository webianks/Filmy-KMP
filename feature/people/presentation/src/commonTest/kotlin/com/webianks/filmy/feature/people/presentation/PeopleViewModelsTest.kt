package com.webianks.filmy.feature.people.presentation

import androidx.paging.PagingData
import com.webianks.filmy.core.domain.error.DataError
import com.webianks.filmy.core.domain.error.DataException
import com.webianks.filmy.core.model.Credits
import com.webianks.filmy.core.model.ExternalIds
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.ui.toUserMessage
import com.webianks.filmy.feature.people.domain.CreditedTitle
import com.webianks.filmy.feature.people.domain.PeopleRepository
import com.webianks.filmy.feature.people.domain.Person
import com.webianks.filmy.feature.people.domain.PersonCredit
import com.webianks.filmy.feature.people.domain.PersonCredits
import com.webianks.filmy.feature.people.domain.PersonDetails
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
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
class PeopleViewModelsTest {

    private class FakePeopleRepository : PeopleRepository {
        val failing = mutableSetOf<String>()
        val people = listOf(Person(287, "Brad Pitt", null, "Acting"))
        val details = PersonDetails(287, "Brad Pitt", null, null, null, null, null, "Acting", null, null)
        var personCredits = PersonCredits()
        val ids = ExternalIds("nm0000093", null, null, null)
        val calls = mutableListOf<String>()

        private fun <T> answer(call: String, value: T): T {
            calls += call
            if (call in failing) throw DataException(DataError.NO_INTERNET)
            return value
        }

        override fun popularPeople(): Flow<PagingData<Person>> {
            calls += "popularPeople"
            return flowOf(PagingData.from(people))
        }
        override suspend fun credits(mediaId: Int, type: MediaType) = answer("credits", Credits(emptyList(), emptyList()))
        override suspend fun personDetails(personId: Int) = answer("details", details)
        override suspend fun personCredits(personId: Int) = answer("personCredits", personCredits)
        override suspend fun externalIds(personId: Int) = answer("externalIds", ids)
        override suspend fun filmography(personId: Int, type: MediaType) =
            answer("filmography", listOf(CreditedTitle(1, "Friends", null, null)))
    }

    private val repository = FakePeopleRepository()
    private val offline = ContentState.Error(DataException(DataError.NO_INTERNET).toUserMessage())

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `popular people are asked for once and cached`() = runTest {
        val viewModel = PeopleViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.people.collect {} }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.people.collect {} }
        advanceUntilIdle()

        assertEquals(listOf("popularPeople"), repository.calls)
    }

    @Test
    fun `a cast list loads and can be retried after failing`() = runTest {
        repository.failing += "credits"
        val viewModel = CastCrewViewModel(1399, MediaType.TV, repository)
        assertEquals(ContentState.Loading, viewModel.state.value)
        advanceUntilIdle()
        assertEquals(offline, viewModel.state.value)

        repository.failing.clear()
        viewModel.retry()
        advanceUntilIdle()

        assertEquals(ContentState.Success(Credits(emptyList(), emptyList())), viewModel.state.value)
    }

    @Test
    fun `a person's page ranks what they're known for and has their ids`() = runTest {
        val cameo = PersonCredit(1, MediaType.MOVIE, "Cameo", character = "Brad Pitt", voteCount = 9000)
        val lead = PersonCredit(2, MediaType.MOVIE, "Fight Club", character = "Tyler Durden", voteCount = 100)
        repository.personCredits = PersonCredits(cast = listOf(cameo, lead))
        val viewModel = PersonDetailsViewModel(287, repository)
        advanceUntilIdle()

        assertEquals(
            ContentState.Success(PersonPage(repository.details, knownFor = listOf(lead, cameo), externalIds = repository.ids)),
            viewModel.state.value,
        )
    }

    @Test
    fun `a person's page still shows without credits or ids`() = runTest {
        repository.failing += setOf("personCredits", "externalIds")
        val viewModel = PersonDetailsViewModel(287, repository)
        advanceUntilIdle()

        assertEquals(
            ContentState.Success(PersonPage(repository.details, knownFor = emptyList(), externalIds = null)),
            viewModel.state.value,
        )
    }

    @Test
    fun `a person's page fails without the details`() = runTest {
        repository.failing += "details"
        val viewModel = PersonDetailsViewModel(287, repository)
        advanceUntilIdle()

        assertEquals(offline, viewModel.state.value)
    }

    @Test
    fun `a filmography loads the person's titles`() = runTest {
        val viewModel = FilmographyViewModel(287, MediaType.TV, repository)
        advanceUntilIdle()

        assertEquals(ContentState.Success(listOf(CreditedTitle(1, "Friends", null, null))), viewModel.state.value)
    }
}

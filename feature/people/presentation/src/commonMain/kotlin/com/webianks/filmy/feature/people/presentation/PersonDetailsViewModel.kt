package com.webianks.filmy.feature.people.presentation

import androidx.lifecycle.ViewModel
import com.webianks.filmy.core.domain.crash_reporting.reportNonFatal
import com.webianks.filmy.core.model.ExternalIds
import com.webianks.filmy.feature.people.domain.PeopleRepository
import com.webianks.filmy.feature.people.domain.PersonCredit
import com.webianks.filmy.feature.people.domain.PersonDetails
import com.webianks.filmy.feature.people.domain.rankKnownFor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PersonPage(
    val details: PersonDetails,
    val knownFor: List<PersonCredit>,
    val externalIds: ExternalIds?,
)

// A person's page. Only the details are required: without credits or ids the page shows less.
class PersonDetailsViewModel(
    private val personId: Int,
    private val repository: PeopleRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<ContentState<PersonPage>>(ContentState.Loading)
    val state: StateFlow<ContentState<PersonPage>> = _state.asStateFlow()

    private var job: Job? = null

    init {
        retry()
    }

    fun retry() {
        job?.cancel()
        job = load(_state) {
            coroutineScope {
                val credits = async { optional { repository.personCredits(personId) } }
                val externalIds = async { optional { repository.externalIds(personId) } }
                val details = repository.personDetails(personId)
                PersonPage(
                    details = details,
                    knownFor = credits.await()
                        ?.let { rankKnownFor(it, details.name, details.knownForDepartment) }
                        .orEmpty(),
                    externalIds = externalIds.await(),
                )
            }
        }
    }

    private suspend fun <T> optional(block: suspend () -> T): T? = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        e.reportNonFatal()
        null
    }
}

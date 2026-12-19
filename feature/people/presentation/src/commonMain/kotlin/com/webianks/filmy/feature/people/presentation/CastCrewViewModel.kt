package com.webianks.filmy.feature.people.presentation

import androidx.lifecycle.ViewModel
import com.webianks.filmy.core.model.Credits
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.feature.people.domain.PeopleRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// The full cast and crew of a movie or show.
class CastCrewViewModel(
    private val mediaId: Int,
    private val type: MediaType,
    private val repository: PeopleRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<ContentState<Credits>>(ContentState.Loading)
    val state: StateFlow<ContentState<Credits>> = _state.asStateFlow()

    private var job: Job? = null

    init {
        retry()
    }

    fun retry() {
        job?.cancel()
        job = load(_state) { repository.credits(mediaId, type) }
    }
}

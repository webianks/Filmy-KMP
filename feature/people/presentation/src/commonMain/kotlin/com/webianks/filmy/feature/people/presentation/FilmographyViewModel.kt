package com.webianks.filmy.feature.people.presentation

import androidx.lifecycle.ViewModel
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.feature.people.domain.CreditedTitle
import com.webianks.filmy.feature.people.domain.PeopleRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Every movie or show a person acted in.
class FilmographyViewModel(
    private val personId: Int,
    private val type: MediaType,
    private val repository: PeopleRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<ContentState<List<CreditedTitle>>>(ContentState.Loading)
    val state: StateFlow<ContentState<List<CreditedTitle>>> = _state.asStateFlow()

    private var job: Job? = null

    init {
        retry()
    }

    fun retry() {
        job?.cancel()
        job = load(_state) { repository.filmography(personId, type) }
    }
}

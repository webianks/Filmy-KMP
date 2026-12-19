package com.webianks.filmy.feature.people.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.webianks.filmy.feature.people.domain.PeopleRepository
import com.webianks.filmy.feature.people.domain.Person
import kotlinx.coroutines.flow.Flow

class PeopleViewModel(repository: PeopleRepository) : ViewModel() {
    val people: Flow<PagingData<Person>> = repository.popularPeople().cachedIn(viewModelScope)
}

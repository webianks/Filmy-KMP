package com.webianks.filmy.feature.details.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.webianks.filmy.feature.details.domain.DetailsRepository
import com.webianks.filmy.feature.details.domain.Franchise
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FranchiseViewModel(
    private val franchiseId: Int,
    private val details: DetailsRepository,
) : ViewModel() {

    private val _franchise = MutableStateFlow<Franchise?>(null)
    val franchise: StateFlow<Franchise?> = _franchise.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _isLoading.value = true
            attempt { details.franchise(franchiseId) }?.let { _franchise.value = it }
            _isLoading.value = false
        }
    }
}

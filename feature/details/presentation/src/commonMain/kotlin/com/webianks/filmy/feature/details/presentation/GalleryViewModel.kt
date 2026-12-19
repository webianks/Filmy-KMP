package com.webianks.filmy.feature.details.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.feature.details.domain.DetailsRepository
import com.webianks.filmy.feature.details.domain.MediaImages
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GalleryViewModel(
    private val id: Int,
    private val type: MediaType,
    private val details: DetailsRepository,
) : ViewModel() {

    private val _images = MutableStateFlow<MediaImages?>(null)
    val images: StateFlow<MediaImages?> = _images.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _isLoading.value = true
            attempt { details.images(id, type) }?.let { _images.value = it }
            _isLoading.value = false
        }
    }
}

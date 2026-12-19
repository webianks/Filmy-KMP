package com.webianks.filmy.feature.search.presentation

import com.webianks.filmy.core.ui.model.SearchPreview
import org.jetbrains.compose.resources.StringResource

sealed interface SearchScreenState {
    data object Idle : SearchScreenState
    data object Loading : SearchScreenState
    data class Success(val previews: List<SearchPreview>) : SearchScreenState
    data class Error(val message: StringResource) : SearchScreenState
}

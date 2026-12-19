package com.webianks.filmy.feature.people.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.webianks.filmy.core.domain.crash_reporting.reportNonFatal
import com.webianks.filmy.core.ui.toUserMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource

sealed interface ContentState<out T> {
    data object Loading : ContentState<Nothing>
    data class Success<T>(val content: T) : ContentState<T>
    data class Error(val message: StringResource) : ContentState<Nothing>
}

internal fun <T> ViewModel.load(
    state: MutableStateFlow<ContentState<T>>,
    block: suspend () -> T,
): Job {
    state.value = ContentState.Loading
    return viewModelScope.launch {
        state.value = try {
            ContentState.Success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.reportNonFatal()
            ContentState.Error(e.toUserMessage())
        }
    }
}

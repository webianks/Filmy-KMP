package com.webianks.filmy.feature.account.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.webianks.filmy.core.domain.lists.UserListsRepository
import com.webianks.filmy.core.domain.session.SessionRepository
import com.webianks.filmy.core.model.UserListItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal const val MAX_LIST_PAGES = 50

class ListDetailsViewModel(
    private val listId: Int,
    private val lists: UserListsRepository,
    private val session: SessionRepository,
) : ViewModel() {

    private val _items = MutableStateFlow<List<UserListItem>>(emptyList())
    val items: StateFlow<List<UserListItem>> = _items.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            if (!session.canManageLists.first()) return@launch
            _isLoading.value = true
            attempt {
                val loaded = mutableListOf<UserListItem>()
                var page = 1
                do {
                    val response = lists.getListItems(listId, page)
                    loaded += response.items
                    page++
                } while (page <= response.totalPages && page <= MAX_LIST_PAGES)
                _items.value = loaded
            }
            _isLoading.value = false
        }
    }

    // Removed at once, and put back if TMDB doesn't remove it.
    fun removeItem(item: UserListItem) {
        val previous = _items.value
        _items.update { current -> current.filterNot { it.id == item.id && it.type == item.type } }
        viewModelScope.launch {
            var removed = false
            if (session.canManageLists.first()) attempt { removed = lists.removeFromList(listId, item.id, item.type) }
            if (!removed) _items.value = previous
        }
    }
}

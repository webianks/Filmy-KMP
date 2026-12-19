package com.webianks.filmy.feature.account.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.webianks.filmy.core.domain.lists.UserListsRepository
import com.webianks.filmy.core.domain.session.SessionRepository
import com.webianks.filmy.core.model.UserList
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal const val PREVIEW_TITLE_COUNT = 4

class MyListsViewModel(
    private val lists: UserListsRepository,
    private val session: SessionRepository,
) : ViewModel() {

    private val _lists = MutableStateFlow<List<UserList>>(emptyList())
    val userLists: StateFlow<List<UserList>> = _lists.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // The first few titles in each list, by list id, for the list cards.
    private val _itemPreviews = MutableStateFlow<Map<Int, List<String>>>(emptyMap())
    val itemPreviews: StateFlow<Map<Int, List<String>>> = _itemPreviews.asStateFlow()

    init {
        loadLists()
    }

    fun loadLists() {
        viewModelScope.launch {
            if (!session.canManageLists.first()) return@launch
            _isLoading.value = true
            var loaded: List<UserList>? = null
            attempt {
                loaded = lists.getLists().items
                _lists.value = loaded.orEmpty()
            }
            _isLoading.value = false
            loaded?.let { loadItemPreviews(it) }
        }
    }

    private suspend fun loadItemPreviews(userLists: List<UserList>) = coroutineScope {
        userLists.filter { it.itemCount > 0 }.forEach { list ->
            launch {
                attempt {
                    val titles = lists.getListItems(list.id).items
                        .map { it.title }
                        .filter { it.isNotBlank() }
                        .take(PREVIEW_TITLE_COUNT)
                    _itemPreviews.update { it + (list.id to titles) }
                }
            }
        }
    }

    fun createList(name: String) {
        viewModelScope.launch {
            if (!session.canManageLists.first()) return@launch
            attempt {
                val created = lists.createList(name)
                _lists.update { it + created }
            }
        }
    }

    // Removed at once, and put back if TMDB doesn't delete it.
    fun deleteList(listId: Int) {
        val previous = _lists.value
        val previousPreviews = _itemPreviews.value
        _lists.update { current -> current.filterNot { it.id == listId } }
        _itemPreviews.update { it - listId }
        viewModelScope.launch {
            val deleted = session.canManageLists.first() && attempt { lists.deleteList(listId) }
            if (!deleted) {
                _lists.value = previous
                _itemPreviews.value = previousPreviews
            }
        }
    }
}

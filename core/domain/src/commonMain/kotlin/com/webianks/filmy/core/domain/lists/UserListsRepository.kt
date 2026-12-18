package com.webianks.filmy.core.domain.lists

import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.model.Page
import com.webianks.filmy.core.model.UserList
import com.webianks.filmy.core.model.UserListItem

interface UserListsRepository {

    suspend fun getLists(page: Int = 1): Page<UserList>

    suspend fun getListItems(listId: Int, page: Int = 1): Page<UserListItem>

    suspend fun createList(name: String, description: String = ""): UserList

    suspend fun deleteList(listId: Int)

    suspend fun isInList(listId: Int, mediaId: Int, type: MediaType): Boolean

    // False when TMDB rejected the item, such as adding one that's already there.
    suspend fun addToList(listId: Int, mediaId: Int, type: MediaType): Boolean

    suspend fun removeFromList(listId: Int, mediaId: Int, type: MediaType): Boolean
}

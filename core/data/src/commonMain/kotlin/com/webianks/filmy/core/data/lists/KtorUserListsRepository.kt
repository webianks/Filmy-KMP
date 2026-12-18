package com.webianks.filmy.core.data.lists

import com.webianks.filmy.core.data.dtos.CreateListRequestDto
import com.webianks.filmy.core.data.dtos.CreateListResponseDto
import com.webianks.filmy.core.data.dtos.ListItemRefDto
import com.webianks.filmy.core.data.dtos.ListItemsRequestDto
import com.webianks.filmy.core.data.dtos.ListItemsResponseDto
import com.webianks.filmy.core.data.dtos.TmdbListDetailsDto
import com.webianks.filmy.core.data.dtos.TmdbListsPageDto
import com.webianks.filmy.core.data.mappers.toModel
import com.webianks.filmy.core.data.mappers.toTmdbMediaType
import com.webianks.filmy.core.data.network.safeCall
import com.webianks.filmy.core.datastore.SessionStore
import com.webianks.filmy.core.datastore.UserAccess
import com.webianks.filmy.core.domain.error.DataError
import com.webianks.filmy.core.domain.error.DataException
import com.webianks.filmy.core.domain.lists.UserListsRepository
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.model.Page
import com.webianks.filmy.core.model.UserList
import com.webianks.filmy.core.model.UserListItem
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlinx.coroutines.flow.first

internal class KtorUserListsRepository(
    private val client: HttpClient,
    private val sessionStore: SessionStore,
) : UserListsRepository {

    override suspend fun getLists(page: Int): Page<UserList> {
        val access = requireAccess()
        val response = safeCall {
            client.get("/4/account/${access.accountObjectId}/lists") {
                bearerAuth(access.accessToken)
                parameter("page", page)
            }.body<TmdbListsPageDto>()
        }
        return Page(
            items = response.results.mapNotNull { it.toModel() },
            page = response.page ?: page,
            totalPages = response.totalPages ?: 1,
        )
    }

    override suspend fun getListItems(listId: Int, page: Int): Page<UserListItem> {
        val access = requireAccess()
        val response = safeCall {
            client.get("/4/list/$listId") {
                bearerAuth(access.accessToken)
                parameter("page", page)
            }.body<TmdbListDetailsDto>()
        }
        return Page(
            items = response.results.mapNotNull { it.toModel() },
            page = response.page ?: page,
            totalPages = response.totalPages ?: 1,
        )
    }

    override suspend fun createList(name: String, description: String): UserList {
        val access = requireAccess()
        val response = safeCall {
            client.post("/4/list") {
                bearerAuth(access.accessToken)
                contentType(ContentType.Application.Json)
                setBody(CreateListRequestDto(name = name, description = description))
            }.body<CreateListResponseDto>()
        }
        val id = response.id ?: throw DataException(DataError.SERVER)
        return UserList(
            id = id,
            name = name,
            description = description.takeIf { it.isNotBlank() },
            itemCount = 0,
            posterPath = null,
        )
    }

    override suspend fun deleteList(listId: Int) {
        val access = requireAccess()
        safeCall {
            client.delete("/4/list/$listId") { bearerAuth(access.accessToken) }
        }
    }

    // TMDB answers 404 when the item isn't in the list.
    override suspend fun isInList(listId: Int, mediaId: Int, type: MediaType): Boolean {
        val access = requireAccess()
        return safeCall {
            try {
                client.get("/4/list/$listId/item_status") {
                    bearerAuth(access.accessToken)
                    parameter("media_id", mediaId)
                    parameter("media_type", type.toTmdbMediaType())
                }
                true
            } catch (e: ClientRequestException) {
                if (e.response.status == HttpStatusCode.NotFound) false else throw e
            }
        }
    }

    override suspend fun addToList(listId: Int, mediaId: Int, type: MediaType): Boolean =
        changeItems(listId, mediaId, type, remove = false)

    override suspend fun removeFromList(listId: Int, mediaId: Int, type: MediaType): Boolean =
        changeItems(listId, mediaId, type, remove = true)

    private suspend fun changeItems(
        listId: Int,
        mediaId: Int,
        type: MediaType,
        remove: Boolean
    ): Boolean {
        val access = requireAccess()
        val body = ListItemsRequestDto(listOf(ListItemRefDto(type.toTmdbMediaType(), mediaId)))
        val response = safeCall {
            client.request("/4/list/$listId/items") {
                method = if (remove) HttpMethod.Delete else HttpMethod.Post
                bearerAuth(access.accessToken)
                contentType(ContentType.Application.Json)
                setBody(body)
            }.body<ListItemsResponseDto>()
        }
        return response.allSucceeded
    }

    private suspend fun requireAccess(): UserAccess =
        checkNotNull(sessionStore.userAccess.first()) {
            "No TMDB v4 user access: sign in again to use lists"
        }
}

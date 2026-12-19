package com.webianks.filmy.feature.people.data

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.webianks.filmy.core.data.network.safeCall
import com.webianks.filmy.feature.people.domain.Person
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.coroutines.CancellationException

internal class PopularPeoplePagingSource(private val client: HttpClient) : PagingSource<Int, Person>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Person> {
        val page = params.key ?: 1
        return try {
            val response = safeCall {
                client.get("person/popular") { parameter("page", page) }.body<PeoplePageDto>()
            }
            val totalPages = response.totalPages ?: 0
            LoadResult.Page(
                data = response.results.mapNotNull { it.toModel() },
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (page >= totalPages || response.results.isEmpty()) null else page + 1,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Person>): Int? =
        state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchor)?.nextKey?.minus(1)
        }
}

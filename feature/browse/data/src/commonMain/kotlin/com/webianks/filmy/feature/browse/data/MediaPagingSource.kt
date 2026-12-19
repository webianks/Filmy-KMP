package com.webianks.filmy.feature.browse.data

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.webianks.filmy.core.data.network.safeCall
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.feature.browse.domain.MediaSummary
import kotlinx.coroutines.CancellationException

internal class MediaPagingSource(
    private val type: MediaType,
    private val fetchPage: suspend (page: Int) -> MediaPageDto,
) : PagingSource<Int, MediaSummary>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, MediaSummary> {
        val page = params.key ?: 1
        return try {
            val response = safeCall { fetchPage(page) }
            val totalPages = response.totalPages ?: 0
            LoadResult.Page(
                data = response.results.mapNotNull { it.toModel(type) },
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (page >= totalPages || response.results.isEmpty()) null else page + 1,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, MediaSummary>): Int? =
        state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchor)?.nextKey?.minus(1)
        }
}

internal fun MediaSummaryDto.toModel(type: MediaType): MediaSummary? = MediaSummary(
    id = id ?: return null,
    type = type,
    title = (title ?: name).orEmpty(),
    posterPath = posterPath,
    releaseDate = releaseDate ?: firstAirDate,
)

package com.webianks.filmy.feature.browse.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.webianks.filmy.core.data.mappers.toModel
import com.webianks.filmy.core.data.network.safeCall
import com.webianks.filmy.core.datastore.currentLanguageTag
import com.webianks.filmy.core.model.Genre
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.feature.browse.domain.BrowseRepository
import com.webianks.filmy.feature.browse.domain.DiscoverFilters
import com.webianks.filmy.feature.browse.domain.DiscoverSort
import com.webianks.filmy.feature.browse.domain.MediaSummary
import com.webianks.filmy.feature.browse.domain.MovieCategory
import com.webianks.filmy.feature.browse.domain.ShowCategory
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

internal class KtorBrowseRepository(
    private val client: HttpClient,
    region: Flow<String>,
    private val languageTag: () -> String = ::currentLanguageTag,
) : BrowseRepository {

    private val language = MutableStateFlow(languageTag())

    override val contentLocale: Flow<String> =
        combine(language, region) { language, region -> "$language $region" }.distinctUntilChanged()

    override fun refreshLocale() {
        language.value = languageTag()
    }

    override fun movies(category: MovieCategory): Flow<PagingData<MediaSummary>> =
        pages(MediaType.MOVIE) { page -> list(category.path, page) }

    override fun shows(category: ShowCategory): Flow<PagingData<MediaSummary>> =
        pages(MediaType.TV) { page -> list(category.path, page) }

    override fun discover(type: MediaType, filters: DiscoverFilters): Flow<PagingData<MediaSummary>> =
        pages(type) { page ->
            client.get("discover/${type.path}") {
                parameter("with_genres", filters.genreIds.takeIf { it.isNotEmpty() }?.joinToString("|"))
                parameter(if (type == MediaType.MOVIE) "primary_release_year" else "first_air_date_year", filters.year)
                parameter("vote_average.gte", filters.minRating)
                parameter("with_keywords", filters.keywordId)
                parameter("sort_by", filters.sortBy.apiValue(type))
                parameter("page", page)
                parameter("include_adult", false)
            }.body()
        }

    override suspend fun genres(type: MediaType): List<Genre> =
        safeCall { client.get("genre/${type.path}/list").body<GenresDto>() }.genres.mapNotNull { it.toModel() }

    private suspend fun list(path: String, page: Int): MediaPageDto =
        client.get(path) { parameter("page", page) }.body()

    private fun pages(type: MediaType, fetchPage: suspend (Int) -> MediaPageDto): Flow<PagingData<MediaSummary>> =
        Pager(PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false)) {
            MediaPagingSource(type, fetchPage)
        }.flow

    private companion object {
        const val PAGE_SIZE = 20
    }
}

internal val MediaType.path: String
    get() = when (this) {
        MediaType.MOVIE -> "movie"
        MediaType.TV -> "tv"
    }

internal val MovieCategory.path: String
    get() = when (this) {
        MovieCategory.TRENDING -> "trending/movie/day"
        MovieCategory.POPULAR -> "movie/popular"
        MovieCategory.NOW_PLAYING -> "movie/now_playing"
        MovieCategory.UPCOMING -> "movie/upcoming"
        MovieCategory.TOP_RATED -> "movie/top_rated"
    }

internal val ShowCategory.path: String
    get() = when (this) {
        ShowCategory.TRENDING -> "trending/tv/day"
        ShowCategory.POPULAR -> "tv/popular"
        ShowCategory.AIRING_TODAY -> "tv/airing_today"
        ShowCategory.ON_THE_AIR -> "tv/on_the_air"
        ShowCategory.TOP_RATED -> "tv/top_rated"
    }

// TMDB sorts shows by first_air_date; primary_release_date only exists for movies.
internal fun DiscoverSort.apiValue(type: MediaType): String {
    val releaseDate = if (type == MediaType.MOVIE) "primary_release_date" else "first_air_date"
    return when (this) {
        DiscoverSort.POPULARITY_DESC -> "popularity.desc"
        DiscoverSort.VOTE_AVERAGE_DESC -> "vote_average.desc"
        DiscoverSort.RELEASE_DATE_DESC -> "$releaseDate.desc"
        DiscoverSort.RELEASE_DATE_ASC -> "$releaseDate.asc"
    }
}

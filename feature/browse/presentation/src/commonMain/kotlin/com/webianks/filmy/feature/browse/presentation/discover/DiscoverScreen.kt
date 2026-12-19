package com.webianks.filmy.feature.browse.presentation.discover

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.webianks.filmy.core.designsystem.component.ErrorWidget
import com.webianks.filmy.core.designsystem.component.LoadingWidget
import com.webianks.filmy.core.designsystem.icon.ArrowBack
import com.webianks.filmy.core.designsystem.icon.FilmyIcons
import com.webianks.filmy.core.designsystem.icon.Tune
import com.webianks.filmy.core.designsystem.resources.back
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.ui.component.PaginatedPreviewList
import com.webianks.filmy.core.ui.component.PreviewItem
import com.webianks.filmy.core.ui.toUserMessage
import com.webianks.filmy.feature.browse.presentation.DiscoverViewModel
import com.webianks.filmy.feature.browse.presentation.resources.Res
import com.webianks.filmy.feature.browse.presentation.resources.cd_movie_poster
import com.webianks.filmy.feature.browse.presentation.resources.cd_show_poster
import com.webianks.filmy.feature.browse.presentation.resources.discover_filters
import com.webianks.filmy.feature.browse.presentation.resources.discover_movies_title
import com.webianks.filmy.feature.browse.presentation.resources.discover_no_results
import com.webianks.filmy.feature.browse.presentation.resources.discover_shows_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import com.webianks.filmy.core.designsystem.resources.Res as DesignRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
    type: MediaType,
    onItemClick: (id: Int, type: MediaType) -> Unit,
    onBackClick: () -> Unit,
    keywordId: Int? = null,
    keywordName: String? = null,
    viewModel: DiscoverViewModel = koinViewModel(key = "discover/$type/$keywordId") {
        parametersOf(type, keywordId, keywordName)
    },
) {
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    val genres by viewModel.genres.collectAsStateWithLifecycle()
    val items = viewModel.results.collectAsLazyPagingItems()
    var showFilterSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (type == MediaType.TV) Res.string.discover_shows_title else Res.string.discover_movies_title,
                        ),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(FilmyIcons.ArrowBack, contentDescription = stringResource(DesignRes.string.back))
                    }
                },
                actions = {
                    IconButton(onClick = { showFilterSheet = true }) {
                        Icon(FilmyIcons.Tune, contentDescription = stringResource(Res.string.discover_filters))
                    }
                },
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
        ) {
            when (val state = items.loadState.refresh) {
                is LoadState.Loading -> LoadingWidget(modifier = Modifier.fillMaxSize())

                is LoadState.Error -> ErrorWidget(
                    modifier = Modifier.fillMaxSize(),
                    message = stringResource(state.error.toUserMessage()),
                    onRetryClick = { items.retry() },
                )

                else -> if (
                    items.itemCount == 0 &&
                    items.loadState.append is LoadState.NotLoading &&
                    items.loadState.append.endOfPaginationReached
                ) {
                    ErrorWidget(
                        modifier = Modifier.fillMaxSize(),
                        message = stringResource(Res.string.discover_no_results),
                        onRetryClick = { items.refresh() },
                    )
                } else {
                    PaginatedPreviewList(items = items) { item ->
                        PreviewItem(
                            title = item.title,
                            posterUrl = item.posterUrl,
                            readableDate = item.readableDate,
                            contentDescription = stringResource(
                                if (item.type == MediaType.TV) Res.string.cd_show_poster else Res.string.cd_movie_poster,
                                item.title,
                            ),
                            onItemClick = { onItemClick(item.id, item.type) },
                        )
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        DiscoverFilterSheet(
            initialFilters = filters,
            genres = genres,
            onApply = { newFilters ->
                viewModel.applyFilters(newFilters)
                showFilterSheet = false
            },
            onDismiss = { showFilterSheet = false },
        )
    }
}

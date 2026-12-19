package com.webianks.filmy.feature.browse.presentation.component

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import com.webianks.filmy.core.designsystem.component.ErrorWidget
import com.webianks.filmy.core.designsystem.component.LoadingWidget
import com.webianks.filmy.core.ui.component.PaginatedPreviewList
import com.webianks.filmy.core.ui.component.QuickActionState
import com.webianks.filmy.core.ui.toUserMessage
import com.webianks.filmy.feature.browse.presentation.MediaPreview
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ColumnScope.BrowseContent(
    items: LazyPagingItems<MediaPreview>,
    emptyMessage: StringResource,
    onItemClick: (Int) -> Unit,
    fetchQuickActionState: suspend (MediaPreview) -> QuickActionState,
    onToggleWatchlist: (MediaPreview) -> Unit,
    onToggleWatched: (MediaPreview) -> Unit,
) {
    when (val state = items.loadState.refresh) {
        is LoadState.Loading -> LoadingWidget(modifier = Modifier.weight(1f))

        is LoadState.Error -> ErrorWidget(
            modifier = Modifier.weight(1f),
            message = stringResource(state.error.toUserMessage()),
            onRetryClick = { items.retry() },
        )

        else -> if (
            items.itemCount == 0 &&
            items.loadState.append is LoadState.NotLoading &&
            items.loadState.append.endOfPaginationReached
        ) {
            ErrorWidget(
                modifier = Modifier.weight(1f),
                message = stringResource(emptyMessage),
                onRetryClick = { items.refresh() },
            )
        } else {
            PaginatedPreviewList(modifier = Modifier.weight(1f), items = items) { item ->
                MediaItem(
                    item = item,
                    onClick = { onItemClick(item.id) },
                    fetchQuickActionState = { fetchQuickActionState(item) },
                    onToggleWatchlist = { onToggleWatchlist(item) },
                    onToggleWatched = { onToggleWatched(item) },
                )
            }
        }
    }
}

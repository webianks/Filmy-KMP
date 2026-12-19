package com.webianks.filmy.feature.account.presentation.collections

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.webianks.filmy.core.designsystem.theme.FilmyTheme
import com.webianks.filmy.core.model.MediaDetails
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.ui.LocalBottomBarInset
import com.webianks.filmy.feature.account.presentation.CollectionsViewModel
import com.webianks.filmy.feature.account.presentation.collections.component.CollectionItem
import com.webianks.filmy.feature.account.presentation.resources.Res
import com.webianks.filmy.feature.account.presentation.resources.cancel
import com.webianks.filmy.feature.account.presentation.resources.favourite
import com.webianks.filmy.feature.account.presentation.resources.ic_check
import com.webianks.filmy.feature.account.presentation.resources.ic_round_bookmark_added_24
import com.webianks.filmy.feature.account.presentation.resources.remove
import com.webianks.filmy.feature.account.presentation.resources.remove_fav_message
import com.webianks.filmy.feature.account.presentation.resources.remove_from_collection
import com.webianks.filmy.feature.account.presentation.resources.remove_watchlist_message
import com.webianks.filmy.feature.account.presentation.resources.syncing_tmdb_account
import com.webianks.filmy.feature.account.presentation.resources.watchlist
import com.webianks.filmy.feature.account.presentation.resources.your_fav_movies_appear_here
import com.webianks.filmy.feature.account.presentation.resources.your_watchlist_movies_appear_here
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CollectionScreen(
    onItemClick: (id: Int, type: MediaType) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CollectionsViewModel = koinViewModel(),
) {
    val watched by viewModel.watched.collectAsStateWithLifecycle()
    val watchlist by viewModel.watchlist.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()

    // Every visit: the ViewModel outlives tab switches, and a visit before signing in mustn't
    // use up the sync. syncIfNeeded only syncs once per process.
    LaunchedEffect(Unit) {
        viewModel.trySync()
    }

    var selected by remember { mutableStateOf<MediaDetails?>(null) }
    val pagerState = rememberPagerState(pageCount = { 2 })

    selected?.let { item ->
        val onWatchedPage = pagerState.currentPage == 0
        AlertDialog(
            onDismissRequest = { selected = null },
            title = {
                Text(
                    stringResource(Res.string.remove_from_collection),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    stringResource(
                        if (onWatchedPage) Res.string.remove_fav_message else Res.string.remove_watchlist_message
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (onWatchedPage) viewModel.removeWatched(item) else viewModel.removeWatchlist(item)
                    selected = null
                }) {
                    Text(stringResource(Res.string.remove))
                }
            },
            dismissButton = {
                TextButton(onClick = { selected = null }) {
                    Text(stringResource(Res.string.cancel))
                }
            }
        )
    }

    CollectionScreenContent(
        modifier = modifier,
        watched = watched,
        watchlist = watchlist,
        isSyncing = isSyncing,
        pagerState = pagerState,
        onItemClick = onItemClick,
        onItemLongClick = { selected = it }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionScreenContent(
    watched: List<MediaDetails>,
    watchlist: List<MediaDetails>,
    pagerState: PagerState,
    onItemClick: (id: Int, type: MediaType) -> Unit,
    modifier: Modifier = Modifier,
    isSyncing: Boolean = false,
    onItemLongClick: (MediaDetails) -> Unit = {},
) {
    val tabs = listOf(stringResource(Res.string.favourite), stringResource(Res.string.watchlist))
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        PrimaryTabRow(
            selectedTabIndex = pagerState.currentPage,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            indicator = {
                TabRowDefaults.PrimaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(pagerState.currentPage),
                    width = 120.dp,
                    shape = RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)
                )
            },
            divider = {}
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = pagerState.currentPage == index,
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    },
                    text = {
                        Text(
                            title,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (pagerState.currentPage == index) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    icon = {
                        Icon(
                            painter = painterResource(
                                if (index == 0) Res.drawable.ic_check else Res.drawable.ic_round_bookmark_added_24
                            ),
                            contentDescription = null
                        )
                    },
                    selectedContentColor = MaterialTheme.colorScheme.primary,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        AnimatedVisibility(visible = isSyncing, enter = fadeIn(), exit = fadeOut()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(Res.string.syncing_tmdb_account),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { page ->
            val items = if (page == 0) watched else watchlist
            val newestFirst = remember(items) { items.reversed() }

            if (newestFirst.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(
                            if (page == 0) Res.string.your_fav_movies_appear_here
                            else Res.string.your_watchlist_movies_appear_here
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(32.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp + LocalBottomBarInset.current),
                ) {
                    items(newestFirst, key = { "${it.id}_${it.type}" }) { item ->
                        CollectionItem(
                            item,
                            onClick = { onItemClick(item.id, item.type) },
                            onLongClick = { onItemLongClick(item) }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CollectionScreenPreview() {
    val pagerState = rememberPagerState(pageCount = { 2 })
    FilmyTheme {
        CollectionScreenContent(
            watched = listOf(
                MediaDetails(
                    id = 1,
                    type = MediaType.MOVIE,
                    title = "SpiderMan: India?",
                    posterPath = "/path.jpg",
                    releaseDate = "2023-01-22",
                    overview = "Sample overview"
                )
            ),
            watchlist = emptyList(),
            pagerState = pagerState,
            onItemClick = { _, _ -> }
        )
    }
}

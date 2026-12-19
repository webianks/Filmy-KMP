package com.webianks.filmy.feature.browse.presentation.shows

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import com.webianks.filmy.core.designsystem.icon.FilmyIcons
import com.webianks.filmy.core.designsystem.icon.Tune
import com.webianks.filmy.core.ui.component.HomeTopBar
import com.webianks.filmy.feature.browse.domain.ShowCategory
import com.webianks.filmy.feature.browse.presentation.ShowsViewModel
import com.webianks.filmy.feature.browse.presentation.component.BrowseContent
import com.webianks.filmy.feature.browse.presentation.component.CategorySelector
import com.webianks.filmy.feature.browse.presentation.resources.Res
import com.webianks.filmy.feature.browse.presentation.resources.discover_filters
import com.webianks.filmy.feature.browse.presentation.resources.no_shows_found
import com.webianks.filmy.feature.browse.presentation.resources.tv_label_arriving_today
import com.webianks.filmy.feature.browse.presentation.resources.tv_label_on_tv
import com.webianks.filmy.feature.browse.presentation.resources.tv_label_popular
import com.webianks.filmy.feature.browse.presentation.resources.tv_label_top_rated
import com.webianks.filmy.feature.browse.presentation.resources.tv_label_trending
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private fun labelFor(category: ShowCategory): StringResource = when (category) {
    ShowCategory.TRENDING -> Res.string.tv_label_trending
    ShowCategory.POPULAR -> Res.string.tv_label_popular
    ShowCategory.AIRING_TODAY -> Res.string.tv_label_arriving_today
    ShowCategory.ON_THE_AIR -> Res.string.tv_label_on_tv
    ShowCategory.TOP_RATED -> Res.string.tv_label_top_rated
}

@Composable
fun ShowsScreen(
    onShowClick: (Int) -> Unit,
    onDiscoverClick: () -> Unit,
    isSearchExpanded: Boolean,
    searchBar: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ShowsViewModel = koinViewModel(),
) {
    val shows = viewModel.shows.collectAsLazyPagingItems()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.onScreenStarted() }

    HomeTopBar(
        modifier = modifier,
        isSearchExpanded = isSearchExpanded,
        searchBar = searchBar,
        trailingContent = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CategorySelector(
                    categories = ShowCategory.entries,
                    selected = selectedCategory,
                    label = { stringResource(labelFor(it)) },
                    onSelected = viewModel::onCategorySelected,
                )
                IconButton(onClick = onDiscoverClick) {
                    Icon(FilmyIcons.Tune, contentDescription = stringResource(Res.string.discover_filters))
                }
            }
        },
        content = {
            BrowseContent(
                items = shows,
                emptyMessage = Res.string.no_shows_found,
                onItemClick = onShowClick,
                fetchQuickActionState = viewModel::quickActionState,
                onToggleWatchlist = viewModel::toggleWatchlist,
                onToggleWatched = viewModel::toggleWatched,
            )
        },
    )
}

package com.webianks.filmy.feature.browse.presentation.movies

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import com.webianks.filmy.core.designsystem.icon.DropdownMenu
import com.webianks.filmy.core.designsystem.icon.FilmyIcons
import com.webianks.filmy.core.ui.component.HomeTopBar
import com.webianks.filmy.feature.browse.domain.MovieCategory
import com.webianks.filmy.feature.browse.presentation.MoviesViewModel
import com.webianks.filmy.feature.browse.presentation.component.BrowseContent
import com.webianks.filmy.feature.browse.presentation.component.CategorySelector
import com.webianks.filmy.feature.browse.presentation.resources.Res
import com.webianks.filmy.feature.browse.presentation.resources.discover_movies_title
import com.webianks.filmy.feature.browse.presentation.resources.label_now_playing
import com.webianks.filmy.feature.browse.presentation.resources.label_pouplar
import com.webianks.filmy.feature.browse.presentation.resources.label_top_rated
import com.webianks.filmy.feature.browse.presentation.resources.label_trending
import com.webianks.filmy.feature.browse.presentation.resources.label_upcoming
import com.webianks.filmy.feature.browse.presentation.resources.more_options
import com.webianks.filmy.feature.browse.presentation.resources.no_movies_found
import com.webianks.filmy.feature.browse.presentation.resources.popular_people_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private fun labelFor(category: MovieCategory): StringResource = when (category) {
    MovieCategory.TRENDING -> Res.string.label_trending
    MovieCategory.POPULAR -> Res.string.label_pouplar
    MovieCategory.NOW_PLAYING -> Res.string.label_now_playing
    MovieCategory.UPCOMING -> Res.string.label_upcoming
    MovieCategory.TOP_RATED -> Res.string.label_top_rated
}

@Composable
fun MoviesScreen(
    onMovieClick: (Int) -> Unit,
    onDiscoverClick: () -> Unit,
    onPeopleClick: () -> Unit,
    isSearchExpanded: Boolean,
    searchBar: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MoviesViewModel = koinViewModel(),
) {
    val movies = viewModel.movies.collectAsLazyPagingItems()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    var showMoreMenu by remember { mutableStateOf(false) }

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
                    categories = MovieCategory.entries,
                    selected = selectedCategory,
                    label = { stringResource(labelFor(it)) },
                    onSelected = viewModel::onCategorySelected,
                )
                Box {
                    IconButton(onClick = { showMoreMenu = true }) {
                        Icon(FilmyIcons.DropdownMenu, contentDescription = stringResource(Res.string.more_options))
                    }
                    DropdownMenu(expanded = showMoreMenu, onDismissRequest = { showMoreMenu = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(Res.string.discover_movies_title)) },
                            onClick = {
                                showMoreMenu = false
                                onDiscoverClick()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(Res.string.popular_people_title)) },
                            onClick = {
                                showMoreMenu = false
                                onPeopleClick()
                            },
                        )
                    }
                }
            }
        },
        content = {
            BrowseContent(
                items = movies,
                emptyMessage = Res.string.no_movies_found,
                onItemClick = onMovieClick,
                fetchQuickActionState = viewModel::quickActionState,
                onToggleWatchlist = viewModel::toggleWatchlist,
                onToggleWatched = viewModel::toggleWatched,
            )
        },
    )
}

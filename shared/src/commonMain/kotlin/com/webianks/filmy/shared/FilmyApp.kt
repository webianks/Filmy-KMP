package com.webianks.filmy.shared

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.webianks.filmy.core.navigation.AppRoute
import com.webianks.filmy.feature.search.presentation.SearchViewModel
import com.webianks.filmy.feature.search.presentation.component.AppSearchBar
import com.webianks.filmy.shared.navigation.AppNavHost
import com.webianks.filmy.shared.navigation.AppNavigationBar
import com.webianks.filmy.shared.navigation.TopLevelDestinations
import kotlinx.coroutines.flow.distinctUntilChanged
import org.koin.compose.viewmodel.koinViewModel

// On iOS 26 a native tab bar replaces the Compose one: each tab is its own composition, starting
// on its graph and telling the native bar when to show.
internal class NativeTab(
    val graphRoute: String,
    val onTabBarVisibleChange: (Boolean) -> Unit,
)

@Composable
internal fun FilmyApp(
    showOnboarding: Boolean,
    startOnCollection: Boolean,
    nativeTab: NativeTab? = null,
    searchViewModel: SearchViewModel = koinViewModel(),
) {
    val navController = rememberNavController()
    val snackBarHostState = remember { SnackbarHostState() }
    val textFieldState = remember { TextFieldState() }
    // Saveable so the graph keeps the same start destination when the activity is recreated
    // (e.g. on a theme change) and the restored back stack still matches it.
    val startDestination = rememberSaveable {
        when {
            nativeTab != null -> nativeTab.graphRoute
            showOnboarding -> AppRoute.Onboarding.route
            startOnCollection -> AppRoute.CollectionGraph.route
            else -> AppRoute.MoviesGraph.route
        }
    }
    // The screen sitting at the bottom of the back stack that tab switches pop up to.
    // Onboarding removes itself and lands on Movies, so it can't be the graph's start destination.
    val tabRootRoute = if (startDestination == AppRoute.CollectionGraph.route) {
        AppRoute.Collection.route
    } else {
        AppRoute.Movies.route
    }

    val searchQuery by searchViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchUiState by searchViewModel.uiState.collectAsStateWithLifecycle()
    val recentSearches by searchViewModel.recentSearches.collectAsStateWithLifecycle()

    var isSearchExpanded by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(searchQuery) {
        if (textFieldState.text.toString() != searchQuery) {
            textFieldState.setTextAndPlaceCursorAtEnd(searchQuery)
        }
    }

    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }
            .distinctUntilChanged()
            .collect(searchViewModel::onSearchQueryChange)
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackBarHostState) }
    ) { paddingValues ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(top = paddingValues.calculateTopPadding())
        ) {
            AppNavHost(
                navController = navController,
                isSearchExpanded = isSearchExpanded,
                searchBar = {
                    AppSearchBar(
                        textFieldState = textFieldState,
                        onSearch = {
                            searchViewModel.onSearchQueryChange(it)
                            searchViewModel.commitSearch(it)
                        },
                        searchUiState = searchUiState,
                        expanded = isSearchExpanded,
                        onExpandedChange = { isSearchExpanded = it },
                        onSearchResultClick = { item ->
                            when (item.mediaType) {
                                "tv" -> navController.navigate(AppRoute.ShowDetails.create(item.id))
                                "person" -> navController.navigate(AppRoute.CastCrewDetails.create(item.id, isTv = false))
                                else -> navController.navigate(AppRoute.MovieDetails.create(item.id))
                            }
                        },
                        recentSearches = recentSearches,
                        onRecentSearchClick = { searchViewModel.onSearchQueryChange(it) },
                        onRemoveRecentSearch = { searchViewModel.removeRecentSearch(it) },
                        onClearRecentSearches = { searchViewModel.clearRecentSearches() },
                    )
                },
                bottomPadding = 80.dp, // Height of NavigationBar
                modifier = Modifier.fillMaxSize(),
                startDestination = startDestination,
                nativeTabBar = nativeTab != null,
            )

            val showNavigationBar = shouldShowNavigationBar(navController)
            if (nativeTab != null) {
                LaunchedEffect(showNavigationBar) { nativeTab.onTabBarVisibleChange(showNavigationBar) }
            } else {
                AnimatedVisibility(
                    visible = showNavigationBar,
                    enter = fadeIn(animationSpec = ChromeMotionSpec) + slideInVertically(
                        animationSpec = ChromeOffsetMotionSpec,
                        initialOffsetY = { it }
                    ),
                    exit = fadeOut(animationSpec = ChromeMotionSpec) + slideOutVertically(
                        animationSpec = ChromeOffsetMotionSpec,
                        targetOffsetY = { it }
                    ),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    AppNavigationBar(navController, tabRootRoute)
                }
            }
        }
    }
}

@Composable
private fun shouldShowNavigationBar(navController: NavController): Boolean {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destinationRoute = backStackEntry?.destination?.route

    return TopLevelDestinations
        .any { it.startDestinationRoute == destinationRoute }
}

private val ChromeMotionSpec = tween<Float>(
    durationMillis = 500,
    easing = FastOutSlowInEasing
)

private val ChromeOffsetMotionSpec = tween<IntOffset>(
    durationMillis = 500,
    easing = FastOutSlowInEasing
)

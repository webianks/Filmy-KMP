package tech.salroid.filmy.core.navigation

import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import tech.salroid.filmy.ui.account.AccountScreen
import tech.salroid.filmy.ui.home.rememberLoginLauncher
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.feature.account.presentation.collections.CollectionScreen
import com.webianks.filmy.feature.browse.presentation.discover.DiscoverScreen
import com.webianks.filmy.feature.account.presentation.lists.ListDetailsScreen
import com.webianks.filmy.feature.account.presentation.lists.MyListsScreen
import com.webianks.filmy.feature.details.presentation.franchise.FranchiseScreen
import com.webianks.filmy.feature.details.presentation.gallery.GalleryScreen
import com.webianks.filmy.feature.details.presentation.reviews.ReviewsScreen
import com.webianks.filmy.feature.details.presentation.season.SeasonScreen
import com.webianks.filmy.feature.people.presentation.castcrew.CastCrewScreen
import com.webianks.filmy.feature.people.presentation.filmography.FilmographyScreen
import com.webianks.filmy.feature.people.presentation.people.PeopleScreen
import com.webianks.filmy.feature.people.presentation.person.PersonScreen
import tech.salroid.filmy.ui.movies.MoviesRoute
import tech.salroid.filmy.ui.movies.details.MovieDetailsScreen
import com.webianks.filmy.feature.account.presentation.onboarding.OnboardingScreen
import com.webianks.filmy.core.ui.model.SearchPreview
import com.webianks.filmy.feature.search.presentation.SearchScreenState
import com.webianks.filmy.feature.settings.presentation.about.AboutScreen
import com.webianks.filmy.feature.settings.presentation.licenses.LicensesScreen
import tech.salroid.filmy.ui.shows.ShowsRoute
import tech.salroid.filmy.ui.shows.details.ShowDetailsScreen

private const val DEEP_LINK_URI = "http://tech.salroid.com"

@Composable
fun AppNavHost(
    navController: NavHostController,
    textFieldState: TextFieldState,
    searchUiState: SearchScreenState,
    isSearchExpanded: Boolean,
    onSearchExpandedChange: (Boolean) -> Unit,
    onSearch: (String) -> Unit,
    recentSearches: List<String> = emptyList(),
    onRecentSearchClick: (String) -> Unit = {},
    onRemoveRecentSearch: (String) -> Unit = {},
    onClearRecentSearches: () -> Unit = {},
    bottomPadding: Dp,
    modifier: Modifier = Modifier,
    startDestination: String = AppRoute.MoviesGraph.route
) {
    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(AppRoute.Onboarding.route) {
            OnboardingScreen(
                onDone = {
                    navController.navigate(AppRoute.MoviesGraph.route) {
                        popUpTo(AppRoute.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }
        moviesGraph(
            navController,
            textFieldState,
            searchUiState,
            isSearchExpanded,
            onSearchExpandedChange,
            onSearch,
            recentSearches,
            onRecentSearchClick,
            onRemoveRecentSearch,
            onClearRecentSearches,
            bottomPadding
        )
        showsGraph(
            navController,
            textFieldState,
            searchUiState,
            isSearchExpanded,
            onSearchExpandedChange,
            onSearch,
            recentSearches,
            onRecentSearchClick,
            onRemoveRecentSearch,
            onClearRecentSearches,
            bottomPadding
        )
        collectionGraph(navController, bottomPadding)
        accountGraph(navController, bottomPadding)
        commonScreens(navController)
    }
}

private fun NavGraphBuilder.moviesGraph(
    navController: NavHostController,
    textFieldState: TextFieldState,
    searchUiState: SearchScreenState,
    isSearchExpanded: Boolean,
    onSearchExpandedChange: (Boolean) -> Unit,
    onSearch: (String) -> Unit,
    recentSearches: List<String>,
    onRecentSearchClick: (String) -> Unit,
    onRemoveRecentSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    bottomPadding: Dp
) {
    navigation(
        startDestination = AppRoute.Movies.route,
        route = AppRoute.MoviesGraph.route
    ) {
        composable(AppRoute.Movies.route) {
            MoviesRoute(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = bottomPadding),
                textFieldState = textFieldState,
                searchUiState = searchUiState,
                isSearchExpanded = isSearchExpanded,
                onSearchExpandedChange = onSearchExpandedChange,
                onSearch = onSearch,
                recentSearches = recentSearches,
                onRecentSearchClick = onRecentSearchClick,
                onRemoveRecentSearch = onRemoveRecentSearch,
                onClearRecentSearches = onClearRecentSearches,
                onMovieClick = { id ->
                    navController.navigate(AppRoute.MovieDetails.create(id))
                },
                onSearchResultClick = { item: SearchPreview ->
                    when (item.mediaType) {
                        "tv" -> navController.navigate(AppRoute.ShowDetails.create(item.id))
                        "person" -> navController.navigate(AppRoute.CastCrewDetails.create(item.id, isTv = false))
                        else -> navController.navigate(AppRoute.MovieDetails.create(item.id))
                    }
                },
                onFilterClick = {
                    navController.navigate(AppRoute.Discover.create(isTv = false))
                },
                onPeopleClick = {
                    navController.navigate(AppRoute.People.route)
                }
            )
        }
        composable(
            route = AppRoute.MovieDetails.route,
            arguments = listOf(navArgument("movieId") {
                type = NavType.IntType
            }),
            deepLinks = listOf(navDeepLink {
                uriPattern = "$DEEP_LINK_URI/movies/{movieId}"
            })
        ) {
            MovieDetailsScreen(
                movieId = it.arguments?.getInt("movieId") ?: 0,
                onBackNavigation = { navController.popBackStack() },
                onViewAllCastClick = { id, isTv, title ->
                    navController.navigate(AppRoute.AllCastCrew.create(id, isTv, title))
                },
                onViewAllReviewsClick = { id, isTv, title ->
                    navController.navigate(AppRoute.ReviewsList.create(id, isTv, title))
                },
                onMemberClick = { memberId, isTv ->
                    navController.navigate(AppRoute.CastCrewDetails.create(memberId, isTv))
                },
                onMovieClick = { id ->
                    navController.navigate(AppRoute.MovieDetails.create(id))
                },
                onCollectionClick = { id, name ->
                    navController.navigate(AppRoute.Franchise.create(id, name))
                },
                onGalleryClick = { id, isTv ->
                    navController.navigate(AppRoute.Gallery.create(id, isTv))
                },
                onKeywordClick = { id, name ->
                    navController.navigate(AppRoute.Discover.create(isTv = false, keywordId = id, keywordName = name))
                }
            )
        }
    }
}

private fun NavGraphBuilder.showsGraph(
    navController: NavHostController,
    textFieldState: TextFieldState,
    searchUiState: SearchScreenState,
    isSearchExpanded: Boolean,
    onSearchExpandedChange: (Boolean) -> Unit,
    onSearch: (String) -> Unit,
    recentSearches: List<String>,
    onRecentSearchClick: (String) -> Unit,
    onRemoveRecentSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    bottomPadding: Dp
) {
    navigation(
        route = AppRoute.ShowsGraph.route,
        startDestination = AppRoute.Shows.route
    ) {
        composable(AppRoute.Shows.route) {
            ShowsRoute(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = bottomPadding),
                textFieldState = textFieldState,
                searchUiState = searchUiState,
                isSearchExpanded = isSearchExpanded,
                onSearchExpandedChange = onSearchExpandedChange,
                onSearch = onSearch,
                recentSearches = recentSearches,
                onRecentSearchClick = onRecentSearchClick,
                onRemoveRecentSearch = onRemoveRecentSearch,
                onClearRecentSearches = onClearRecentSearches,
                onShowClick = { id ->
                    navController.navigate(AppRoute.ShowDetails.create(id))
                },
                onSearchResultClick = { item: SearchPreview ->
                    when (item.mediaType) {
                        "tv" -> navController.navigate(AppRoute.ShowDetails.create(item.id))
                        "person" -> navController.navigate(AppRoute.CastCrewDetails.create(item.id, isTv = false))
                        else -> navController.navigate(AppRoute.MovieDetails.create(item.id))
                    }
                },
                onFilterClick = {
                    navController.navigate(AppRoute.Discover.create(isTv = true))
                }
            )
        }
        composable(
            route = AppRoute.ShowDetails.route,
            arguments = listOf(navArgument("showId") {
                type = NavType.IntType
            }),
            deepLinks = listOf(navDeepLink {
                uriPattern = "$DEEP_LINK_URI/shows/{showId}"
            })
        ) {
            ShowDetailsScreen(
                showId = it.arguments?.getInt("showId") ?: 0,
                onBackNavigation = { navController.popBackStack() },
                onViewAllCastClick = { id, isTv, title ->
                    navController.navigate(AppRoute.AllCastCrew.create(id, isTv, title))
                },
                onViewAllReviewsClick = { id, isTv, title ->
                    navController.navigate(AppRoute.ReviewsList.create(id, isTv, title))
                },
                onMemberClick = { memberId, isTv ->
                    navController.navigate(AppRoute.CastCrewDetails.create(memberId, isTv))
                },
                onShowClick = { id ->
                    navController.navigate(AppRoute.ShowDetails.create(id))
                },
                onSeasonClick = { tvId, seasonNumber, showTitle ->
                    navController.navigate(AppRoute.SeasonDetails.create(tvId, seasonNumber, showTitle))
                },
                onGalleryClick = { id, isTv ->
                    navController.navigate(AppRoute.Gallery.create(id, isTv))
                },
                onKeywordClick = { id, name ->
                    navController.navigate(AppRoute.Discover.create(isTv = true, keywordId = id, keywordName = name))
                }
            )
        }
    }
}

private fun NavGraphBuilder.collectionGraph(navController: NavHostController, bottomPadding: Dp) {
    navigation(
        route = AppRoute.CollectionGraph.route,
        startDestination = AppRoute.Collection.route
    ) {
        composable(AppRoute.Collection.route) {
            CollectionScreen(
                onItemClick = { id, type ->
                    if (type == MediaType.TV) {
                        navController.navigate(AppRoute.ShowDetails.create(id))
                    } else {
                        navController.navigate(AppRoute.MovieDetails.create(id))
                    }
                },
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = bottomPadding),
            )
        }
    }
}

private fun NavGraphBuilder.accountGraph(navController: NavHostController, bottomPadding: Dp) {
    navigation(
        route = AppRoute.AccountGraph.route,
        startDestination = AppRoute.Account.route
    ) {
        composable(AppRoute.Account.route) {
            AccountScreen(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = bottomPadding),
                onAboutClick = { navController.navigate(AppRoute.About.route) },
                onLicenseClick = { navController.navigate(AppRoute.License.route) },
                onMyListsClick = { navController.navigate(AppRoute.MyLists.route) }
            )
        }
        composable(AppRoute.About.route) {
            AboutScreen { navController.popBackStack() }
        }
        composable(AppRoute.License.route) {
            LicensesScreen { navController.popBackStack() }
        }
        composable(AppRoute.MyLists.route) {
            MyListsScreen(
                onListClick = { listId, listName ->
                    navController.navigate(AppRoute.ListDetails.create(listId, listName))
                },
                onLoginClick = rememberLoginLauncher(hiltViewModel()),
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}

private fun NavGraphBuilder.commonScreens(navController: NavHostController) {
    composable(
        route = AppRoute.AllCastCrew.route,
        arguments = listOf(
            navArgument("id") { type = NavType.IntType },
            navArgument("isTv") { type = NavType.BoolType },
            navArgument("title") { type = NavType.StringType }
        )
    ) { backStackEntry ->
        val id = backStackEntry.arguments?.getInt("id") ?: 0
        val isTv = backStackEntry.arguments?.getBoolean("isTv") ?: false
        val title = backStackEntry.arguments?.getString("title") ?: ""
        CastCrewScreen(
            mediaId = id,
            type = if (isTv) MediaType.TV else MediaType.MOVIE,
            title = title,
            onPersonClick = { memberId ->
                navController.navigate(AppRoute.CastCrewDetails.create(memberId, isTv))
            },
            onBackClick = { navController.popBackStack() }
        )
    }

    composable(
        route = AppRoute.CastCrewDetails.route,
        arguments = listOf(
            navArgument("memberId") { type = NavType.IntType },
            navArgument("isTv") { type = NavType.BoolType }
        )
    ) { backStackEntry ->
        val memberId = backStackEntry.arguments?.getInt("memberId") ?: 0
        PersonScreen(
            personId = memberId,
            onTitleClick = { id, type ->
                if (type == MediaType.TV) {
                    navController.navigate(AppRoute.ShowDetails.create(id))
                } else {
                    navController.navigate(AppRoute.MovieDetails.create(id))
                }
            },
            onFilmographyClick = { id, type, name ->
                navController.navigate(AppRoute.AllMovies.create(id, type == MediaType.TV, name))
            },
            onBackClick = { navController.popBackStack() }
        )
    }

    composable(
        route = AppRoute.AllMovies.route,
        arguments = listOf(
            navArgument("memberId") { type = NavType.IntType },
            navArgument("isTv") { type = NavType.BoolType },
            navArgument("title") { type = NavType.StringType }
        )
    ) { backStackEntry ->
        val memberId = backStackEntry.arguments?.getInt("memberId") ?: 0
        val isTv = backStackEntry.arguments?.getBoolean("isTv") ?: false
        val title = backStackEntry.arguments?.getString("title") ?: ""
        FilmographyScreen(
            personId = memberId,
            type = if (isTv) MediaType.TV else MediaType.MOVIE,
            title = title,
            onTitleClick = { id ->
                if (isTv) {
                    navController.navigate(AppRoute.ShowDetails.create(id))
                } else {
                    navController.navigate(AppRoute.MovieDetails.create(id))
                }
            },
            onBackClick = { navController.popBackStack() }
        )
    }

    composable(
        route = AppRoute.ReviewsList.route,
        arguments = listOf(
            navArgument("id") { type = NavType.IntType },
            navArgument("isTv") { type = NavType.BoolType },
            navArgument("title") { type = NavType.StringType }
        )
    ) { backStackEntry ->
        val id = backStackEntry.arguments?.getInt("id") ?: 0
        val isTv = backStackEntry.arguments?.getBoolean("isTv") ?: false
        val title = backStackEntry.arguments?.getString("title") ?: ""
        ReviewsScreen(
            mediaId = id,
            type = if (isTv) MediaType.TV else MediaType.MOVIE,
            title = title,
            onBackClick = { navController.popBackStack() }
        )
    }

    composable(
        route = AppRoute.Discover.route,
        arguments = listOf(
            navArgument("isTv") { type = NavType.BoolType },
            navArgument("keywordId") {
                type = NavType.IntType
                defaultValue = -1
            },
            navArgument("keywordName") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }
        )
    ) { backStackEntry ->
        val isTv = backStackEntry.arguments?.getBoolean("isTv") ?: false
        val keywordId = backStackEntry.arguments?.getInt("keywordId")?.takeIf { it != -1 }
        val keywordName = backStackEntry.arguments?.getString("keywordName")
        DiscoverScreen(
            type = if (isTv) MediaType.TV else MediaType.MOVIE,
            keywordId = keywordId,
            keywordName = keywordName,
            onItemClick = { id, type ->
                if (type == MediaType.TV) {
                    navController.navigate(AppRoute.ShowDetails.create(id))
                } else {
                    navController.navigate(AppRoute.MovieDetails.create(id))
                }
            },
            onBackClick = { navController.popBackStack() }
        )
    }

    composable(AppRoute.People.route) {
        PeopleScreen(
            onPersonClick = { id ->
                navController.navigate(AppRoute.CastCrewDetails.create(id, isTv = false))
            },
            onBackClick = { navController.popBackStack() }
        )
    }

    composable(
        route = AppRoute.ListDetails.route,
        arguments = listOf(
            navArgument("listId") { type = NavType.IntType },
            navArgument("listName") { type = NavType.StringType }
        )
    ) { backStackEntry ->
        val listId = backStackEntry.arguments?.getInt("listId") ?: 0
        val listName = backStackEntry.arguments?.getString("listName") ?: ""
        ListDetailsScreen(
            listId = listId,
            title = listName,
            onItemClick = { id, type ->
                if (type == MediaType.TV) {
                    navController.navigate(AppRoute.ShowDetails.create(id))
                } else {
                    navController.navigate(AppRoute.MovieDetails.create(id))
                }
            },
            onBackClick = { navController.popBackStack() }
        )
    }

    composable(
        route = AppRoute.Franchise.route,
        arguments = listOf(
            navArgument("id") { type = NavType.IntType },
            navArgument("name") { type = NavType.StringType }
        )
    ) { backStackEntry ->
        val id = backStackEntry.arguments?.getInt("id") ?: 0
        val name = backStackEntry.arguments?.getString("name") ?: ""
        FranchiseScreen(
            franchiseId = id,
            title = name,
            onMovieClick = { movieId ->
                navController.navigate(AppRoute.MovieDetails.create(movieId))
            },
            onBackClick = { navController.popBackStack() }
        )
    }

    composable(
        route = AppRoute.SeasonDetails.route,
        arguments = listOf(
            navArgument("tvId") { type = NavType.IntType },
            navArgument("seasonNumber") { type = NavType.IntType },
            navArgument("showTitle") { type = NavType.StringType }
        )
    ) { backStackEntry ->
        val tvId = backStackEntry.arguments?.getInt("tvId") ?: 0
        val seasonNumber = backStackEntry.arguments?.getInt("seasonNumber") ?: 0
        val showTitle = backStackEntry.arguments?.getString("showTitle") ?: ""
        SeasonScreen(
            showId = tvId,
            seasonNumber = seasonNumber,
            showTitle = showTitle,
            onBackClick = { navController.popBackStack() }
        )
    }

    composable(
        route = AppRoute.Gallery.route,
        arguments = listOf(
            navArgument("id") { type = NavType.IntType },
            navArgument("isTv") { type = NavType.BoolType }
        )
    ) { backStackEntry ->
        val id = backStackEntry.arguments?.getInt("id") ?: 0
        val isTv = backStackEntry.arguments?.getBoolean("isTv") ?: false
        GalleryScreen(
            mediaId = id,
            type = if (isTv) MediaType.TV else MediaType.MOVIE,
            onBackClick = { navController.popBackStack() }
        )
    }
}

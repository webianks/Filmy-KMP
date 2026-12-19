package com.webianks.filmy.shared.navigation

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import androidx.savedstate.read
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.navigation.AppRoute
import com.webianks.filmy.feature.account.presentation.collections.CollectionScreen
import com.webianks.filmy.feature.account.presentation.lists.ListDetailsScreen
import com.webianks.filmy.feature.account.presentation.lists.MyListsScreen
import com.webianks.filmy.feature.account.presentation.onboarding.OnboardingScreen
import com.webianks.filmy.feature.account.presentation.signin.rememberSignInLauncher
import com.webianks.filmy.feature.browse.presentation.discover.DiscoverScreen
import com.webianks.filmy.feature.browse.presentation.movies.MoviesScreen
import com.webianks.filmy.feature.browse.presentation.shows.ShowsScreen
import com.webianks.filmy.feature.details.presentation.franchise.FranchiseScreen
import com.webianks.filmy.feature.details.presentation.gallery.GalleryScreen
import com.webianks.filmy.feature.details.presentation.media.MediaDetailsScreen
import com.webianks.filmy.feature.details.presentation.reviews.ReviewsScreen
import com.webianks.filmy.feature.details.presentation.season.SeasonScreen
import com.webianks.filmy.feature.people.presentation.castcrew.CastCrewScreen
import com.webianks.filmy.feature.people.presentation.filmography.FilmographyScreen
import com.webianks.filmy.feature.people.presentation.people.PeopleScreen
import com.webianks.filmy.feature.people.presentation.person.PersonScreen
import com.webianks.filmy.feature.settings.presentation.about.AboutScreen
import com.webianks.filmy.feature.settings.presentation.licenses.LicensesScreen
import com.webianks.filmy.shared.account.AccountTab

private const val DEEP_LINK_URI = "http://tech.salroid.com"

private val TabRoutes = TopLevelDestinations.map { it.startDestinationRoute }.toSet()

// Tabs fade through each other: the old one is gone before the new one fades in, so their
// content never shows through one another, as the default crossfade (Android) and push (iOS) do.
private val TabExit: ExitTransition = fadeOut(tween(durationMillis = 90, easing = FastOutLinearInEasing))
private val TabEnter: EnterTransition =
    fadeIn(tween(durationMillis = 210, delayMillis = 90, easing = LinearOutSlowInEasing)) +
        scaleIn(tween(durationMillis = 210, delayMillis = 90, easing = LinearOutSlowInEasing), initialScale = 0.92f)

private fun AnimatedContentTransitionScope<NavBackStackEntry>.isTabSwitch(): Boolean =
    initialState.destination.route in TabRoutes && targetState.destination.route in TabRoutes

// A tab's root screen. Null leaves any other navigation to the NavHost's own transitions.
private fun NavGraphBuilder.tabComposable(
    route: String,
    content: @Composable AnimatedContentScope.(NavBackStackEntry) -> Unit,
) = composable(
    route = route,
    enterTransition = { if (isTabSwitch()) TabEnter else null },
    exitTransition = { if (isTabSwitch()) TabExit else null },
    popEnterTransition = { if (isTabSwitch()) TabEnter else null },
    popExitTransition = { if (isTabSwitch()) TabExit else null },
    content = content,
)

@Composable
internal fun AppNavHost(
    navController: NavHostController,
    isSearchExpanded: Boolean,
    searchBar: @Composable () -> Unit,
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
            isSearchExpanded,
            searchBar,
            bottomPadding
        )
        showsGraph(
            navController,
            isSearchExpanded,
            searchBar,
            bottomPadding
        )
        collectionGraph(navController, bottomPadding)
        accountGraph(navController, bottomPadding)
        commonScreens(navController)
    }
}

private fun NavGraphBuilder.moviesGraph(
    navController: NavHostController,
    isSearchExpanded: Boolean,
    searchBar: @Composable () -> Unit,
    bottomPadding: Dp
) {
    navigation(
        startDestination = AppRoute.Movies.route,
        route = AppRoute.MoviesGraph.route
    ) {
        tabComposable(AppRoute.Movies.route) {
            MoviesScreen(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = bottomPadding),
                isSearchExpanded = isSearchExpanded,
                searchBar = searchBar,
                onMovieClick = { id ->
                    navController.navigate(AppRoute.MovieDetails.create(id))
                },
                onDiscoverClick = {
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
            MediaDetailsScreen(
                id = it.int("movieId"),
                type = MediaType.MOVIE,
                onSignInClick = rememberSignInLauncher(),
                onCastCrewClick = { id, type, title ->
                    navController.navigate(AppRoute.AllCastCrew.create(id, type == MediaType.TV, title))
                },
                onReviewsClick = { id, type, title ->
                    navController.navigate(AppRoute.ReviewsList.create(id, type == MediaType.TV, title))
                },
                onPersonClick = { personId ->
                    navController.navigate(AppRoute.CastCrewDetails.create(personId, isTv = false))
                },
                onTitleClick = { id, type -> navController.navigateToTitle(id, type) },
                onFranchiseClick = { id, name ->
                    navController.navigate(AppRoute.Franchise.create(id, name))
                },
                onSeasonClick = { showId, seasonNumber, showTitle ->
                    navController.navigate(AppRoute.SeasonDetails.create(showId, seasonNumber, showTitle))
                },
                onGalleryClick = { id, type ->
                    navController.navigate(AppRoute.Gallery.create(id, type == MediaType.TV))
                },
                onKeywordClick = { id, name ->
                    navController.navigate(AppRoute.Discover.create(isTv = false, keywordId = id, keywordName = name))
                },
                onBackClick = { navController.popBackStack() },
            )
        }
    }
}

private fun NavGraphBuilder.showsGraph(
    navController: NavHostController,
    isSearchExpanded: Boolean,
    searchBar: @Composable () -> Unit,
    bottomPadding: Dp
) {
    navigation(
        route = AppRoute.ShowsGraph.route,
        startDestination = AppRoute.Shows.route
    ) {
        tabComposable(AppRoute.Shows.route) {
            ShowsScreen(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = bottomPadding),
                isSearchExpanded = isSearchExpanded,
                searchBar = searchBar,
                onShowClick = { id ->
                    navController.navigate(AppRoute.ShowDetails.create(id))
                },
                onDiscoverClick = {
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
            MediaDetailsScreen(
                id = it.int("showId"),
                type = MediaType.TV,
                onSignInClick = rememberSignInLauncher(),
                onCastCrewClick = { id, type, title ->
                    navController.navigate(AppRoute.AllCastCrew.create(id, type == MediaType.TV, title))
                },
                onReviewsClick = { id, type, title ->
                    navController.navigate(AppRoute.ReviewsList.create(id, type == MediaType.TV, title))
                },
                onPersonClick = { personId ->
                    navController.navigate(AppRoute.CastCrewDetails.create(personId, isTv = true))
                },
                onTitleClick = { id, type -> navController.navigateToTitle(id, type) },
                onFranchiseClick = { id, name ->
                    navController.navigate(AppRoute.Franchise.create(id, name))
                },
                onSeasonClick = { showId, seasonNumber, showTitle ->
                    navController.navigate(AppRoute.SeasonDetails.create(showId, seasonNumber, showTitle))
                },
                onGalleryClick = { id, type ->
                    navController.navigate(AppRoute.Gallery.create(id, type == MediaType.TV))
                },
                onKeywordClick = { id, name ->
                    navController.navigate(AppRoute.Discover.create(isTv = true, keywordId = id, keywordName = name))
                },
                onBackClick = { navController.popBackStack() },
            )
        }
    }
}

private fun NavGraphBuilder.collectionGraph(navController: NavHostController, bottomPadding: Dp) {
    navigation(
        route = AppRoute.CollectionGraph.route,
        startDestination = AppRoute.Collection.route
    ) {
        tabComposable(AppRoute.Collection.route) {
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
        tabComposable(AppRoute.Account.route) {
            AccountTab(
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
        val id = backStackEntry.int("id")
        val isTv = backStackEntry.bool("isTv")
        val title = backStackEntry.string("title").orEmpty()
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
        val memberId = backStackEntry.int("memberId")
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
        val memberId = backStackEntry.int("memberId")
        val isTv = backStackEntry.bool("isTv")
        val title = backStackEntry.string("title").orEmpty()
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
        val id = backStackEntry.int("id")
        val isTv = backStackEntry.bool("isTv")
        val title = backStackEntry.string("title").orEmpty()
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
        val isTv = backStackEntry.bool("isTv")
        val keywordId = backStackEntry.int("keywordId").takeIf { it != -1 }
        val keywordName = backStackEntry.string("keywordName")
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
        val listId = backStackEntry.int("listId")
        val listName = backStackEntry.string("listName").orEmpty()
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
        val id = backStackEntry.int("id")
        val name = backStackEntry.string("name").orEmpty()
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
        val tvId = backStackEntry.int("tvId")
        val seasonNumber = backStackEntry.int("seasonNumber")
        val showTitle = backStackEntry.string("showTitle").orEmpty()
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
        val id = backStackEntry.int("id")
        val isTv = backStackEntry.bool("isTv")
        GalleryScreen(
            mediaId = id,
            type = if (isTv) MediaType.TV else MediaType.MOVIE,
            onBackClick = { navController.popBackStack() }
        )
    }
}

private fun NavHostController.navigateToTitle(id: Int, type: MediaType) {
    navigate(if (type == MediaType.TV) AppRoute.ShowDetails.create(id) else AppRoute.MovieDetails.create(id))
}

private fun NavBackStackEntry.int(key: String): Int = arguments?.read { getIntOrNull(key) } ?: 0

private fun NavBackStackEntry.bool(key: String): Boolean = arguments?.read { getBooleanOrNull(key) } ?: false

private fun NavBackStackEntry.string(key: String): String? = arguments?.read { getStringOrNull(key) }

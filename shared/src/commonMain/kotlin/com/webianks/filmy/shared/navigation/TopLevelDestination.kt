package com.webianks.filmy.shared.navigation

import com.webianks.filmy.core.navigation.AppRoute
import com.webianks.filmy.shared.resources.Res
import com.webianks.filmy.shared.resources.ic_collections_bookmark_24dp
import com.webianks.filmy.shared.resources.ic_face
import com.webianks.filmy.shared.resources.ic_tv
import com.webianks.filmy.shared.resources.outline_movie_24
import com.webianks.filmy.shared.resources.tab_account
import com.webianks.filmy.shared.resources.tab_collection
import com.webianks.filmy.shared.resources.tab_movies
import com.webianks.filmy.shared.resources.tab_shows
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

internal data class TopLevelDestination(
    val graphRoute: String,
    val startDestinationRoute: String,
    val label: StringResource,
    val icon: DrawableResource,
)

internal val TopLevelDestinations = listOf(
    TopLevelDestination(
        graphRoute = AppRoute.MoviesGraph.route,
        startDestinationRoute = AppRoute.Movies.route,
        label = Res.string.tab_movies,
        icon = Res.drawable.outline_movie_24,
    ),
    TopLevelDestination(
        graphRoute = AppRoute.ShowsGraph.route,
        startDestinationRoute = AppRoute.Shows.route,
        label = Res.string.tab_shows,
        icon = Res.drawable.ic_tv,
    ),
    TopLevelDestination(
        graphRoute = AppRoute.CollectionGraph.route,
        startDestinationRoute = AppRoute.Collection.route,
        label = Res.string.tab_collection,
        icon = Res.drawable.ic_collections_bookmark_24dp,
    ),
    TopLevelDestination(
        graphRoute = AppRoute.AccountGraph.route,
        startDestinationRoute = AppRoute.Account.route,
        label = Res.string.tab_account,
        icon = Res.drawable.ic_face,
    ),
)

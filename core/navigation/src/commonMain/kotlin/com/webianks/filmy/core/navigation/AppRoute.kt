package com.webianks.filmy.core.navigation

sealed class AppRoute(val route: String) {

    // details
    object MovieDetails : AppRoute("movies/{movieId}") {
        fun create(id: Int) = "movies/$id"
    }

    object ShowDetails : AppRoute("shows/{showId}") {
        fun create(id: Int) = "shows/$id"
    }

    // people
    object People : AppRoute("people")

    object AllCastCrew : AppRoute("cast_crew/{id}/{isTv}/{title}") {
        fun create(
            id: Int,
            isTv: Boolean,
            title: String
        ) = "cast_crew/$id/$isTv/$title"
    }

    object CastCrewDetails : AppRoute("cast_crew_details/{memberId}/{isTv}") {
        fun create(
            memberId: Int,
            isTv: Boolean
        ) = "cast_crew_details/$memberId/$isTv"
    }

    // browse
    object AllMovies : AppRoute("all_movies/{memberId}/{isTv}/{title}") {
        fun create(
            memberId: Int,
            isTv: Boolean,
            title: String
        ) = "all_movies/$memberId/$isTv/$title"
    }

    object Discover : AppRoute("discover/{isTv}?keywordId={keywordId}&keywordName={keywordName}") {
        fun create(isTv: Boolean, keywordId: Int? = null, keywordName: String? = null): String {
            val base = "discover/$isTv"
            return if (keywordId != null && keywordName != null) {
                "$base?keywordId=$keywordId&keywordName=$keywordName"
            } else {
                base
            }
        }
    }

    // settings
    object About : AppRoute("about")
    object License : AppRoute("license")
}

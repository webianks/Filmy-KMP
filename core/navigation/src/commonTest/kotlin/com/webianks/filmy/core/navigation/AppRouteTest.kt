package com.webianks.filmy.core.navigation

import kotlin.test.Test
import kotlin.test.assertEquals

class AppRouteTest {

    private fun AppRoute.fill(vararg args: Pair<String, Any>): String =
        args.fold(route) { path, (name, value) -> path.replace("{$name}", value.toString()) }

    @Test
    fun `details routes fill their pattern`() {
        assertEquals(AppRoute.MovieDetails.fill("movieId" to 27205), AppRoute.MovieDetails.create(27205))
        assertEquals(AppRoute.ShowDetails.fill("showId" to 1399), AppRoute.ShowDetails.create(1399))
    }

    @Test
    fun `cast and crew routes fill their pattern`() {
        assertEquals(
            AppRoute.AllCastCrew.fill("id" to 1399, "isTv" to true, "title" to "Dark"),
            AppRoute.AllCastCrew.create(1399, true, "Dark"),
        )
        assertEquals(
            AppRoute.CastCrewDetails.fill("memberId" to 6193, "isTv" to false),
            AppRoute.CastCrewDetails.create(6193, false),
        )
        assertEquals(
            AppRoute.AllMovies.fill("memberId" to 6193, "isTv" to false, "title" to "Leo"),
            AppRoute.AllMovies.create(6193, false, "Leo"),
        )
    }

    @Test
    fun `discover adds the keyword only when both id and name are given`() {
        assertEquals("discover/true", AppRoute.Discover.create(isTv = true))
        assertEquals("discover/false", AppRoute.Discover.create(isTv = false, keywordId = 9715))
        assertEquals(
            AppRoute.Discover.fill("isTv" to false, "keywordId" to 9715, "keywordName" to "superhero"),
            AppRoute.Discover.create(isTv = false, keywordId = 9715, keywordName = "superhero"),
        )
    }

    @Test
    fun `title section routes fill their pattern`() {
        assertEquals(
            AppRoute.ReviewsList.fill("id" to 27205, "isTv" to false, "title" to "Inception"),
            AppRoute.ReviewsList.create(27205, false, "Inception"),
        )
        assertEquals(
            AppRoute.SeasonDetails.fill("tvId" to 1396, "seasonNumber" to 2, "showTitle" to "Breaking Bad"),
            AppRoute.SeasonDetails.create(1396, 2, "Breaking Bad"),
        )
        assertEquals(AppRoute.Gallery.fill("id" to 1396, "isTv" to true), AppRoute.Gallery.create(1396, true))
        assertEquals(AppRoute.Franchise.fill("id" to 10, "name" to "Star Wars"), AppRoute.Franchise.create(10, "Star Wars"))
        assertEquals(AppRoute.ListDetails.fill("listId" to 7, "listName" to "Faves"), AppRoute.ListDetails.create(7, "Faves"))
    }
}

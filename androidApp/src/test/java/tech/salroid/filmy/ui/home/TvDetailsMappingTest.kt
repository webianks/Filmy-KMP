package tech.salroid.filmy.ui.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import tech.salroid.filmy.data.local.db.entity.MovieDetails
import tech.salroid.filmy.data.local.model.tv.TvDetails

class TvDetailsMappingTest {

    @Test
    fun `toMovieDetails creates a new row from tv details when there is no existing one`() {
        val tv = TvDetails(id = 5, name = "A Show", overview = "Overview", firstAirDate = "2024-01-15")

        val result = tv.toMovieDetails(existing = null, watched = true, watchlist = false)

        assertEquals(5, result.id)
        assertEquals(1, result.type)
        assertEquals("A Show", result.title)
        assertTrue(result.watched)
        assertTrue(!result.watchlist)
    }

    @Test
    fun `toMovieDetails preserves other fields of an existing row`() {
        val existing = MovieDetails(id = 5, type = 1, userRating = 9f)
        val tv = TvDetails(id = 5, name = "A Show")

        val result = tv.toMovieDetails(existing = existing, watched = true, watchlist = true)

        assertEquals(9f, result.userRating)
        assertEquals("A Show", result.title)
    }
}

package com.webianks.filmy.core.data.mappers

import com.webianks.filmy.core.data.dtos.GenreDto
import com.webianks.filmy.core.data.dtos.MovieDetailsDto
import com.webianks.filmy.core.data.dtos.TvDetailsDto
import com.webianks.filmy.core.data.dtos.VideoDto
import com.webianks.filmy.core.data.dtos.VideosDto
import com.webianks.filmy.core.model.Genre
import com.webianks.filmy.core.model.MediaDetails
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.model.Video
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MediaDetailsMappersTest {

    @Test
    fun `a movie keeps its details and videos`() {
        val movie = MovieDetailsDto(
            id = 550,
            title = "Fight Club",
            releaseDate = "1999-10-15",
            runtime = 139,
            genres = listOf(GenreDto(18, "Drama")),
            videos = VideosDto(listOf(VideoDto(key = "abc", name = "Trailer", site = "YouTube", type = "Trailer"))),
        ).toModel()

        assertEquals(
            MediaDetails(
                id = 550,
                type = MediaType.MOVIE,
                title = "Fight Club",
                releaseDate = "1999-10-15",
                runtime = 139,
                genres = listOf(Genre(18, "Drama")),
                videos = listOf(Video("abc", "Trailer", Video.SITE_YOUTUBE, "Trailer")),
            ),
            movie,
        )
    }

    @Test
    fun `a show updates what is saved and keeps the rest`() {
        val saved = MediaDetails(id = 1399, type = MediaType.TV, title = "Old", runtime = 60, watchlist = true)

        val show = TvDetailsDto(id = 1399, name = "Game of Thrones", firstAirDate = "2011-04-17").toModel(saved)

        assertEquals(
            saved.copy(title = "Game of Thrones", releaseDate = "2011-04-17"),
            show,
        )
    }

    @Test
    fun `details without an id are dropped`() {
        assertNull(MovieDetailsDto(title = "No id").toModel())
        assertNull(TvDetailsDto(name = "No id").toModel(existing = null))
    }
}

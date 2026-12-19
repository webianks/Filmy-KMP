package com.webianks.filmy.feature.details.presentation

import com.webianks.filmy.core.model.Genre
import com.webianks.filmy.core.model.MediaDetails
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.model.ProductionCompany
import com.webianks.filmy.core.model.Video
import com.webianks.filmy.core.ui.ImageConfig
import com.webianks.filmy.core.ui.formatReleaseDate
import com.webianks.filmy.feature.details.domain.ExternalRatings
import com.webianks.filmy.feature.details.domain.ExternalScore
import com.webianks.filmy.feature.details.domain.Review
import com.webianks.filmy.feature.details.domain.SeasonSummary
import com.webianks.filmy.feature.details.domain.ShowDetails
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DetailsUiStateMapperTest {

    private val movie = MediaDetails(
        id = 550,
        type = MediaType.MOVIE,
        title = "Fight Club",
        overview = "Tyler &amp; the <b>narrator</b>",
        releaseDate = "1999-10-15",
        runtime = 139,
        voteAverage = 8.43,
        budget = 0,
        genres = listOf(Genre(18, "Drama"), Genre(53, "Thriller")),
        videos = listOf(
            Video("c", "Clip", Video.SITE_YOUTUBE, "Clip"),
            Video("v", "Vimeo", "Vimeo", "Trailer"),
            Video("t", "Trailer", Video.SITE_YOUTUBE, "Trailer"),
            Video("t", "Trailer again", Video.SITE_YOUTUBE, "Trailer"),
        ),
    )

    @Test
    fun `a movie shows what the user saved and TMDB's latest`() {
        val saved = movie.copy(title = "Old title", watched = true, userRating = 9f)

        val state = buildDetailsUiState(MediaType.MOVIE, DetailsParts(movie = movie), saved, isInList = true)!!

        assertEquals("Fight Club", state.title)
        assertEquals("Tyler & the narrator", state.overview)
        assertEquals("Drama / Thriller", state.genres)
        assertEquals(139, state.runtimeMinutes)
        assertEquals(formatReleaseDate("1999-10-15"), state.releaseDate)
        assertEquals("1999", state.releaseYear)
        assertEquals(listOf("t", "c"), state.videos.map { it.key })
        assertEquals(true, state.isWatched)
        assertEquals(true, state.isInList)
        assertNull(state.budget)
    }

    @Test
    fun `ratings come as the user's then TMDB's then OMDb's`() {
        val external = ExternalRatings(
            imdbId = "tt0137523",
            scores = listOf(ExternalScore("Internet Movie Database", "8.8/10"), ExternalScore("Metacritic", "67/100")),
            rottenTomatoesUrl = null,
            awards = "Won 1 Oscar",
        )
        val parts = DetailsParts(movie = movie, ratings = external)

        val state = buildDetailsUiState(MediaType.MOVIE, parts, movie.copy(userRating = 9f), isInList = false)!!

        assertEquals(
            listOf(
                RatingItem(RatingSource.USER, "9.0/10"),
                RatingItem(RatingSource.TMDB, "8.4", "https://www.themoviedb.org/movie/550"),
                RatingItem(RatingSource.IMDB, "8.8/10", "https://www.imdb.com/title/tt0137523"),
                RatingItem(RatingSource.METACRITIC, "67/100", "https://www.metacritic.com/movie/fight-club"),
            ),
            state.ratings,
        )
        assertEquals("Won 1 Oscar", state.awards)
    }

    @Test
    fun `a show uses its own runtime and networks and seasons`() {
        val show = ShowDetails(
            id = 1399, name = "GoT", overview = null, tagline = null, posterPath = null, backdropPath = null,
            firstAirDate = "2011-04-17", episodeRunTime = 60, voteAverage = null, voteCount = null,
            originalLanguage = null, homepage = " ", genres = listOf(Genre(10765, "Fantasy")),
            networks = listOf(ProductionCompany(49, "HBO", null, "US")),
            seasons = listOf(SeasonSummary(1, 1, null, 10, null, null)), videos = emptyList(),
        )

        val state = buildDetailsUiState(MediaType.TV, DetailsParts(show = show), saved = null, isInList = false)!!

        assertEquals("GoT", state.title)
        assertEquals(60, state.runtimeMinutes)
        assertEquals("Fantasy", state.genres)
        assertEquals(listOf("HBO"), state.studios.map { it.name })
        assertEquals(1, state.seasons.single().seasonNumber)
        assertNull(state.homepage)
        assertEquals(false, state.isWatched)
    }

    @Test
    fun `nothing to show until TMDB answers or the title is saved`() {
        assertNull(buildDetailsUiState(MediaType.MOVIE, DetailsParts(), saved = null, isInList = false))
        assertEquals("Saved", buildDetailsUiState(MediaType.MOVIE, DetailsParts(), movie.copy(title = "Saved"), false)?.title)
    }

    @Test
    fun `reviews get readable dates and avatar URLs`() {
        val gravatar = Review("1", "A", "Line<br/>two", "2020-01-02T10:00:00.000Z", "/https://www.gravatar.com/avatar/x.jpg").toItem()
        val tmdb = Review("2", "B", "", null, "/me.jpg").toItem()

        assertEquals("Line\ntwo", gravatar.content)
        assertEquals(formatReleaseDate("2020-01-02"), gravatar.createdAt)
        assertEquals("https://www.gravatar.com/avatar/x.jpg", gravatar.avatarUrl)
        assertEquals(ImageConfig.BASE_URL + "/me.jpg", tmdb.avatarUrl)
        assertEquals("", tmdb.createdAt)
    }

    @Test
    fun `one decimal rounds to the nearest tenth`() {
        assertEquals("7.0", 7.0.oneDecimal())
        assertEquals("8.5", 8.46.oneDecimal())
        assertEquals("10.0", 9.96.oneDecimal())
    }
}

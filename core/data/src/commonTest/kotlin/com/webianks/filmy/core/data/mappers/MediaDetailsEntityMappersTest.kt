package com.webianks.filmy.core.data.mappers

import com.webianks.filmy.core.database.entity.MovieDetailsEntity
import com.webianks.filmy.core.database.entity.StoredGenre
import com.webianks.filmy.core.database.entity.StoredTrailers
import com.webianks.filmy.core.database.entity.StoredVideo
import com.webianks.filmy.core.database.entity.StoredVideos
import com.webianks.filmy.core.database.entity.StoredYoutubeTrailer
import com.webianks.filmy.core.model.Genre
import com.webianks.filmy.core.model.MediaDetails
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.model.MovieCollection
import com.webianks.filmy.core.model.ProductionCompany
import com.webianks.filmy.core.model.ProductionCountry
import com.webianks.filmy.core.model.SpokenLanguage
import com.webianks.filmy.core.model.Video
import kotlin.test.Test
import kotlin.test.assertEquals

class MediaDetailsEntityMappersTest {

    @Test
    fun `movies are stored as 0 and tv shows as 1`() {
        assertEquals(0, MediaType.MOVIE.toStored())
        assertEquals(1, MediaType.TV.toStored())
        assertEquals(MediaType.MOVIE, mediaTypeFromStored(0))
        assertEquals(MediaType.TV, mediaTypeFromStored(1))
    }

    @Test
    fun `details survive a save and a read`() {
        val details = MediaDetails(
            id = 550,
            type = MediaType.MOVIE,
            title = "Fight Club",
            originalTitle = "Fight Club",
            originalLanguage = "en",
            overview = "An insomniac office worker…",
            tagline = "Mischief. Mayhem. Soap.",
            status = "Released",
            posterPath = "/poster.jpg",
            backdropPath = "/backdrop.jpg",
            releaseDate = "1999-10-15",
            runtime = 139,
            budget = 63_000_000,
            revenue = 100_853_753,
            adult = false,
            popularity = 61.4,
            voteAverage = 8.4,
            voteCount = 26_280,
            homepage = "https://example.com",
            imdbId = "tt0137523",
            genres = listOf(Genre(18, "Drama")),
            collection = MovieCollection(1, "Collection", "/c.jpg", null),
            productionCompanies = listOf(ProductionCompany(508, "Regency", "/logo.png", "US")),
            productionCountries = listOf(ProductionCountry("US", "United States of America")),
            spokenLanguages = listOf(SpokenLanguage("en", "English", "English")),
            videos = listOf(Video("abc", "Trailer", Video.SITE_YOUTUBE, "Trailer")),
            watched = true,
            watchlist = false,
            userRating = 9f,
        )

        assertEquals(details, details.toEntity().toModel())
    }

    @Test
    fun `old youtube trailers join the videos once`() {
        val entity = MovieDetailsEntity(
            id = 1,
            videos = StoredVideos(listOf(StoredVideo(key = "same", name = "Trailer", site = "YouTube"))),
            trailers = StoredTrailers(
                youtube = listOf(
                    StoredYoutubeTrailer(name = "Old copy", source = "same"),
                    StoredYoutubeTrailer(name = "Teaser", source = "old", type = "Teaser"),
                    StoredYoutubeTrailer(name = "No source"),
                ),
            ),
        )

        assertEquals(
            listOf(
                Video("same", "Trailer", Video.SITE_YOUTUBE, null),
                Video("old", "Teaser", Video.SITE_YOUTUBE, "Teaser"),
            ),
            entity.toModel().videos,
        )
    }

    @Test
    fun `stored values without an id or code are dropped`() {
        val entity = MovieDetailsEntity(
            id = 1,
            type = 1,
            genres = listOf(StoredGenre(null, "Nameless"), StoredGenre(35, null)),
        )

        val model = entity.toModel()

        assertEquals(MediaType.TV, model.type)
        assertEquals(listOf(Genre(35, "")), model.genres)
    }
}

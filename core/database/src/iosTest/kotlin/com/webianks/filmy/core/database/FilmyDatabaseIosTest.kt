package com.webianks.filmy.core.database

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.webianks.filmy.core.database.entity.MovieDetailsEntity
import com.webianks.filmy.core.database.entity.StoredGenre
import com.webianks.filmy.core.database.entity.StoredVideo
import com.webianks.filmy.core.database.entity.StoredVideos
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class FilmyDatabaseIosTest {

    private val db = buildFilmyDatabase(
        Room.inMemoryDatabaseBuilder<FilmyDatabase>().setDriver(BundledSQLiteDriver())
    )

    @AfterTest
    fun close() = db.close()

    @Test
    fun savedDetailsReadBackWithTheirStoredValues() = runTest {
        val details = MovieDetailsEntity(
            id = 550,
            title = "Fight Club",
            genres = listOf(StoredGenre(18, "Drama")),
            videos = StoredVideos(listOf(StoredVideo(key = "k", site = "YouTube"))),
            watchlist = true,
            userRating = 8.5f,
        )
        db.movieDetailsDao().insert(details)

        assertEquals(details, db.movieDetailsDao().getDetailsOfType(550))
        assertEquals(listOf(details), db.movieDetailsDao().getAllWatchlist().first())
        assertEquals(listOf(details), db.movieDetailsDao().getAllRated().first())
    }
}

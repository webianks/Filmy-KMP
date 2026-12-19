package com.webianks.filmy.core.data.library

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.webianks.filmy.core.database.FilmyDatabase
import com.webianks.filmy.core.model.MediaDetails
import com.webianks.filmy.core.model.MediaType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class RoomLibraryRepositoryIosTest {

    private val db = Room.inMemoryDatabaseBuilder<FilmyDatabase>()
        .setDriver(BundledSQLiteDriver())
        .build()

    private val repository = RoomLibraryRepository(db)

    @AfterTest
    fun close() = db.close()

    private fun TestScope.countChanges(): () -> Int {
        var count = 0
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            repository.watchStateChanges.collect { count++ }
        }
        return { count }
    }

    @Test
    fun movieAndShowWithTheSameIdAreSeparateItems() = runTest {
        repository.save(MediaDetails(id = 1, type = MediaType.MOVIE, title = "Movie"))
        repository.save(MediaDetails(id = 1, type = MediaType.TV, title = "Show"))

        assertEquals("Movie", repository.getItem(1, MediaType.MOVIE)?.title)
        assertEquals("Show", repository.getItem(1, MediaType.TV)?.title)
    }

    @Test
    fun savingUpdatesTheExistingItem() = runTest {
        repository.save(MediaDetails(id = 1, type = MediaType.MOVIE, title = "Old", watchlist = true))
        repository.save(MediaDetails(id = 1, type = MediaType.MOVIE, title = "New", watchlist = true))

        assertEquals("New", repository.observeItem(1, MediaType.MOVIE).first()?.title)
        assertEquals(1, repository.observeWatchlist().first().size)
    }

    @Test
    fun listsFollowWatchStateAndRating() = runTest {
        repository.saveAll(
            listOf(
                MediaDetails(id = 1, type = MediaType.MOVIE, watched = true),
                MediaDetails(id = 2, type = MediaType.MOVIE, watched = true, userRating = 7f),
                MediaDetails(id = 3, type = MediaType.TV, watchlist = true),
            ),
        )

        assertEquals(setOf(1, 2), repository.observeWatched().first().map { it.id }.toSet())
        assertEquals(listOf(3), repository.observeWatchlist().first().map { it.id })
        assertEquals(listOf(2), repository.observeRated().first().map { it.id })
        assertEquals(listOf(1), repository.observeWatchedUnrated().first().map { it.id })
    }

    @Test
    fun onlyWatchStateChangesAreSignalled() = runTest {
        val changes = countChanges()

        repository.save(MediaDetails(id = 1, type = MediaType.MOVIE, title = "Not in a list"))
        assertEquals(0, changes())

        repository.save(MediaDetails(id = 1, type = MediaType.MOVIE, title = "Refreshed"))
        assertEquals(0, changes())

        repository.save(MediaDetails(id = 1, type = MediaType.MOVIE, watchlist = true))
        assertEquals(1, changes())

        repository.save(MediaDetails(id = 1, type = MediaType.MOVIE, watchlist = true, userRating = 8f))
        assertEquals(2, changes())

        repository.save(MediaDetails(id = 2, type = MediaType.MOVIE, watched = true))
        assertEquals(3, changes())
    }

    @Test
    fun aBatchIsSignalledOnce() = runTest {
        val changes = countChanges()

        repository.saveAll(
            listOf(
                MediaDetails(id = 1, type = MediaType.MOVIE, watched = true),
                MediaDetails(id = 2, type = MediaType.MOVIE, watchlist = true),
            ),
        )

        assertEquals(1, changes())
    }

    @Test
    fun deletingRemovesTheItemAndSignals() = runTest {
        val changes = countChanges()
        repository.save(MediaDetails(id = 1, type = MediaType.TV, watchlist = true))

        repository.delete(1, MediaType.TV)

        assertNull(repository.getItem(1, MediaType.TV))
        assertEquals(2, changes())
    }
}

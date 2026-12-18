package com.webianks.filmy.core.database

import android.content.Context
import androidx.room.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.sqlite.execSQL
import androidx.test.core.app.ApplicationProvider
import com.webianks.filmy.core.database.entity.ProfileEntity
import com.webianks.filmy.core.database.entity.StoredCollection
import com.webianks.filmy.core.database.entity.StoredGenre
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Upgrades a database shaped like the one 3.1.0 shipped (Room version 2) with the real
 * migrations. The v2 schema was never exported, so its tables are recreated from the 3.1.0
 * entities.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MigrationTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val path: String = context.getDatabasePath(DB_NAME).absolutePath
    private var db: FilmyDatabase? = null

    @Before
    fun createVersion2Database() {
        context.deleteDatabase(DB_NAME)
        context.getDatabasePath(DB_NAME).parentFile?.mkdirs()
        val connection = AndroidSQLiteDriver().open(path)
        try {
            connection.execSQL(
                """
                CREATE TABLE `movies` (
                    `id` INTEGER NOT NULL, `adult` INTEGER, `backdropPath` TEXT,
                    `genreIds` TEXT NOT NULL, `originalLanguage` TEXT, `originalTitle` TEXT,
                    `overview` TEXT, `popularity` REAL, `posterPath` TEXT, `releaseDate` TEXT,
                    `title` TEXT, `video` INTEGER, `voteAverage` REAL, `voteCount` INTEGER,
                    `type` INTEGER NOT NULL, PRIMARY KEY(`id`, `type`)
                )
                """.trimIndent()
            )
            connection.execSQL(
                """
                CREATE TABLE `movie_details` (
                    `id` INTEGER NOT NULL, `adult` INTEGER, `backdropPath` TEXT,
                    `belongsToCollection` TEXT, `budget` INTEGER, `genres` TEXT NOT NULL,
                    `homepage` TEXT, `imdbId` TEXT, `originalLanguage` TEXT,
                    `originalTitle` TEXT, `overview` TEXT, `popularity` REAL,
                    `posterPath` TEXT, `productionCompanies` TEXT NOT NULL,
                    `productionCountries` TEXT NOT NULL, `releaseDate` TEXT,
                    `revenue` INTEGER, `runtime` INTEGER, `spokenLanguages` TEXT NOT NULL,
                    `status` TEXT, `tagline` TEXT, `title` TEXT, `video` INTEGER,
                    `voteAverage` REAL, `voteCount` INTEGER, `trailers` TEXT,
                    `type` INTEGER NOT NULL, `favorite` INTEGER NOT NULL,
                    `watchlist` INTEGER NOT NULL, PRIMARY KEY(`id`, `type`)
                )
                """.trimIndent()
            )
            connection.execSQL(
                """
                INSERT INTO movie_details (
                    id, belongsToCollection, genres, productionCompanies, productionCountries,
                    spokenLanguages, title, type, favorite, watchlist
                ) VALUES (
                    550, '{"id":10,"name":"Saga","poster_path":"/p.jpg"}',
                    '[{"id":18,"name":"Drama"}]', '[]', '[]', '[]', 'Fight Club', 0, 1, 1
                )
                """.trimIndent()
            )
            connection.execSQL("PRAGMA user_version = 2")
        } finally {
            connection.close()
        }
    }

    @After
    fun tearDown() {
        db?.close()
        context.deleteDatabase(DB_NAME)
    }

    @Test
    fun `a 3_1_0 database upgrades to the current version and keeps saved titles`() = runTest {
        val migrated = buildFilmyDatabase(
            Room.databaseBuilder<FilmyDatabase>(context, path).setDriver(AndroidSQLiteDriver())
        ).also { db = it }

        // The first query runs the migrations and Room's check against the v5 schema.
        val saved = checkNotNull(migrated.movieDetailsDao().getDetailsOfType(550))
        assertEquals("Fight Club", saved.title)
        assertTrue(saved.watched)
        assertTrue(saved.watchlist)
        assertNull(saved.userRating)
        assertEquals(listOf(StoredGenre(18, "Drama")), saved.genres)
        assertEquals(StoredCollection(id = 10, name = "Saga", posterPath = "/p.jpg"), saved.belongsToCollection)

        migrated.accountDao().insert(ProfileEntity(id = 1, name = "Someone"))
        assertEquals(1, migrated.accountDao().getProfile().size)
    }

    private companion object {
        const val DB_NAME = "migration-test"
    }
}

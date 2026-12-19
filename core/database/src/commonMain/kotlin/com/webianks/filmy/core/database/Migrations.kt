package com.webianks.filmy.core.database

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/**
 * Renames `movie_details.favorite` to `watched`, adds the `videos` column and creates the
 * `profile` table. The rename rebuilds the table, as ALTER TABLE RENAME COLUMN needs SQLite
 * 3.25+, which minSdk 24 devices don't all have.
 */
internal val MIGRATION_2_4 = object : Migration(2, 4) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `movie_details_new` (
                `id` INTEGER NOT NULL, `adult` INTEGER, `backdropPath` TEXT,
                `belongsToCollection` TEXT, `budget` INTEGER, `genres` TEXT NOT NULL,
                `homepage` TEXT, `imdbId` TEXT, `originalLanguage` TEXT,
                `originalTitle` TEXT, `overview` TEXT, `popularity` REAL,
                `posterPath` TEXT, `productionCompanies` TEXT NOT NULL,
                `productionCountries` TEXT NOT NULL, `releaseDate` TEXT,
                `revenue` INTEGER, `runtime` INTEGER, `spokenLanguages` TEXT NOT NULL,
                `status` TEXT, `tagline` TEXT, `title` TEXT, `video` INTEGER,
                `voteAverage` REAL, `voteCount` INTEGER, `trailers` TEXT, `videos` TEXT,
                `type` INTEGER NOT NULL, `watched` INTEGER NOT NULL, `watchlist` INTEGER NOT NULL,
                PRIMARY KEY(`id`, `type`)
            )
            """.trimIndent()
        )
        connection.execSQL(
            """
            INSERT INTO movie_details_new (
                id, adult, backdropPath, belongsToCollection, budget, genres, homepage,
                imdbId, originalLanguage, originalTitle, overview, popularity, posterPath,
                productionCompanies, productionCountries, releaseDate, revenue, runtime,
                spokenLanguages, status, tagline, title, video, voteAverage, voteCount,
                trailers, videos, type, watched, watchlist
            )
            SELECT
                id, adult, backdropPath, belongsToCollection, budget, genres, homepage,
                imdbId, originalLanguage, originalTitle, overview, popularity, posterPath,
                productionCompanies, productionCountries, releaseDate, revenue, runtime,
                spokenLanguages, status, tagline, title, video, voteAverage, voteCount,
                trailers, NULL, type, favorite, watchlist
            FROM movie_details
            """.trimIndent()
        )
        connection.execSQL("DROP TABLE movie_details")
        connection.execSQL("ALTER TABLE movie_details_new RENAME TO movie_details")
        // IF NOT EXISTS: development builds already created it at v4.
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `profile` (
                `avatar` TEXT, `id` INTEGER, `iso6391` TEXT, `iso31661` TEXT,
                `name` TEXT, `includeAdult` INTEGER, `username` TEXT,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
    }
}

internal val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE movie_details ADD COLUMN userRating REAL")
    }
}

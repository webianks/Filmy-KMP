package com.webianks.filmy.core.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters
import com.webianks.filmy.core.database.dao.AccountDao
import com.webianks.filmy.core.database.dao.MovieDao
import com.webianks.filmy.core.database.dao.MovieDetailsDao
import com.webianks.filmy.core.database.entity.MovieDetailsEntity
import com.webianks.filmy.core.database.entity.MovieEntity
import com.webianks.filmy.core.database.entity.ProfileEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

/** The file name earlier Android versions used, so installs upgrade in place. */
internal const val DATABASE_NAME = "filmy"

@Database(
    entities = [MovieEntity::class, MovieDetailsEntity::class, ProfileEntity::class],
    version = 5,
    exportSchema = true,
)
@TypeConverters(Converters::class)
@ConstructedBy(FilmyDatabaseConstructor::class)
abstract class FilmyDatabase : RoomDatabase() {

    abstract fun movieDao(): MovieDao

    abstract fun movieDetailsDao(): MovieDetailsDao

    abstract fun accountDao(): AccountDao
}

// Room's KSP generates the actuals.
@Suppress("KotlinNoActualForExpect")
expect object FilmyDatabaseConstructor : RoomDatabaseConstructor<FilmyDatabase> {
    override fun initialize(): FilmyDatabase
}

/** [builder] comes from the platform, with its file path and SQLite driver already set. */
internal fun buildFilmyDatabase(builder: RoomDatabase.Builder<FilmyDatabase>): FilmyDatabase =
    builder
        .addMigrations(MIGRATION_2_4, MIGRATION_4_5)
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()

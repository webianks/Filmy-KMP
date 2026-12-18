package com.webianks.filmy.core.database.di

import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.webianks.filmy.core.database.DATABASE_NAME
import com.webianks.filmy.core.database.FilmyDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

internal actual val platformDatabaseModule: Module = module {
    factory<RoomDatabase.Builder<FilmyDatabase>> {
        Room.databaseBuilder<FilmyDatabase>(name = "${databaseDirectory()}/$DATABASE_NAME.db")
            .setDriver(BundledSQLiteDriver())
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun databaseDirectory(): String {
    val fileManager = NSFileManager.defaultManager
    val applicationSupport = requireNotNull(
        fileManager.URLForDirectory(
            NSApplicationSupportDirectory,
            NSUserDomainMask,
            null,
            true,
            null
        ),
    ) { "No Application Support directory" }
    val folder = requireNotNull(
        applicationSupport.URLByAppendingPathComponent(
            "database",
            isDirectory = true
        )
    )
    fileManager.createDirectoryAtURL(
        folder,
        withIntermediateDirectories = true,
        attributes = null,
        error = null
    )
    return requireNotNull(folder.path)
}

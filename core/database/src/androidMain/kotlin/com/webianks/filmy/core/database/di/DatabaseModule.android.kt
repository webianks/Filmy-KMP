package com.webianks.filmy.core.database.di

import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.webianks.filmy.core.database.DATABASE_NAME
import com.webianks.filmy.core.database.FilmyDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

// The framework's SQLite, which androidApp uses today: no bundled copy in the APK.
// androidApp's own Room instance opens the same file under the same name, so each sees the
// other's writes through multi-instance invalidation.
internal actual val platformDatabaseModule: Module = module {
    factory<RoomDatabase.Builder<FilmyDatabase>> {
        val context = androidContext()
        Room.databaseBuilder<FilmyDatabase>(
            context = context,
            name = context.getDatabasePath(DATABASE_NAME).absolutePath,
        ).setDriver(AndroidSQLiteDriver())
            .enableMultiInstanceInvalidation()
    }
}

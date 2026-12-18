package com.webianks.filmy.core.database.di

import com.webianks.filmy.core.database.FilmyDatabase
import com.webianks.filmy.core.database.buildFilmyDatabase
import org.koin.core.module.Module
import org.koin.dsl.module

/** Binds the platform's RoomDatabase.Builder<FilmyDatabase>, with its path and driver set. */
internal expect val platformDatabaseModule: Module

val databaseModule: Module = module {
    includes(platformDatabaseModule)
    single<FilmyDatabase> { buildFilmyDatabase(get()) }
    single { get<FilmyDatabase>().movieDao() }
    single { get<FilmyDatabase>().movieDetailsDao() }
    single { get<FilmyDatabase>().accountDao() }
}

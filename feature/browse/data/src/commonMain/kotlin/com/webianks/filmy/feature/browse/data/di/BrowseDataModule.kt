package com.webianks.filmy.feature.browse.data.di

import com.webianks.filmy.core.datastore.FilmyPreferences
import com.webianks.filmy.feature.browse.data.KtorBrowseRepository
import com.webianks.filmy.feature.browse.domain.BrowseRepository
import org.koin.core.module.Module
import org.koin.dsl.module

val browseDataModule: Module = module {
    single<BrowseRepository> { KtorBrowseRepository(get(), get<FilmyPreferences>().region) }
}

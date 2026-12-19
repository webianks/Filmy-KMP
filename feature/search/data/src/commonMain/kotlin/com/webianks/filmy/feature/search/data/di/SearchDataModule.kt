package com.webianks.filmy.feature.search.data.di

import com.webianks.filmy.feature.search.data.DataStoreRecentSearchesRepository
import com.webianks.filmy.feature.search.data.KtorSearchRepository
import com.webianks.filmy.feature.search.domain.RecentSearchesRepository
import com.webianks.filmy.feature.search.domain.SearchRepository
import org.koin.core.module.Module
import org.koin.dsl.module

val searchDataModule: Module = module {
    single<SearchRepository> { KtorSearchRepository(get()) }
    single<RecentSearchesRepository> { DataStoreRecentSearchesRepository(get()) }
}

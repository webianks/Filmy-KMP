package com.webianks.filmy.feature.details.data.di

import com.webianks.filmy.core.datastore.FilmyPreferences
import com.webianks.filmy.feature.details.data.BuildKonfig
import com.webianks.filmy.feature.details.data.KtorDetailsRepository
import com.webianks.filmy.feature.details.data.KtorRatingsRepository
import com.webianks.filmy.feature.details.domain.DetailsRepository
import com.webianks.filmy.feature.details.domain.RatingsRepository
import org.koin.core.module.Module
import org.koin.dsl.module

val detailsDataModule: Module = module {
    single<DetailsRepository> { KtorDetailsRepository(get(), get<FilmyPreferences>().region) }
    single<RatingsRepository> { KtorRatingsRepository(get(), BuildKonfig.OMDB_API_KEY) }
}

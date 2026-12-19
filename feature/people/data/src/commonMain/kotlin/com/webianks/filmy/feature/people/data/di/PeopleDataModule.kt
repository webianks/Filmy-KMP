package com.webianks.filmy.feature.people.data.di

import com.webianks.filmy.feature.people.data.KtorPeopleRepository
import com.webianks.filmy.feature.people.domain.PeopleRepository
import org.koin.core.module.Module
import org.koin.dsl.module

val peopleDataModule: Module = module {
    single<PeopleRepository> { KtorPeopleRepository(get()) }
}

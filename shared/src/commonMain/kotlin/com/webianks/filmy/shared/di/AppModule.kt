package com.webianks.filmy.shared.di

import com.webianks.filmy.core.data.di.dataModule
import com.webianks.filmy.core.database.di.databaseModule
import com.webianks.filmy.core.datastore.di.datastoreModule
import com.webianks.filmy.core.network.di.networkModule
import org.koin.core.module.Module
import org.koin.dsl.module

expect val platformAppModule: Module

val appModule = module {
    includes(
        platformAppModule,
        networkModule,
        databaseModule,
        datastoreModule,
        dataModule
    )
}

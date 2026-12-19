package com.webianks.filmy.core.network.di

import com.webianks.filmy.core.network.createHttpClient
import org.koin.core.module.Module
import org.koin.dsl.module

internal expect val platformNetworkModule: Module

val networkModule: Module = module {
    includes(platformNetworkModule)
    single {
        createHttpClient(
            engine = get(),
            config = get(),
            locale = get(),
            logger = get()
        )
    }
}

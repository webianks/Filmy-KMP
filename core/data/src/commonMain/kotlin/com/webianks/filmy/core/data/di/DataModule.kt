package com.webianks.filmy.core.data.di

import com.webianks.filmy.core.data.DataStoreRequestLocale
import com.webianks.filmy.core.network.RequestLocale
import org.koin.dsl.module

val dataModule = module {
    single<RequestLocale> { DataStoreRequestLocale(get()) }
}

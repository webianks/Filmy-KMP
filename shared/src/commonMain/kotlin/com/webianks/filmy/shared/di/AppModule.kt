package com.webianks.filmy.shared.di

import org.koin.core.module.Module
import org.koin.dsl.module

expect val platformAppModule: Module

val appModule = module {
    includes(platformAppModule)
}

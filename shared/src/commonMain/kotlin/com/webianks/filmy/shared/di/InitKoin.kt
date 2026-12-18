package com.webianks.filmy.shared.di

import com.webianks.filmy.core.domain.crash_reporting.CrashReporting
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

fun initKoin(config: KoinAppDeclaration? = null) {
    val koin = startKoin {
        config?.invoke(this)
        modules(appModule)
    }.koin

    // Every platform binds a CrashReporter, so get() fails loudly if one is missing.
    CrashReporting.install(koin.get())
}

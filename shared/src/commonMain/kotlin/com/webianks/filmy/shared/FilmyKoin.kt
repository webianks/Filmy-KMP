package com.webianks.filmy.shared

import com.webianks.filmy.core.domain.crash_reporting.CrashReporting
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration

/**
 * Starts Koin with the common modules plus [platformModules], once per process. Called by
 * startFilmyKoinAndroid() and setUpKoin(), never directly by the apps.
 */
internal fun startFilmyKoin(
    platformModules: List<Module> = emptyList(),
    config: KoinAppDeclaration = {},
) {
    val koin = startKoin {
        config()
        modules(commonModules + platformModules)
    }.koin

    // Every platform module binds a CrashReporter, so get() fails loudly if one is missing.
    CrashReporting.install(koin.get())
}

/** Modules every platform uses. Empty until code with dependencies moves into the modules. */
private val commonModules: List<Module> = emptyList()

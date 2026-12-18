package com.webianks.filmy.shared

import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration

/**
 * Starts Koin. Call it once per process, before anything asks Koin for an object:
 * - Android: FilmyApplication.onCreate(), with the Android-only module and androidContext().
 * - iOS: iOSApp.init(), through setUpKoin() in iosMain.
 *
 * [platformModules] hold what only each app can build (Firebase on Android, CrashKiOS on
 * iOS). Modules from core and the features go in [commonModules] as code moves into them.
 *
 * Hilt keeps building today's Android classes alongside this until Milestone 3 moves them.
 */
fun startFilmyKoin(
    platformModules: List<Module> = emptyList(),
    config: KoinAppDeclaration = {},
) {
    @Suppress("UNUSED_VARIABLE") // used once something is taken from the graph below
    val koin = startKoin {
        config()
        modules(commonModules + platformModules)
    }.koin

    // Things to take from the graph once it's built go here, for example installing the
    // crash reporter into its holder: Holder.install(koin.get()).
}

/** Modules every platform uses. Empty until code with dependencies moves into the modules. */
private val commonModules: List<Module> = emptyList()

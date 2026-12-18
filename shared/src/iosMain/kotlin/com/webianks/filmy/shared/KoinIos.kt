package com.webianks.filmy.shared

import org.koin.dsl.module

/**
 * Starts Koin on iOS. Swift calls it as `KoinIosKt.setUpKoin()` from iOSApp.init().
 *
 * Not named `initKoin`: Objective-C treats methods starting with "init" as initializers, so
 * Swift would see it as `doInitKoin()`.
 */
fun setUpKoin() {
    startFilmyKoin(platformModules = listOf(iosModule))
}

/** What only the iOS app can build, such as the CrashKiOS crash reporter. Empty for now. */
private val iosModule = module { }

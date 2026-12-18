package com.webianks.filmy.shared

import com.webianks.filmy.core.domain.crash_reporting.CrashReporter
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

/** What only the iOS app can build. */
private val iosModule = module {
    // Nothing is reported on iOS yet: CrashKiOS and the Firebase iOS SDK come later.
    single<CrashReporter> { CrashReporter.None }
}

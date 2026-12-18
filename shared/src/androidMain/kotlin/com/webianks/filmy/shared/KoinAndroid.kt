package com.webianks.filmy.shared

import android.content.Context
import com.webianks.filmy.core.domain.crash_reporting.CrashReporter
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

/**
 * Starts Koin on Android. FilmyApplication calls it first thing in onCreate().
 *
 * [isDebug] is androidApp's BuildConfig.DEBUG: generated in the app module, so it's passed in.
 */
fun startFilmyKoinAndroid(context: Context, isDebug: Boolean) {
    startFilmyKoin(platformModules = listOf(androidModule(isDebug))) {
        androidContext(context)
    }
}

/** What only Android can build: Firebase, and later Context-based pieces (DataStore, Room). */
private fun androidModule(isDebug: Boolean) = module {
    single<CrashReporter> { FirebaseCrashReporter(printStackTraces = isDebug) }
}

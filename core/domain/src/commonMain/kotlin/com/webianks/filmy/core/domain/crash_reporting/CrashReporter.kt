package com.webianks.filmy.core.domain.crash_reporting

/**
 * Somewhere to send failures the app recovers from, so they still get noticed.
 *
 * Common code only knows this interface. Each platform supplies the real one through Koin:
 * Crashlytics on Android (shared/src/androidMain), and on iOS for now [None].
 */
interface CrashReporter {
    fun recordNonFatal(throwable: Throwable)

    companion object {
        /** Reports nothing: the default until a reporter is installed, and in tests. */
        val None: CrashReporter = object : CrashReporter {
            override fun recordNonFatal(throwable: Throwable) = Unit
        }
    }
}

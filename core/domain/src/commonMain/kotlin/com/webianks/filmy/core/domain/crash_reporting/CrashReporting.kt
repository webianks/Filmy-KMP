package com.webianks.filmy.core.domain.crash_reporting

import com.webianks.filmy.core.domain.error.DataError
import com.webianks.filmy.core.domain.error.DataException
import kotlin.concurrent.Volatile
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.IOException

/**
 * Holds the app's [CrashReporter].
 * Koin builds the reporter, and startFilmyKoin() installs it
 * here once, so [reportNonFatal] can be called from anywhere without injecting it.
 */
object CrashReporting {
    @Volatile
    var reporter: CrashReporter = CrashReporter.None
        private set

    fun install(reporter: CrashReporter) {
        this.reporter = reporter
    }
}

/**
 * Records this handled failure as a non-fatal, so errors the app recovers from still show up.
 *
 * Coroutine cancellation is normal control flow, and connectivity failures (offline, timeouts)
 * aren't bugs, so neither is reported. A failing reporter never breaks the caller.
 */
fun Throwable.reportNonFatal() {
    if (this is CancellationException) return
    if (this is IOException) return
    if (this is DataException && error in CONNECTIVITY_ERRORS) return
    runCatching { CrashReporting.reporter.recordNonFatal(this) }
}

private val CONNECTIVITY_ERRORS = setOf(DataError.NO_INTERNET, DataError.REQUEST_TIMEOUT)

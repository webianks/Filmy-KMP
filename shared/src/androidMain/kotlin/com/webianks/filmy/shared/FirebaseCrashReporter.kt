package com.webianks.filmy.shared

import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.webianks.filmy.core.domain.crash_reporting.CrashReporter

/**
 * Sends non-fatals to Crashlytics. [printStackTraces] is the app's BuildConfig.DEBUG, passed
 * in because this module can't see androidApp's BuildConfig.
 *
 * getInstance() throws when Firebase isn't initialised (unit tests); reportNonFatal() wraps
 * every call, so that never reaches the caller.
 */
internal class FirebaseCrashReporter(private val printStackTraces: Boolean) : CrashReporter {
    override fun recordNonFatal(throwable: Throwable) {
        if (printStackTraces) throwable.printStackTrace()
        FirebaseCrashlytics.getInstance().recordException(throwable)
    }
}

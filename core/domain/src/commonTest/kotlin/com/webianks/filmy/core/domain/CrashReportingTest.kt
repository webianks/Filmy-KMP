package com.webianks.filmy.core.domain

import com.webianks.filmy.core.domain.crash_reporting.CrashReporter
import com.webianks.filmy.core.domain.crash_reporting.CrashReporting
import com.webianks.filmy.core.domain.crash_reporting.reportNonFatal
import com.webianks.filmy.core.domain.error.DataError
import com.webianks.filmy.core.domain.error.DataException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.io.IOException

class CrashReportingTest {

    /** Records what it's given instead of sending it anywhere. */
    private class FakeCrashReporter : CrashReporter {
        val recorded = mutableListOf<Throwable>()
        override fun recordNonFatal(throwable: Throwable) {
            recorded += throwable
        }
    }

    private val reporter = FakeCrashReporter()

    @BeforeTest
    fun installFake() = CrashReporting.install(reporter)

    // The holder is global: put the default back so no test leaks into the next.
    @AfterTest
    fun restoreDefault() = CrashReporting.install(CrashReporter.None)

    @Test
    fun `an unexpected failure is reported`() {
        val failure = IllegalStateException("boom")

        failure.reportNonFatal()

        assertEquals(listOf<Throwable>(failure), reporter.recorded)
    }

    @Test
    fun `coroutine cancellation is not reported`() {
        CancellationException("cancelled").reportNonFatal()

        assertTrue(reporter.recorded.isEmpty())
    }

    @Test
    fun `a connectivity failure is not reported`() {
        IOException("offline").reportNonFatal()

        assertTrue(reporter.recorded.isEmpty())
    }

    @Test
    fun `a wrapped connectivity failure is not reported`() {
        DataException(DataError.NO_INTERNET).reportNonFatal()
        DataException(DataError.REQUEST_TIMEOUT).reportNonFatal()

        assertTrue(reporter.recorded.isEmpty())
    }

    @Test
    fun `a server error is reported`() {
        val failure = DataException(DataError.SERVER)

        failure.reportNonFatal()

        assertEquals(listOf<Throwable>(failure), reporter.recorded)
    }

    @Test
    fun `a failing reporter does not crash the caller`() {
        CrashReporting.install(object : CrashReporter {
            override fun recordNonFatal(throwable: Throwable) = error("Crashlytics unavailable")
        })

        IllegalStateException("boom").reportNonFatal()
    }
}

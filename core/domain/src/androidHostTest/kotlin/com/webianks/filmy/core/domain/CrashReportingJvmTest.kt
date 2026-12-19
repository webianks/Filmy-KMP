package com.webianks.filmy.core.domain

import com.webianks.filmy.core.domain.crash_reporting.CrashReporter
import com.webianks.filmy.core.domain.crash_reporting.CrashReporting
import com.webianks.filmy.core.domain.crash_reporting.reportNonFatal
import java.net.SocketTimeoutException
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * On the JVM, kotlinx.io.IOException is a typealias for java.io.IOException, so the
 * connectivity errors Retrofit and OkHttp throw today are filtered out too.
 */
class CrashReportingJvmTest {

    @AfterTest
    fun restoreDefault() = CrashReporting.install(CrashReporter.None)

    @Test
    fun `java io failures from the network stack are not reported`() {
        val recorded = mutableListOf<Throwable>()
        CrashReporting.install(object : CrashReporter {
            override fun recordNonFatal(throwable: Throwable) {
                recorded += throwable
            }
        })

        java.io.IOException("offline").reportNonFatal()
        SocketTimeoutException("timeout").reportNonFatal()

        assertTrue(recorded.isEmpty())
    }
}

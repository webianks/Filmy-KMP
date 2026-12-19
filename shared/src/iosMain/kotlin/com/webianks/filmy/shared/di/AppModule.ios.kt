package com.webianks.filmy.shared.di

import com.webianks.filmy.core.domain.crash_reporting.CrashReporter
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformAppModule: Module = module {
    // Logged to the console until CrashKiOS and the Firebase iOS SDK come.
    single<CrashReporter> {
        object : CrashReporter {
            override fun recordNonFatal(throwable: Throwable) {
                println("Filmy non-fatal: ${throwable.stackTraceToString()}")
            }
        }
    }
}

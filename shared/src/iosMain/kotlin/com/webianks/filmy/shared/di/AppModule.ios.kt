package com.webianks.filmy.shared.di

import com.webianks.filmy.core.domain.crash_reporting.CrashReporter
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformAppModule: Module = module {
    // Nothing is reported on iOS yet: CrashKiOS and the Firebase iOS SDK come later.
    single<CrashReporter> { CrashReporter.None }
}

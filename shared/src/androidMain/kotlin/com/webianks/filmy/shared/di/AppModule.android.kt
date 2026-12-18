package com.webianks.filmy.shared.di

import android.content.pm.ApplicationInfo
import com.webianks.filmy.core.domain.crash_reporting.CrashReporter
import com.webianks.filmy.shared.FirebaseCrashReporter
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformAppModule: Module = module {
    single<CrashReporter> {
        val debuggable = (androidContext().applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        FirebaseCrashReporter(printStackTraces = debuggable)
    }
}

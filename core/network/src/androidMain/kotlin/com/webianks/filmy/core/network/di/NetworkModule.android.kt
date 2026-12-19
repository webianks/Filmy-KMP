package com.webianks.filmy.core.network.di

import android.content.pm.ApplicationInfo
import com.webianks.filmy.core.network.BuildKonfig
import com.webianks.filmy.core.network.TmdbConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.logging.ANDROID
import io.ktor.client.plugins.logging.Logger
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val platformNetworkModule: Module = module {
    single<HttpClientEngine> { OkHttp.create() }
    single<Logger> { Logger.ANDROID }
    single {
        TmdbConfig(
            accessToken = BuildKonfig.TMDB_ACCESS_TOKEN,
            isDebug = (androidContext().applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0,
        )
    }
}

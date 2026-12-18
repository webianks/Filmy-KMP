package com.webianks.filmy.core.network.di

import com.webianks.filmy.core.network.BuildKonfig
import com.webianks.filmy.core.network.TmdbConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.SIMPLE
import kotlin.experimental.ExperimentalNativeApi
import kotlin.native.Platform
import org.koin.core.module.Module
import org.koin.dsl.module

@OptIn(ExperimentalNativeApi::class)
internal actual val platformNetworkModule: Module = module {
    single<HttpClientEngine> { Darwin.create() }
    single<Logger> { Logger.SIMPLE }
    single {
        TmdbConfig(
            accessToken = BuildKonfig.TMDB_ACCESS_TOKEN,
            isDebug = Platform.isDebugBinary
        )
    }
}

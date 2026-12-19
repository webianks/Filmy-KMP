package com.webianks.filmy.shared.di

import com.webianks.filmy.core.datastore.FilmyPreferences
import com.webianks.filmy.core.datastore.SessionStore
import com.webianks.filmy.core.domain.crash_reporting.CrashReporter
import com.webianks.filmy.core.domain.library.LibraryRepository
import com.webianks.filmy.core.domain.lists.UserListsRepository
import com.webianks.filmy.core.domain.session.SessionRepository
import com.webianks.filmy.core.domain.sync.AccountSyncRepository
import com.webianks.filmy.core.network.RequestLocale
import com.webianks.filmy.core.network.TmdbConfig
import com.webianks.filmy.feature.search.domain.RecentSearchesRepository
import com.webianks.filmy.feature.search.domain.SearchRepository
import com.webianks.filmy.feature.search.presentation.SearchViewModel
import io.ktor.client.HttpClient
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.koinApplication

// Resolves everything the app binds, so a missing binding fails here instead of at runtime.
// Nothing is read or written: Room, DataStore and Ktor only touch disk or network when used.
fun assertCoreGraphResolves(platform: KoinAppDeclaration = {}) {
    val app = koinApplication {
        platform()
        modules(appModule)
    }
    try {
        with(app.koin) {
            get<CrashReporter>()
            get<HttpClient>()
            get<RequestLocale>()
            get<TmdbConfig>()
            get<FilmyPreferences>()
            get<SessionStore>()
            get<LibraryRepository>()
            get<SessionRepository>()
            get<UserListsRepository>()
            get<AccountSyncRepository>()
            get<SearchRepository>()
            get<RecentSearchesRepository>()
            get<SearchViewModel>()
        }
    } finally {
        app.close()
    }
}

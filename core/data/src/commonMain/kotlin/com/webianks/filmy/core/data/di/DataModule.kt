package com.webianks.filmy.core.data.di

import com.webianks.filmy.core.data.DataStoreRequestLocale
import com.webianks.filmy.core.data.library.RoomLibraryRepository
import com.webianks.filmy.core.data.lists.KtorUserListsRepository
import com.webianks.filmy.core.data.network.TmdbAccountApi
import com.webianks.filmy.core.data.network.TmdbDetailsApi
import com.webianks.filmy.core.data.session.DataStoreSessionRepository
import com.webianks.filmy.core.data.sync.KtorAccountSyncRepository
import com.webianks.filmy.core.domain.library.LibraryRepository
import com.webianks.filmy.core.domain.lists.UserListsRepository
import com.webianks.filmy.core.domain.session.SessionRepository
import com.webianks.filmy.core.domain.sync.AccountSyncRepository
import com.webianks.filmy.core.network.RequestLocale
import org.koin.dsl.module

val dataModule = module {
    single<RequestLocale> { DataStoreRequestLocale(get()) }
    single<LibraryRepository> { RoomLibraryRepository(get()) }
    single<SessionRepository> { DataStoreSessionRepository(get()) }
    single<UserListsRepository> { KtorUserListsRepository(get(), get()) }
    single<AccountSyncRepository> {
        KtorAccountSyncRepository(TmdbAccountApi(get()), TmdbDetailsApi(get()), get(), get(), get())
    }
}

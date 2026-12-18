package com.webianks.filmy.core.datastore.di

import com.webianks.filmy.core.datastore.DataStoreSessionStore
import com.webianks.filmy.core.datastore.FilmyPreferences
import com.webianks.filmy.core.datastore.SessionStore
import com.webianks.filmy.core.datastore.deviceCountryCode
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

internal val SettingsDataStore = named("settingsDataStore")
internal val AccountDataStore = named("accountDataStore")

/** Binds a DataStore<Preferences> for each of [SettingsDataStore] and [AccountDataStore]. */
internal expect val platformDatastoreModule: Module

val datastoreModule: Module = module {
    includes(platformDatastoreModule)
    single { FilmyPreferences(get(SettingsDataStore), ::deviceCountryCode) }
    single<SessionStore> { DataStoreSessionStore(get(AccountDataStore)) }
}

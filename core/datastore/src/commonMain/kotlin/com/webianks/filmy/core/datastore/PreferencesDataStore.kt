package com.webianks.filmy.core.datastore

import androidx.datastore.core.DataMigration
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import okio.Path.Companion.toPath

/** Settings: backed up. */
internal const val SETTINGS_FILE = "filmy_settings.preferences_pb"

/** The TMDB session and tokens: never backed up, and never moved to another device. */
internal const val ACCOUNT_FILE = "filmy_account.preferences_pb"

/** One per file per process: DataStore throws if a second one opens the same file. */
internal fun createPreferencesDataStore(
    path: String,
    migrations: List<DataMigration<Preferences>> = emptyList(),
): DataStore<Preferences> = PreferenceDataStoreFactory.createWithPath(
    migrations = migrations,
    produceFile = { path.toPath() },
)

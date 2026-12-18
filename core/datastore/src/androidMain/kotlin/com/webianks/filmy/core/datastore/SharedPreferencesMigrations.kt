package com.webianks.filmy.core.datastore

import android.content.Context
import androidx.datastore.core.DataMigration
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences

// NOT IN USE YET. A SharedPreferencesMigration deletes each key from SharedPreferences once it
// has copied it, and androidApp still reads those files: turning these on before androidApp
// reads DataStore would sign users out and reset their settings. Pass them to
// createPreferencesDataStore in the same change that moves androidApp over.

/** The default preferences file, PreferenceManager's `<package>_preferences`. */
internal fun settingsMigration(context: Context): DataMigration<Preferences> =
    SharedPreferencesMigration(
        context = context,
        sharedPreferencesName = "${context.packageName}_preferences",
        keysToMigrate = setOf("selectedCountry", "coldStart", "recentSearches", "themeKey"),
    )

internal fun accountMigration(context: Context): DataMigration<Preferences> =
    SharedPreferencesMigration(
        context = context,
        sharedPreferencesName = "filmy_account",
        keysToMigrate = setOf("sessionID", "userAccessToken", "accountObjectId"),
    )

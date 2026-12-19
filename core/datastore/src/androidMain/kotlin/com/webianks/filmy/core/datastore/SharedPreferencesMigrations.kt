package com.webianks.filmy.core.datastore

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.core.DataMigration
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences

// Each key is copied once, then deleted from SharedPreferences.

internal fun settingsMigration(context: Context): DataMigration<Preferences> =
    SharedPreferencesMigration(
        context = context,
        sharedPreferencesName = defaultPreferencesName(context),
        keysToMigrate = setOf("selectedCountry", "coldStart", "recentSearches", "themeKey"),
    )

internal fun accountMigration(context: Context): DataMigration<Preferences> =
    SharedPreferencesMigration(
        produceSharedPreferences = { accountPreferences(context) },
        keysToMigrate = AccountKeys,
    )

private val AccountKeys = setOf("sessionID", "userAccessToken", "accountObjectId")

private fun defaultPreferencesName(context: Context) = "${context.packageName}_preferences"

// Up to 3.1.0 the credentials sat in the default file. Moving them into filmy_account first keeps
// those users signed in.
private fun accountPreferences(context: Context): SharedPreferences {
    val account = context.getSharedPreferences("filmy_account", Context.MODE_PRIVATE)
    val defaults = context.getSharedPreferences(defaultPreferencesName(context), Context.MODE_PRIVATE)
    val legacyKeys = AccountKeys.filter { defaults.contains(it) }
    if (legacyKeys.isNotEmpty()) {
        val accountEditor = account.edit()
        legacyKeys.filterNot { account.contains(it) }
            .forEach { accountEditor.putString(it, defaults.getString(it, null)) }
        accountEditor.commit()
        val defaultsEditor = defaults.edit()
        legacyKeys.forEach { defaultsEditor.remove(it) }
        defaultsEditor.commit()
    }
    return account
}

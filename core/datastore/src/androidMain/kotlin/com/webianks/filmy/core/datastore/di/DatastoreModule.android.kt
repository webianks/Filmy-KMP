package com.webianks.filmy.core.datastore.di

import com.webianks.filmy.core.datastore.ACCOUNT_FILE
import com.webianks.filmy.core.datastore.SETTINGS_FILE
import com.webianks.filmy.core.datastore.accountMigration
import com.webianks.filmy.core.datastore.createPreferencesDataStore
import com.webianks.filmy.core.datastore.settingsMigration
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

// Files under filesDir/datastore/. The account file is excluded from backup and device
// transfer in androidApp's data_extraction_rules.xml and backup_rules.xml.
internal actual val platformDatastoreModule: Module = module {
    single(SettingsDataStore) {
        createPreferencesDataStore(
            androidContext().filesDir.resolve("datastore/$SETTINGS_FILE").absolutePath,
            migrations = listOf(settingsMigration(androidContext())),
        )
    }
    single(AccountDataStore) {
        createPreferencesDataStore(
            androidContext().filesDir.resolve("datastore/$ACCOUNT_FILE").absolutePath,
            migrations = listOf(accountMigration(androidContext())),
        )
    }
}

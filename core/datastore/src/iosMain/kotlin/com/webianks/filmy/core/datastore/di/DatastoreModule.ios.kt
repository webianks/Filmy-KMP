package com.webianks.filmy.core.datastore.di

import com.webianks.filmy.core.datastore.ACCOUNT_FILE
import com.webianks.filmy.core.datastore.SETTINGS_FILE
import com.webianks.filmy.core.datastore.createPreferencesDataStore
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURLIsExcludedFromBackupKey
import platform.Foundation.NSUserDomainMask

internal actual val platformDatastoreModule: Module = module {
    single(SettingsDataStore) {
        createPreferencesDataStore("${directory("settings", excludeFromBackup = false)}/$SETTINGS_FILE")
    }
    single(AccountDataStore) {
        // Until the session moves to the Keychain: at least keep it out of iCloud backups.
        createPreferencesDataStore("${directory("account", excludeFromBackup = true)}/$ACCOUNT_FILE")
    }
}

/** A folder in Application Support, which the user can't see in the Files app. */
@OptIn(ExperimentalForeignApi::class)
private fun directory(name: String, excludeFromBackup: Boolean): String {
    val fileManager = NSFileManager.defaultManager
    val applicationSupport = requireNotNull(
        fileManager.URLForDirectory(NSApplicationSupportDirectory, NSUserDomainMask, null, true, null),
    ) { "No Application Support directory" }
    val folder = requireNotNull(applicationSupport.URLByAppendingPathComponent(name, isDirectory = true))
    fileManager.createDirectoryAtURL(folder, withIntermediateDirectories = true, attributes = null, error = null)
    if (excludeFromBackup) folder.setResourceValue(true, forKey = NSURLIsExcludedFromBackupKey, error = null)
    return requireNotNull(folder.path)
}

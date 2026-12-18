package com.webianks.filmy.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.test.TestScope
import okio.FileSystem
import okio.Path
import kotlin.random.Random

/** A DataStore on a fresh temp file, closed with the test. */
internal class TestDataStores {
    private val files = mutableListOf<Path>()

    fun TestScope.newDataStore(): DataStore<Preferences> {
        val file = FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "filmy-test-${Random.nextLong().toULong()}.preferences_pb"
        files += file
        return PreferenceDataStoreFactory.createWithPath(scope = backgroundScope, produceFile = { file })
    }

    fun deleteAll() {
        files.forEach { FileSystem.SYSTEM.delete(it, mustExist = false) }
    }
}

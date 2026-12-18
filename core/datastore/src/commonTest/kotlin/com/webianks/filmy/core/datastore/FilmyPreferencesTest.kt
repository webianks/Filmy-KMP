package com.webianks.filmy.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.webianks.filmy.core.model.ThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FilmyPreferencesTest {

    private val stores = TestDataStores()
    private lateinit var dataStore: DataStore<Preferences>

    @AfterTest
    fun deleteFiles() = stores.deleteAll()

    private fun TestScope.preferences(deviceCountry: String? = "IN"): FilmyPreferences {
        dataStore = with(stores) { newDataStore() }
        return FilmyPreferences(dataStore) { deviceCountry }
    }

    @Test
    fun regionIsTheUsersChoice() = runTest {
        val preferences = preferences()

        preferences.setRegion("DE")

        assertEquals("DE", preferences.region.first())
    }

    @Test
    fun regionFallsBackToTheDeviceCountry() = runTest {
        assertEquals("IN", preferences(deviceCountry = "IN").region.first())
    }

    @Test
    fun regionFallsBackToUsWithoutADeviceCountry() = runTest {
        assertEquals("US", preferences(deviceCountry = "").region.first())
        assertEquals("US", preferences(deviceCountry = null).region.first())
    }

    @Test
    fun coldStartIsTrueUntilDone() = runTest {
        val preferences = preferences()
        assertTrue(preferences.isColdStart.first())

        preferences.setColdStartDone()

        assertEquals(false, preferences.isColdStart.first())
    }

    @Test
    fun recentSearchesAreNewestFirstWithoutCaseDuplicates() = runTest {
        val preferences = preferences()

        preferences.addRecentSearch("dune")
        preferences.addRecentSearch("  Arrival ")
        preferences.addRecentSearch("DUNE")
        preferences.addRecentSearch("   ")

        assertEquals(listOf("DUNE", "Arrival"), preferences.recentSearches.first())
    }

    @Test
    fun recentSearchesKeepTheNewestEight() = runTest {
        val preferences = preferences()

        (1..10).forEach { preferences.addRecentSearch("query $it") }

        assertEquals((10 downTo 3).map { "query $it" }, preferences.recentSearches.first())
    }

    @Test
    fun recentSearchesCanBeRemovedAndCleared() = runTest {
        val preferences = preferences()
        listOf("a", "b", "c").forEach { preferences.addRecentSearch(it) }

        preferences.removeRecentSearch("B")
        assertEquals(listOf("c", "a"), preferences.recentSearches.first())

        preferences.clearRecentSearches()
        assertEquals(emptyList(), preferences.recentSearches.first())
    }

    @Test
    fun valuesAreStoredAsAndroidAppStoresThem() = runTest {
        val preferences = preferences()

        preferences.addRecentSearch("a")
        preferences.addRecentSearch("b")
        preferences.setThemeMode(ThemeMode.Dark)

        val stored = dataStore.data.first()
        assertEquals("b\u0001a", stored[FilmyPreferences.Keys.RECENT_SEARCHES])
        assertEquals("MODE_NIGHT_YES", stored[FilmyPreferences.Keys.THEME_MODE])
    }

    @Test
    fun themeModeFollowsTheSystemUntilSet() = runTest {
        val preferences = preferences()
        assertEquals(ThemeMode.FollowSystem, preferences.themeMode.first())

        preferences.setThemeMode(ThemeMode.Light)

        assertEquals(ThemeMode.Light, preferences.themeMode.first())
    }

    @Test
    fun anUnknownStoredThemeFollowsTheSystem() = runTest {
        val preferences = preferences()
        dataStore.edit { it[FilmyPreferences.Keys.THEME_MODE] = "MODE_NIGHT_AUTO_BATTERY" }

        assertEquals(ThemeMode.FollowSystem, preferences.themeMode.first())
    }
}

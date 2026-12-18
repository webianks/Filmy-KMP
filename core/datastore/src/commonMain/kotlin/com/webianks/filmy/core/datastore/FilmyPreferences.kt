package com.webianks.filmy.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.webianks.filmy.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import okio.IOException

/**
 * The app's settings. Keys and stored values are androidApp's SharedPreferences ones, so
 * SharedPreferencesMigration can copy them across unchanged.
 */
class FilmyPreferences internal constructor(
    private val dataStore: DataStore<Preferences>,
    private val deviceCountry: () -> String?,
) {
    private val preferences: Flow<Preferences> = dataStore.data.catch { error ->
        // An unreadable file reads as empty settings rather than crashing the screen.
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    /** The user's chosen country, else the device's, else "US". */
    val region: Flow<String> = preferences
        .map { it[Keys.REGION] ?: deviceCountry()?.takeIf { country -> country.isNotBlank() } ?: DEFAULT_REGION }
        .distinctUntilChanged()

    suspend fun setRegion(countryCode: String) {
        dataStore.edit { it[Keys.REGION] = countryCode }
    }

    /** True until onboarding has been shown once. */
    val isColdStart: Flow<Boolean> = preferences.map { it[Keys.COLD_START] ?: true }.distinctUntilChanged()

    suspend fun setColdStartDone() {
        dataStore.edit { it[Keys.COLD_START] = false }
    }

    /** Newest first, at most [RECENT_SEARCHES_LIMIT]. */
    val recentSearches: Flow<List<String>> = preferences.map { it.recentSearches() }.distinctUntilChanged()

    /** Moves [query] to the front, dropping an earlier copy that differs only in case. */
    suspend fun addRecentSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        dataStore.edit { prefs ->
            val updated = listOf(trimmed) + prefs.recentSearches().filterNot { it.equals(trimmed, ignoreCase = true) }
            prefs[Keys.RECENT_SEARCHES] = updated.take(RECENT_SEARCHES_LIMIT).joinToString(RECENT_SEARCHES_DELIMITER)
        }
    }

    suspend fun removeRecentSearch(query: String) {
        dataStore.edit { prefs ->
            prefs[Keys.RECENT_SEARCHES] = prefs.recentSearches()
                .filterNot { it.equals(query, ignoreCase = true) }
                .joinToString(RECENT_SEARCHES_DELIMITER)
        }
    }

    suspend fun clearRecentSearches() {
        dataStore.edit { it.remove(Keys.RECENT_SEARCHES) }
    }

    val themeMode: Flow<ThemeMode> = preferences
        .map { prefs -> ThemeMode.entries.firstOrNull { it.storedValue == prefs[Keys.THEME_MODE] } ?: ThemeMode.FollowSystem }
        .distinctUntilChanged()

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[Keys.THEME_MODE] = mode.storedValue }
    }

    private fun Preferences.recentSearches(): List<String> =
        this[Keys.RECENT_SEARCHES]?.split(RECENT_SEARCHES_DELIMITER)?.filter { it.isNotBlank() }.orEmpty()

    internal object Keys {
        val REGION = stringPreferencesKey("selectedCountry")
        val COLD_START = booleanPreferencesKey("coldStart")
        val RECENT_SEARCHES = stringPreferencesKey("recentSearches")
        val THEME_MODE = stringPreferencesKey("themeKey")
    }

    internal companion object {
        const val DEFAULT_REGION = "US"
        const val RECENT_SEARCHES_LIMIT = 8
        const val RECENT_SEARCHES_DELIMITER = "\u0001"

        /** androidApp's values, which name AppCompatDelegate's night modes. */
        val ThemeMode.storedValue: String
            get() = when (this) {
                ThemeMode.Light -> "MODE_NIGHT_NO"
                ThemeMode.Dark -> "MODE_NIGHT_YES"
                ThemeMode.FollowSystem -> "MODE_NIGHT_FOLLOW_SYSTEM"
            }
    }
}

package com.webianks.filmy.core.datastore

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.webianks.filmy.core.model.ThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SharedPreferencesMigrationsTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val defaults = context.getSharedPreferences("${context.packageName}_preferences", Context.MODE_PRIVATE)
    private val account = context.getSharedPreferences("filmy_account", Context.MODE_PRIVATE)

    private fun settings() = FilmyPreferences(
        createPreferencesDataStore(
            context.filesDir.resolve("datastore/$SETTINGS_FILE").absolutePath,
            listOf(settingsMigration(context)),
        ),
        deviceCountry = { "US" },
    )

    private fun session(): SessionStore = DataStoreSessionStore(
        createPreferencesDataStore(
            context.filesDir.resolve("datastore/$ACCOUNT_FILE").absolutePath,
            listOf(accountMigration(context)),
        ),
    )

    @Test
    fun `settings are copied across, then removed from SharedPreferences`() = runTest {
        defaults.edit()
            .putString("selectedCountry", "IN")
            .putBoolean("coldStart", false)
            .putString("themeKey", "MODE_NIGHT_YES")
            .putString("recentSearches", "Dune\u0001Heat")
            .putString("unrelated", "kept")
            .commit()

        val preferences = settings()

        assertEquals("IN", preferences.region.first())
        assertFalse(preferences.isColdStart.first())
        assertEquals(ThemeMode.Dark, preferences.themeMode.first())
        assertEquals(listOf("Dune", "Heat"), preferences.recentSearches.first())
        assertFalse(defaults.contains("selectedCountry"))
        assertEquals("kept", defaults.getString("unrelated", null))
    }

    @Test
    fun `a signed-in user stays signed in`() = runTest {
        account.edit()
            .putString("sessionID", "session")
            .putString("userAccessToken", "token")
            .putString("accountObjectId", "account-object-id")
            .commit()

        val store = session()

        assertEquals("session", store.sessionId.first())
        assertEquals(UserAccess("token", "account-object-id"), store.userAccess.first())
        assertFalse(account.contains("sessionID"))
    }

    @Test
    fun `credentials stored by 3_1_0 and older in the default file are moved too`() = runTest {
        defaults.edit()
            .putString("sessionID", "session")
            .putString("userAccessToken", "token")
            .putString("accountObjectId", "account-object-id")
            .commit()

        val store = session()

        assertEquals("session", store.sessionId.first())
        assertEquals(UserAccess("token", "account-object-id"), store.userAccess.first())
        assertFalse(defaults.contains("sessionID"))
        assertFalse(defaults.contains("userAccessToken"))
    }

    @Test
    fun `a stale legacy login never replaces the current one`() = runTest {
        defaults.edit().putString("sessionID", "stale").commit()
        account.edit().putString("sessionID", "current").commit()

        val store = session()

        assertEquals("current", store.sessionId.first())
        assertNull(store.userAccess.first())
        assertFalse(defaults.contains("sessionID"))
    }
}

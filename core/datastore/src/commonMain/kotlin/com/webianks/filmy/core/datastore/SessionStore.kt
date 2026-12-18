package com.webianks.filmy.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import okio.IOException

/**
 * The signed-in user's TMDB credentials. An interface because on iOS they belong in the
 * Keychain; for now both platforms keep them in a DataStore file of their own, out of backups.
 */
interface SessionStore {
    /** The v3 session id: non-null while signed in. */
    val sessionId: Flow<String?>

    /**
     * The v4 access token and the account it belongs to, which lists need. Null for someone
     * who signed in before lists moved to v4: they need to sign in once more.
     */
    val userAccess: Flow<UserAccess?>

    suspend fun setSessionId(sessionId: String?)

    suspend fun setUserAccess(userAccess: UserAccess?)

    /** Signs out: forgets everything. */
    suspend fun clear()
}

data class UserAccess(
    val accessToken: String,
    val accountObjectId: String,
) {
    override fun toString() = "UserAccess(accessToken=██, accountObjectId=$accountObjectId)"
}

internal class DataStoreSessionStore(private val dataStore: DataStore<Preferences>) : SessionStore {

    private val preferences: Flow<Preferences> = dataStore.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    override val sessionId: Flow<String?> =
        preferences.map { it[Keys.SESSION_ID] }.distinctUntilChanged()

    override val userAccess: Flow<UserAccess?> = preferences.map { prefs ->
        val accessToken = prefs[Keys.USER_ACCESS_TOKEN] ?: return@map null
        val accountObjectId = prefs[Keys.ACCOUNT_OBJECT_ID] ?: return@map null
        UserAccess(accessToken, accountObjectId)
    }.distinctUntilChanged()

    override suspend fun setSessionId(sessionId: String?) {
        dataStore.edit { prefs ->
            if (sessionId == null) prefs.remove(Keys.SESSION_ID) else prefs[Keys.SESSION_ID] =
                sessionId
        }
    }

    override suspend fun setUserAccess(userAccess: UserAccess?) {
        dataStore.edit { prefs ->
            if (userAccess == null) {
                prefs.remove(Keys.USER_ACCESS_TOKEN)
                prefs.remove(Keys.ACCOUNT_OBJECT_ID)
            } else {
                prefs[Keys.USER_ACCESS_TOKEN] = userAccess.accessToken
                prefs[Keys.ACCOUNT_OBJECT_ID] = userAccess.accountObjectId
            }
        }
    }

    override suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    /** androidApp's keys in filmy_account, for SharedPreferencesMigration. */
    internal object Keys {
        val SESSION_ID = stringPreferencesKey("sessionID")
        val USER_ACCESS_TOKEN = stringPreferencesKey("userAccessToken")
        val ACCOUNT_OBJECT_ID = stringPreferencesKey("accountObjectId")
    }
}

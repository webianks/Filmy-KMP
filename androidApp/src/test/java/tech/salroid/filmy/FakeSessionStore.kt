package tech.salroid.filmy

import com.webianks.filmy.core.datastore.SessionStore
import com.webianks.filmy.core.datastore.UserAccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FakeSessionStore(sessionId: String? = null, userAccess: UserAccess? = null) : SessionStore {
    override val sessionId: StateFlow<String?> = MutableStateFlow(sessionId)
    override val userAccess: StateFlow<UserAccess?> = MutableStateFlow(userAccess)

    override suspend fun setSessionId(sessionId: String?) {
        (this.sessionId as MutableStateFlow).value = sessionId
    }

    override suspend fun setUserAccess(userAccess: UserAccess?) {
        (this.userAccess as MutableStateFlow).value = userAccess
    }

    override suspend fun clear() {
        setSessionId(null)
        setUserAccess(null)
    }
}

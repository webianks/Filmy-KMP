package com.webianks.filmy.core.data

import com.webianks.filmy.core.datastore.SessionStore
import com.webianks.filmy.core.datastore.UserAccess
import kotlinx.coroutines.flow.MutableStateFlow

class FakeSessionStore(
    sessionId: String? = null,
    userAccess: UserAccess? = null,
) : SessionStore {
    override val sessionId = MutableStateFlow(sessionId)
    override val userAccess = MutableStateFlow(userAccess)

    override suspend fun setSessionId(sessionId: String?) {
        this.sessionId.value = sessionId
    }

    override suspend fun setUserAccess(userAccess: UserAccess?) {
        this.userAccess.value = userAccess
    }

    override suspend fun clear() {
        sessionId.value = null
        userAccess.value = null
    }
}

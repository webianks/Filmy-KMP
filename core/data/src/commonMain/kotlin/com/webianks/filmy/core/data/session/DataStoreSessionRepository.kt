package com.webianks.filmy.core.data.session

import com.webianks.filmy.core.datastore.SessionStore
import com.webianks.filmy.core.domain.session.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal class DataStoreSessionRepository(
    sessionStore: SessionStore,
) : SessionRepository {

    override val isLoggedIn: Flow<Boolean> =
        sessionStore.sessionId.map { it != null }.distinctUntilChanged()

    override val canManageLists: Flow<Boolean> =
        sessionStore.userAccess.map { it != null }.distinctUntilChanged()
}

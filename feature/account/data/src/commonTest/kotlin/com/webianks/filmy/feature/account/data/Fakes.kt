package com.webianks.filmy.feature.account.data

import com.webianks.filmy.core.database.dao.AccountDao
import com.webianks.filmy.core.database.entity.ProfileEntity
import com.webianks.filmy.core.datastore.SessionStore
import com.webianks.filmy.core.datastore.UserAccess
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeSessionStore(sessionId: String? = null, userAccess: UserAccess? = null) : SessionStore {
    override val sessionId = MutableStateFlow(sessionId)
    override val userAccess = MutableStateFlow(userAccess)
    override suspend fun setSessionId(sessionId: String?) { this.sessionId.value = sessionId }
    override suspend fun setUserAccess(userAccess: UserAccess?) { this.userAccess.value = userAccess }
    override suspend fun clear() {
        sessionId.value = null
        userAccess.value = null
    }
}

internal class FakeAccountDao(vararg profiles: ProfileEntity) : AccountDao {
    val profiles = MutableStateFlow(profiles.toList())
    override suspend fun insert(profile: ProfileEntity) {
        profiles.value = profiles.value.filterNot { it.id == profile.id } + profile
    }
    override suspend fun delete(profile: ProfileEntity): Int {
        profiles.value -= profile
        return 1
    }
    override suspend fun deleteAll(): Int = profiles.value.size.also { profiles.value = emptyList() }
    override suspend fun getProfile() = profiles.value
    override fun getProfileFlow() = profiles
}

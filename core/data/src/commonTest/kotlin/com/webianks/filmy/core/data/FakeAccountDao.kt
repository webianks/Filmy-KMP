package com.webianks.filmy.core.data

import com.webianks.filmy.core.database.dao.AccountDao
import com.webianks.filmy.core.database.entity.ProfileEntity
import kotlinx.coroutines.flow.MutableStateFlow

class FakeAccountDao(vararg profiles: ProfileEntity) : AccountDao {

    private val profiles = MutableStateFlow(profiles.toList())

    override suspend fun insert(profile: ProfileEntity) {
        profiles.value = profiles.value.filterNot { it.id == profile.id } + profile
    }

    override suspend fun delete(profile: ProfileEntity): Int {
        val before = profiles.value.size
        profiles.value = profiles.value.filterNot { it.id == profile.id }
        return before - profiles.value.size
    }

    override suspend fun deleteAll(): Int {
        val count = profiles.value.size
        profiles.value = emptyList()
        return count
    }

    override suspend fun getProfile() = profiles.value

    override fun getProfileFlow() = profiles
}

package com.webianks.filmy.feature.account.presentation

import com.webianks.filmy.core.domain.error.DataError
import com.webianks.filmy.core.domain.error.DataException
import com.webianks.filmy.core.domain.library.LibraryRepository
import com.webianks.filmy.core.domain.lists.UserListsRepository
import com.webianks.filmy.core.domain.session.SessionRepository
import com.webianks.filmy.core.domain.sync.AccountSyncRepository
import com.webianks.filmy.core.model.MediaDetails
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.model.Page
import com.webianks.filmy.core.model.ThemeMode
import com.webianks.filmy.core.model.UserList
import com.webianks.filmy.core.model.UserListItem
import com.webianks.filmy.feature.account.domain.AccountSettingsRepository
import com.webianks.filmy.feature.account.domain.AuthRepository
import com.webianks.filmy.feature.account.domain.OnboardingRepository
import com.webianks.filmy.feature.account.domain.Profile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow

private fun offline(): Nothing = throw DataException(DataError.NO_INTERNET)

internal class FakeAuth : AuthRepository {
    override val profile = MutableStateFlow<Profile?>(null)
    val calls = mutableListOf<String>()
    var failing = mutableSetOf<String>()

    private fun call(name: String) {
        calls += name
        if (name in failing) offline()
    }

    override suspend fun createRequestToken(): String {
        call("createRequestToken")
        return "req"
    }
    override suspend fun completeLogin(requestToken: String) {
        call("completeLogin $requestToken")
        profile.value = Profile(7, "Ada", "ada", null, null)
    }
    override suspend fun logout() {
        call("logout")
        profile.value = null
    }
    override suspend fun clearStaleProfile() = call("clearStaleProfile")
}

internal class FakeSession(canManageLists: Boolean = true) : SessionRepository {
    override val isLoggedIn = MutableStateFlow(canManageLists)
    override val canManageLists = MutableStateFlow(canManageLists)
}

internal class FakeSettings : AccountSettingsRepository {
    override val themeMode = MutableStateFlow(ThemeMode.FollowSystem)
    override val region = MutableStateFlow("US")
    override val isOnboarded = MutableStateFlow(false)
    override suspend fun setThemeMode(mode: ThemeMode) { themeMode.value = mode }
    override suspend fun setRegion(countryCode: String) { region.value = countryCode }
    override suspend fun completeOnboarding(countryCode: String) {
        region.value = countryCode
        isOnboarded.value = true
    }
}

internal class FakeOnboarding(var posters: List<String>? = listOf("/a.jpg"), var country: String? = "DE") : OnboardingRepository {
    override suspend fun trendingPosterPaths() = posters ?: offline()
    override suspend fun detectCountry() = country
}

internal class FakeLists : UserListsRepository {
    val lists = mutableListOf<UserList>()
    val items = mutableMapOf<Int, List<UserListItem>>()
    val failing = mutableSetOf<String>()
    val calls = mutableListOf<String>()
    var pageSize = 2

    private fun call(name: String) {
        calls += name
        if (name in failing) offline()
    }

    override suspend fun getLists(page: Int): Page<UserList> {
        call("getLists")
        return Page(lists.toList(), 1, 1)
    }
    override suspend fun getListItems(listId: Int, page: Int): Page<UserListItem> {
        call("getListItems $listId $page")
        val all = items[listId].orEmpty()
        return Page(all.drop((page - 1) * pageSize).take(pageSize), page, (all.size + pageSize - 1) / pageSize)
    }
    override suspend fun createList(name: String, description: String): UserList {
        call("createList $name")
        return UserList(99, name, null, 0, null).also { lists += it }
    }
    override suspend fun deleteList(listId: Int) = call("deleteList $listId")
    override suspend fun isInList(listId: Int, mediaId: Int, type: MediaType) = false
    override suspend fun addToList(listId: Int, mediaId: Int, type: MediaType) = true
    override suspend fun removeFromList(listId: Int, mediaId: Int, type: MediaType): Boolean {
        call("removeFromList $listId $mediaId")
        return true
    }
}

internal class FakeLibrary : LibraryRepository {
    val watched = MutableStateFlow<List<MediaDetails>>(emptyList())
    val watchlist = MutableStateFlow<List<MediaDetails>>(emptyList())
    val saved = mutableListOf<MediaDetails>()
    override suspend fun save(item: MediaDetails) { saved += item }
    override fun observeWatched(): Flow<List<MediaDetails>> = watched
    override fun observeWatchlist(): Flow<List<MediaDetails>> = watchlist
    override suspend fun getItem(id: Int, type: MediaType): MediaDetails? = null
    override suspend fun saveAll(items: List<MediaDetails>) = items.forEach { save(it) }
    override suspend fun delete(id: Int, type: MediaType) = Unit
    override fun observeItem(id: Int, type: MediaType): Flow<MediaDetails?> = emptyFlow()
    override fun observeRated(): Flow<List<MediaDetails>> = emptyFlow()
    override fun observeWatchedUnrated(): Flow<List<MediaDetails>> = emptyFlow()
    override val watchStateChanges: Flow<Unit> = emptyFlow()
}

internal class FakeSync(var accepts: Boolean = true) : AccountSyncRepository {
    var syncs = 0
    override suspend fun syncIfNeeded() { syncs++ }
    override suspend fun pushItemState(item: MediaDetails, previous: MediaDetails?) = accepts
    override suspend fun pushRating(item: MediaDetails) = accepts
}

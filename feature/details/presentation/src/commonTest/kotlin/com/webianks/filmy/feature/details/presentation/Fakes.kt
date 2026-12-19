package com.webianks.filmy.feature.details.presentation

import com.webianks.filmy.core.domain.error.DataError
import com.webianks.filmy.core.domain.error.DataException
import com.webianks.filmy.core.domain.library.LibraryRepository
import com.webianks.filmy.core.domain.lists.UserListsRepository
import com.webianks.filmy.core.domain.session.SessionRepository
import com.webianks.filmy.core.domain.sync.AccountSyncRepository
import com.webianks.filmy.core.model.Credits
import com.webianks.filmy.core.model.ExternalIds
import com.webianks.filmy.core.model.MediaDetails
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.model.Page
import com.webianks.filmy.core.model.UserList
import com.webianks.filmy.core.model.UserListItem
import com.webianks.filmy.feature.details.domain.DetailsRepository
import com.webianks.filmy.feature.details.domain.ExternalRatings
import com.webianks.filmy.feature.details.domain.ExternalScore
import com.webianks.filmy.feature.details.domain.Franchise
import com.webianks.filmy.feature.details.domain.Keyword
import com.webianks.filmy.feature.details.domain.MediaImages
import com.webianks.filmy.feature.details.domain.RatingsRepository
import com.webianks.filmy.feature.details.domain.RelatedTitle
import com.webianks.filmy.feature.details.domain.Review
import com.webianks.filmy.feature.details.domain.SeasonDetails
import com.webianks.filmy.feature.details.domain.ShowDetails
import com.webianks.filmy.feature.details.domain.WatchProviders
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map

private fun offline(): Nothing = throw DataException(DataError.NO_INTERNET)

internal class FakeDetails(
    var movie: MediaDetails? = MediaDetails(550, MediaType.MOVIE, title = "Fight Club", imdbId = "tt0137523"),
    var show: ShowDetails? = null,
) : DetailsRepository {
    var offline = false
    val credits = Credits(emptyList(), emptyList())
    var externalIds = ExternalIds("tt0137523", null, null, null)

    private fun <T> answer(value: T?): T = if (offline || value == null) offline() else value

    override suspend fun movie(id: Int) = answer(movie)
    override suspend fun show(id: Int) = answer(show)
    override suspend fun credits(id: Int, type: MediaType) = answer(credits)
    override suspend fun similar(id: Int, type: MediaType) = answer(listOf(RelatedTitle(1, type, "Similar", null, null)))
    override suspend fun recommendations(id: Int, type: MediaType) = answer(emptyList<RelatedTitle>())
    override suspend fun reviews(id: Int, type: MediaType) = answer(listOf(Review("r", "Ann", "<p>Great</p>", "2020-01-02T00:00:00Z", null)))
    override suspend fun watchProviders(id: Int, type: MediaType) = answer(WatchProviders("link", emptyList()))
    override suspend fun certification(id: Int, type: MediaType) = answer("R")
    override suspend fun keywords(id: Int, type: MediaType) = answer(listOf(Keyword(1, "fight")))
    override suspend fun images(id: Int, type: MediaType) = answer(MediaImages((1..10).map { "/b$it.jpg" }, emptyList()))
    override suspend fun externalIds(id: Int, type: MediaType) = answer(externalIds)
    override suspend fun season(showId: Int, seasonNumber: Int) = answer(SeasonDetails(5, seasonNumber, "Season 1", null, null, emptyList()))
    override suspend fun franchise(id: Int) = answer(Franchise(id, "Star Wars", null, null, null, emptyList()))
}

internal class FakeRatings : RatingsRepository {
    val requested = mutableListOf<String>()
    override suspend fun ratings(imdbId: String): ExternalRatings {
        requested += imdbId
        return ExternalRatings(imdbId, listOf(ExternalScore("Internet Movie Database", "8.8/10")), null, "Won 1 Oscar")
    }
    override suspend fun episodeRatings(showImdbId: String, seasonNumber: Int): Map<Int, String> {
        requested += "$showImdbId/$seasonNumber"
        return mapOf(1 to "8.9/10")
    }
}

internal class FakeLibrary(vararg items: MediaDetails) : LibraryRepository {
    val items = MutableStateFlow(items.associateBy { it.id to it.type })
    override suspend fun save(item: MediaDetails) { items.value += (item.id to item.type) to item }
    override suspend fun saveAll(items: List<MediaDetails>) = items.forEach { save(it) }
    override suspend fun delete(id: Int, type: MediaType) { items.value -= (id to type) }
    override suspend fun getItem(id: Int, type: MediaType) = items.value[id to type]
    override fun observeItem(id: Int, type: MediaType): Flow<MediaDetails?> = items.map { it[id to type] }
    override fun observeWatched(): Flow<List<MediaDetails>> = emptyFlow()
    override fun observeWatchlist(): Flow<List<MediaDetails>> = emptyFlow()
    override fun observeRated(): Flow<List<MediaDetails>> = emptyFlow()
    override fun observeWatchedUnrated(): Flow<List<MediaDetails>> = emptyFlow()
    override val watchStateChanges: Flow<Unit> = emptyFlow()
}

internal class FakeSync(var accepts: Boolean = true) : AccountSyncRepository {
    val pushed = mutableListOf<MediaDetails>()
    override suspend fun syncIfNeeded() = Unit
    override suspend fun pushItemState(item: MediaDetails, previous: MediaDetails?) = accepts.also { pushed += item }
    override suspend fun pushRating(item: MediaDetails) = accepts.also { pushed += item }
}

internal class FakeSession(canManageLists: Boolean = true) : SessionRepository {
    override val isLoggedIn = MutableStateFlow(canManageLists)
    override val canManageLists = MutableStateFlow(canManageLists)
}

internal class FakeLists : UserListsRepository {
    val lists = mutableListOf(UserList(1, "Faves", null, 2, null), UserList(2, "Later", null, 0, null))
    val members = mutableSetOf(1)
    var accepts = true

    override suspend fun getLists(page: Int) = Page(lists.toList(), 1, 1)
    override suspend fun getListItems(listId: Int, page: Int) = Page(emptyList<UserListItem>(), 1, 1)
    override suspend fun createList(name: String, description: String) = UserList(9, name, null, 5, null).also { lists += it }
    override suspend fun deleteList(listId: Int) = Unit
    override suspend fun isInList(listId: Int, mediaId: Int, type: MediaType) = listId in members
    override suspend fun addToList(listId: Int, mediaId: Int, type: MediaType) = accepts
    override suspend fun removeFromList(listId: Int, mediaId: Int, type: MediaType) = accepts
}

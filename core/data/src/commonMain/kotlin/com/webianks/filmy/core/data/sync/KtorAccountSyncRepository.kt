package com.webianks.filmy.core.data.sync

import com.webianks.filmy.core.data.dtos.AccountMediaDto
import com.webianks.filmy.core.data.dtos.AccountMediaPageDto
import com.webianks.filmy.core.data.mappers.toModel
import com.webianks.filmy.core.data.network.TmdbAccount
import com.webianks.filmy.core.data.network.TmdbAccountApi
import com.webianks.filmy.core.data.network.TmdbDetailsApi
import com.webianks.filmy.core.database.dao.AccountDao
import com.webianks.filmy.core.datastore.SessionStore
import com.webianks.filmy.core.domain.crash_reporting.reportNonFatal
import com.webianks.filmy.core.domain.library.LibraryRepository
import com.webianks.filmy.core.domain.sync.AccountSyncRepository
import com.webianks.filmy.core.model.MediaDetails
import com.webianks.filmy.core.model.MediaType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit

internal class KtorAccountSyncRepository(
    private val accountApi: TmdbAccountApi,
    private val detailsApi: TmdbDetailsApi,
    private val library: LibraryRepository,
    private val sessionStore: SessionStore,
    private val accountDao: AccountDao,
) : AccountSyncRepository {

    private data class MediaKey(val id: Int, val type: MediaType)

    private data class RemoteState(
        val favorite: Boolean = false,
        val watchlist: Boolean = false,
        val rating: Float? = null,
    )

    private val syncMutex = Mutex()
    private var syncedSessionId: String? = null

    override suspend fun syncIfNeeded() = syncMutex.withLock {
        val account = signedInAccount() ?: return@withLock
        if (account.sessionId == syncedSessionId) return@withLock
        syncedSessionId = account.sessionId
        try {
            val remote = pull(account)
            pushLocalOnly(account, remote)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.reportNonFatal()
        }
    }

    override suspend fun pushItemState(item: MediaDetails, previous: MediaDetails?): Boolean {
        val account = signedInAccount() ?: return true

        val wasWatched = previous?.watched ?: false
        val wasWatchlisted = previous?.watchlist ?: false
        val watchedChanged = item.watched != wasWatched
        val watchlistChanged = item.watchlist != wasWatchlisted
        if (!watchedChanged && !watchlistChanged) return true

        suspend fun pushFavorite(value: Boolean) = succeeded {
            accountApi.markFavorite(account, item.type, item.id, value)
        }

        suspend fun pushWatchlist(value: Boolean) = succeeded {
            accountApi.markWatchlist(account, item.type, item.id, value)
        }

        val (favoritePushed, watchlistPushed) = coroutineScope {
            val favorite = async { if (watchedChanged) pushFavorite(item.watched) else true }
            val watchlist = async { if (watchlistChanged) pushWatchlist(item.watchlist) else true }
            favorite.await() to watchlist.await()
        }
        if (favoritePushed && watchlistPushed) return true

        // Best effort: put back the half that went through, so TMDB matches the local rollback.
        if (watchedChanged && favoritePushed) pushFavorite(wasWatched)
        if (watchlistChanged && watchlistPushed) pushWatchlist(wasWatchlisted)
        return false
    }

    override suspend fun pushRating(item: MediaDetails): Boolean {
        val sessionId = sessionStore.sessionId.first() ?: return true
        return succeeded {
            val rating = item.userRating
            if (rating != null) {
                accountApi.rate(sessionId, item.type, item.id, rating)
            } else {
                accountApi.deleteRating(sessionId, item.type, item.id)
            }
        }
    }

    private suspend fun signedInAccount(): TmdbAccount? {
        val sessionId = sessionStore.sessionId.first() ?: return null
        val accountId = accountDao.getProfile().firstOrNull()?.id ?: return null
        return TmdbAccount(accountId, sessionId)
    }

    // Saves what TMDB has that the library doesn't match yet, in one batch, and returns it all.
    private suspend fun pull(account: TmdbAccount): Map<MediaKey, RemoteState> {
        val remote = mutableMapOf<MediaKey, RemoteState>()
        coroutineScope {
            val favorites = MediaType.entries.map { type ->
                async { type to allPages { accountApi.favorites(account, type, it) } }
            }
            val watchlist = MediaType.entries.map { type ->
                async { type to allPages { accountApi.watchlist(account, type, it) } }
            }
            val rated = MediaType.entries.map { type ->
                async { type to allPages { accountApi.rated(account, type, it) } }
            }
            favorites.awaitAll().forEach { (type, items) -> remote.mark(type, items) { copy(favorite = true) } }
            watchlist.awaitAll().forEach { (type, items) -> remote.mark(type, items) { copy(watchlist = true) } }
            rated.awaitAll().forEach { (type, items) -> remote.mark(type, items) { copy(rating = it.rating) } }
        }

        val changed = remote.mapNotNull { (key, state) ->
            val existing = library.getItem(key.id, key.type)
            if (existing != null &&
                existing.watched == state.favorite &&
                existing.watchlist == state.watchlist &&
                existing.userRating == state.rating
            ) {
                return@mapNotNull null
            }
            try {
                val details = when (key.type) {
                    MediaType.MOVIE -> detailsApi.movie(key.id).toModel()
                    MediaType.TV -> detailsApi.tv(key.id).toModel(existing)
                }
                details?.copy(watched = state.favorite, watchlist = state.watchlist, userRating = state.rating)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.reportNonFatal()
                null
            }
        }
        library.saveAll(changed)
        return remote
    }

    // Pushes what's only in the library, such as items marked before signing in.
    private suspend fun pushLocalOnly(account: TmdbAccount, remote: Map<MediaKey, RemoteState>) {
        val watched = library.observeWatched().first()
        val watchlist = library.observeWatchlist().first()
        val rated = library.observeRated().first()

        // Several at once, but few enough not to trip TMDB's rate limit.
        val permits = Semaphore(MAX_PARALLEL_PUSHES)
        coroutineScope {
            fun push(block: suspend () -> Unit) {
                launch { permits.withPermit { succeeded(block) } }
            }

            watched.filter { remote[it.key]?.favorite != true }.forEach { item ->
                push { accountApi.markFavorite(account, item.type, item.id, favorite = true) }
            }
            watchlist.filter { remote[it.key]?.watchlist != true }.forEach { item ->
                push { accountApi.markWatchlist(account, item.type, item.id, watchlist = true) }
            }
            rated.filter { remote[it.key]?.rating == null }.forEach { item ->
                val rating = item.userRating ?: return@forEach
                push { accountApi.rate(account.sessionId, item.type, item.id, rating) }
            }
        }
    }

    private suspend fun allPages(fetch: suspend (page: Int) -> AccountMediaPageDto): List<AccountMediaDto> {
        val items = mutableListOf<AccountMediaDto>()
        var page = 1
        do {
            val response = fetch(page)
            items += response.results
            val totalPages = response.totalPages ?: 1
            page++
        } while (page <= totalPages)
        return items
    }

    private fun MutableMap<MediaKey, RemoteState>.mark(
        type: MediaType,
        items: List<AccountMediaDto>,
        change: RemoteState.(AccountMediaDto) -> RemoteState,
    ) {
        items.forEach { item ->
            val key = MediaKey(item.id ?: return@forEach, type)
            this[key] = (this[key] ?: RemoteState()).change(item)
        }
    }

    private val MediaDetails.key get() = MediaKey(id, type)

    private suspend fun succeeded(block: suspend () -> Unit): Boolean = try {
        block()
        true
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        e.reportNonFatal()
        false
    }

    private companion object {
        const val MAX_PARALLEL_PUSHES = 5
    }
}

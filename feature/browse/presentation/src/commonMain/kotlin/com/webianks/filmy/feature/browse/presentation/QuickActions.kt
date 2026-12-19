package com.webianks.filmy.feature.browse.presentation

import com.webianks.filmy.core.domain.library.LibraryRepository
import com.webianks.filmy.core.domain.sync.AccountSyncRepository
import com.webianks.filmy.core.model.MediaDetails
import com.webianks.filmy.core.ui.component.QuickActionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

// The long-press menu on a poster. Changes keep whatever the library already has for the title,
// and are put back if TMDB doesn't take them.
internal class QuickActions(
    private val library: LibraryRepository,
    private val sync: AccountSyncRepository,
    private val scope: CoroutineScope,
) {
    suspend fun state(item: MediaPreview): QuickActionState {
        val saved = library.getItem(item.id, item.type)
        return QuickActionState(isWatchlisted = saved?.watchlist ?: false, isWatched = saved?.watched ?: false)
    }

    fun toggleWatchlist(item: MediaPreview) = toggle(item) { it.copy(watchlist = !it.watchlist) }

    fun toggleWatched(item: MediaPreview) = toggle(item) { it.copy(watched = !it.watched) }

    private fun toggle(item: MediaPreview, change: (MediaDetails) -> MediaDetails) {
        scope.launch {
            val current = (library.getItem(item.id, item.type) ?: MediaDetails(id = item.id, type = item.type))
                .copy(title = item.title, posterPath = item.posterPath)
            val updated = change(current)
            library.save(updated)
            if (!sync.pushItemState(updated, previous = current)) library.save(current)
        }
    }
}

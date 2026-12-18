package com.webianks.filmy.core.domain.sync

import com.webianks.filmy.core.model.MediaDetails

// Keeps the library and the user's TMDB account in step. Watched is a TMDB favorite.
interface AccountSyncRepository {

    // Once per app run while signed in: pulls TMDB's favorites, watchlist and ratings into the
    // library, then pushes what's only local. It only adds, never removes, on either side.
    suspend fun syncIfNeeded()

    // Pushes the watched and watchlist fields that differ from previous. True when signed out.
    // False when a push failed: undo the local change. A push that did go through is undone too.
    suspend fun pushItemState(item: MediaDetails, previous: MediaDetails?): Boolean

    // Sets the rating on TMDB, or deletes it when null. Same true and false as pushItemState.
    suspend fun pushRating(item: MediaDetails): Boolean
}

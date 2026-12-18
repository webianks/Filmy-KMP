package com.webianks.filmy.core.domain.library

import com.webianks.filmy.core.model.MediaDetails
import com.webianks.filmy.core.model.MediaType
import kotlinx.coroutines.flow.Flow

interface LibraryRepository {

    suspend fun getItem(id: Int, type: MediaType): MediaDetails?

    fun observeItem(id: Int, type: MediaType): Flow<MediaDetails?>

    fun observeWatched(): Flow<List<MediaDetails>>

    fun observeWatchlist(): Flow<List<MediaDetails>>

    fun observeRated(): Flow<List<MediaDetails>>

    fun observeWatchedUnrated(): Flow<List<MediaDetails>>

    suspend fun save(item: MediaDetails)

    suspend fun saveAll(items: List<MediaDetails>)

    suspend fun delete(id: Int, type: MediaType)

    // Emits after a write changes watched, watchlist or a rating, so the widgets can refresh.
    val watchStateChanges: Flow<Unit>
}

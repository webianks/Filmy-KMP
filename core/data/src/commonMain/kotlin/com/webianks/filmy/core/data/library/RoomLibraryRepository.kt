package com.webianks.filmy.core.data.library

import androidx.room.immediateTransaction
import androidx.room.useWriterConnection
import com.webianks.filmy.core.data.mappers.toEntity
import com.webianks.filmy.core.data.mappers.toModel
import com.webianks.filmy.core.data.mappers.toStored
import com.webianks.filmy.core.database.FilmyDatabase
import com.webianks.filmy.core.database.entity.MovieDetailsEntity
import com.webianks.filmy.core.domain.library.LibraryRepository
import com.webianks.filmy.core.model.MediaDetails
import com.webianks.filmy.core.model.MediaType
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map

internal class RoomLibraryRepository(
    private val database: FilmyDatabase,
) : LibraryRepository {

    private val dao = database.movieDetailsDao()

    private val changes = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    override val watchStateChanges: Flow<Unit> = changes.asSharedFlow()

    override suspend fun getItem(id: Int, type: MediaType): MediaDetails? =
        dao.getDetailsOfType(id, type.toStored())?.toModel()

    override fun observeItem(id: Int, type: MediaType): Flow<MediaDetails?> =
        dao.getDetailsFlow(id, type.toStored()).map { it?.toModel() }

    override fun observeWatched(): Flow<List<MediaDetails>> = dao.getAllWatched().toModels()

    override fun observeWatchlist(): Flow<List<MediaDetails>> = dao.getAllWatchlist().toModels()

    override fun observeRated(): Flow<List<MediaDetails>> = dao.getAllRated().toModels()

    override fun observeWatchedUnrated(): Flow<List<MediaDetails>> =
        dao.getWatchedUnrated().toModels()

    override suspend fun save(item: MediaDetails) {
        saveAll(listOf(item))
    }

    // One transaction for the lot, so the list Flows emit once rather than once per item.
    override suspend fun saveAll(items: List<MediaDetails>) {
        if (items.isEmpty()) return
        val watchStateChanged = database.useWriterConnection { transactor ->
            transactor.immediateTransaction {
                items.map { upsert(it.toEntity()) }.any { it }
            }
        }
        if (watchStateChanged) changes.tryEmit(Unit)
    }

    override suspend fun delete(id: Int, type: MediaType) {
        dao.delete(MovieDetailsEntity(id = id, type = type.toStored()))
        changes.tryEmit(Unit)
    }

    // Runs inside saveAll's transaction, so two callers can't both insert the same id and type.
    private suspend fun upsert(entity: MovieDetailsEntity): Boolean {
        val existing = dao.getDetailsOfType(entity.id, entity.type)
        return if (existing != null) {
            dao.updateDetails(entity)
            existing.watched != entity.watched ||
                    existing.watchlist != entity.watchlist ||
                    existing.userRating != entity.userRating
        } else {
            dao.insert(entity)
            entity.watched || entity.watchlist
        }
    }

    private fun Flow<List<MovieDetailsEntity>>.toModels(): Flow<List<MediaDetails>> =
        map { rows -> rows.map { it.toModel() } }
}

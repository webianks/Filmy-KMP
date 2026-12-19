package com.webianks.filmy.core.data

import com.webianks.filmy.core.domain.library.LibraryRepository
import com.webianks.filmy.core.model.MediaDetails
import com.webianks.filmy.core.model.MediaType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeLibraryRepository(vararg items: MediaDetails) : LibraryRepository {

    private val items = MutableStateFlow(items.associateBy { it.id to it.type })
    val savedBatches = mutableListOf<List<MediaDetails>>()

    val all: List<MediaDetails> get() = items.value.values.toList()

    override suspend fun getItem(id: Int, type: MediaType) = items.value[id to type]

    override fun observeItem(id: Int, type: MediaType): Flow<MediaDetails?> = items.map { it[id to type] }

    override fun observeWatched() = filtered { it.watched }

    override fun observeWatchlist() = filtered { it.watchlist }

    override fun observeRated() = filtered { it.userRating != null }

    override fun observeWatchedUnrated() = filtered { it.watched && it.userRating == null }

    override suspend fun save(item: MediaDetails) = saveAll(listOf(item))

    override suspend fun saveAll(items: List<MediaDetails>) {
        savedBatches += items
        this.items.value += items.associateBy { it.id to it.type }
    }

    override suspend fun delete(id: Int, type: MediaType) {
        items.value -= (id to type)
    }

    override val watchStateChanges = MutableSharedFlow<Unit>()

    private fun filtered(keep: (MediaDetails) -> Boolean): Flow<List<MediaDetails>> =
        items.map { all -> all.values.filter(keep) }
}

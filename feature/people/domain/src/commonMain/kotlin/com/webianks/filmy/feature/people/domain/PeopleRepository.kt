package com.webianks.filmy.feature.people.domain

import androidx.paging.PagingData
import com.webianks.filmy.core.model.Credits
import com.webianks.filmy.core.model.ExternalIds
import com.webianks.filmy.core.model.MediaType
import kotlinx.coroutines.flow.Flow

// Everything but popularPeople throws DataException.
interface PeopleRepository {
    fun popularPeople(): Flow<PagingData<Person>>

    suspend fun credits(mediaId: Int, type: MediaType): Credits

    suspend fun personDetails(personId: Int): PersonDetails

    suspend fun personCredits(personId: Int): PersonCredits

    suspend fun externalIds(personId: Int): ExternalIds

    // The movies or shows a person acted in.
    suspend fun filmography(personId: Int, type: MediaType): List<CreditedTitle>
}

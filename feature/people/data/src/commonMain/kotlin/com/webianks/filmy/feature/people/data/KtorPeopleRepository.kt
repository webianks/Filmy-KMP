package com.webianks.filmy.feature.people.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.webianks.filmy.core.data.dtos.CreditsDto
import com.webianks.filmy.core.data.dtos.ExternalIdsDto
import com.webianks.filmy.core.data.mappers.toModel
import com.webianks.filmy.core.data.network.safeCall
import com.webianks.filmy.core.model.Credits
import com.webianks.filmy.core.model.ExternalIds
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.feature.people.domain.CreditedTitle
import com.webianks.filmy.feature.people.domain.PeopleRepository
import com.webianks.filmy.feature.people.domain.Person
import com.webianks.filmy.feature.people.domain.PersonCredits
import com.webianks.filmy.feature.people.domain.PersonDetails
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.flow.Flow

internal class KtorPeopleRepository(private val client: HttpClient) : PeopleRepository {

    override fun popularPeople(): Flow<PagingData<Person>> =
        Pager(PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false)) { PopularPeoplePagingSource(client) }.flow

    override suspend fun credits(mediaId: Int, type: MediaType): Credits =
        safeCall { client.get("${type.path}/$mediaId/credits").body<CreditsDto>() }.toModel()

    override suspend fun personDetails(personId: Int): PersonDetails =
        safeCall { client.get("person/$personId").body<PersonDetailsDto>() }.toModel(personId)

    override suspend fun personCredits(personId: Int): PersonCredits =
        safeCall { client.get("person/$personId/combined_credits").body<CombinedCreditsDto>() }.toModel()

    override suspend fun externalIds(personId: Int): ExternalIds =
        safeCall { client.get("person/$personId/external_ids").body<ExternalIdsDto>() }.toModel()

    override suspend fun filmography(personId: Int, type: MediaType): List<CreditedTitle> =
        safeCall { client.get("person/$personId/${type.path}_credits").body<FilmographyDto>() }
            .cast.mapNotNull { it.toModel() }

    private companion object {
        const val PAGE_SIZE = 20
    }
}

package com.webianks.filmy.feature.details.data

import com.webianks.filmy.core.data.dtos.CreditsDto
import com.webianks.filmy.core.data.dtos.ExternalIdsDto
import com.webianks.filmy.core.data.dtos.MovieDetailsDto
import com.webianks.filmy.core.data.mappers.toModel
import com.webianks.filmy.core.data.network.safeCall
import com.webianks.filmy.core.domain.error.DataError
import com.webianks.filmy.core.domain.error.DataException
import com.webianks.filmy.core.model.Credits
import com.webianks.filmy.core.model.ExternalIds
import com.webianks.filmy.core.model.MediaDetails
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.feature.details.domain.DetailsRepository
import com.webianks.filmy.feature.details.domain.Franchise
import com.webianks.filmy.feature.details.domain.Keyword
import com.webianks.filmy.feature.details.domain.MediaImages
import com.webianks.filmy.feature.details.domain.RelatedTitle
import com.webianks.filmy.feature.details.domain.Review
import com.webianks.filmy.feature.details.domain.SeasonDetails
import com.webianks.filmy.feature.details.domain.ShowDetails
import com.webianks.filmy.feature.details.domain.WatchProviders
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

internal class KtorDetailsRepository(
    private val client: HttpClient,
    private val region: Flow<String>,
) : DetailsRepository {

    override suspend fun movie(id: Int): MediaDetails =
        safeCall { client.get("movie/$id") { withVideos() }.body<MovieDetailsDto>() }.toModel()
            ?: throw DataException(DataError.SERVER)

    override suspend fun show(id: Int): ShowDetails =
        safeCall { client.get("tv/$id") { withVideos() }.body<ShowDetailsDto>() }.toModel()
            ?: throw DataException(DataError.SERVER)

    override suspend fun credits(id: Int, type: MediaType): Credits =
        safeCall { client.get("${type.path}/$id/credits").body<CreditsDto>() }.toModel()

    override suspend fun similar(id: Int, type: MediaType): List<RelatedTitle> = related(id, type, "similar")

    override suspend fun recommendations(id: Int, type: MediaType): List<RelatedTitle> =
        related(id, type, "recommendations")

    override suspend fun reviews(id: Int, type: MediaType): List<Review> =
        safeCall { client.get("${type.path}/$id/reviews").body<ReviewsDto>() }.results.mapNotNull { it.toModel() }

    override suspend fun watchProviders(id: Int, type: MediaType): WatchProviders? =
        safeCall { client.get("${type.path}/$id/watch/providers").body<WatchProvidersDto>() }
            .forRegion(region.first())

    override suspend fun certification(id: Int, type: MediaType): String? = when (type) {
        MediaType.MOVIE -> safeCall { client.get("movie/$id/release_dates").body<ReleaseDatesDto>() }
            .certification(region.first())
        MediaType.TV -> safeCall { client.get("tv/$id/content_ratings").body<ContentRatingsDto>() }
            .certification(region.first())
    }

    override suspend fun keywords(id: Int, type: MediaType): List<Keyword> =
        safeCall { client.get("${type.path}/$id/keywords").body<KeywordsDto>() }.toModels()

    override suspend fun images(id: Int, type: MediaType): MediaImages =
        safeCall { client.get("${type.path}/$id/images").body<ImagesDto>() }.toModel()

    override suspend fun externalIds(id: Int, type: MediaType): ExternalIds =
        safeCall { client.get("${type.path}/$id/external_ids").body<ExternalIdsDto>() }.toModel()

    override suspend fun season(showId: Int, seasonNumber: Int): SeasonDetails =
        safeCall { client.get("tv/$showId/season/$seasonNumber").body<SeasonDetailsDto>() }.toModel()
            ?: throw DataException(DataError.SERVER)

    override suspend fun franchise(id: Int): Franchise =
        safeCall { client.get("collection/$id").body<FranchiseDto>() }.toModel()
            ?: throw DataException(DataError.SERVER)

    private suspend fun related(id: Int, type: MediaType, kind: String): List<RelatedTitle> =
        safeCall { client.get("${type.path}/$id/$kind").body<RelatedPageDto>() }.results.mapNotNull { it.toModel(type) }

    // Trailers in the user's language are often missing, so English and language-less ones too.
    private fun HttpRequestBuilder.withVideos() {
        parameter("append_to_response", "videos")
        parameter("include_video_language", "en,null")
    }
}

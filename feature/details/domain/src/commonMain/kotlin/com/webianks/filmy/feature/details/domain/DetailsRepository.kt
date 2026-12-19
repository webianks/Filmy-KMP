package com.webianks.filmy.feature.details.domain

import com.webianks.filmy.core.model.Credits
import com.webianks.filmy.core.model.ExternalIds
import com.webianks.filmy.core.model.MediaDetails
import com.webianks.filmy.core.model.MediaType

// Every call throws DataException when TMDB can't be reached or answers with an error.
interface DetailsRepository {

    suspend fun movie(id: Int): MediaDetails

    suspend fun show(id: Int): ShowDetails

    suspend fun credits(id: Int, type: MediaType): Credits

    suspend fun similar(id: Int, type: MediaType): List<RelatedTitle>

    suspend fun recommendations(id: Int, type: MediaType): List<RelatedTitle>

    suspend fun reviews(id: Int, type: MediaType): List<Review>

    // Null when the title can't be watched anywhere in the user's region or the US.
    suspend fun watchProviders(id: Int, type: MediaType): WatchProviders?

    // The age rating in the user's region, else in the US.
    suspend fun certification(id: Int, type: MediaType): String?

    suspend fun keywords(id: Int, type: MediaType): List<Keyword>

    suspend fun images(id: Int, type: MediaType): MediaImages

    suspend fun externalIds(id: Int, type: MediaType): ExternalIds

    suspend fun season(showId: Int, seasonNumber: Int): SeasonDetails

    suspend fun franchise(id: Int): Franchise
}

interface RatingsRepository {

    suspend fun ratings(imdbId: String): ExternalRatings

    // IMDb ratings by episode number, such as "8.4/10", for the episodes that have one.
    suspend fun episodeRatings(showImdbId: String, seasonNumber: Int): Map<Int, String>
}

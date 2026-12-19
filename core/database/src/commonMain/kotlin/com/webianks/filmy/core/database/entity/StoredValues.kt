package com.webianks.filmy.core.database.entity

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Values kept as JSON in a TEXT column. The serial names match what androidApp has written to
// existing installs, so renaming one would lose that column's data on upgrade.

@Serializable
data class StoredCollection(
    @SerialName("id") val id: Int? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
)

@Serializable
data class StoredGenre(
    @SerialName("id") val id: Int? = null,
    @SerialName("name") val name: String? = null,
)

@Serializable
data class StoredProductionCompany(
    @SerialName("id") val id: Int? = null,
    @SerialName("logo_path") val logoPath: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("origin_country") val originCountry: String? = null,
)

@Serializable
data class StoredProductionCountry(
    @SerialName("iso_3166_1") val iso31661: String? = null,
    @SerialName("name") val name: String? = null,
)

@Serializable
data class StoredSpokenLanguage(
    @SerialName("english_name") val englishName: String? = null,
    @SerialName("iso_639_1") val iso6391: String? = null,
    @SerialName("name") val name: String? = null,
)

@Serializable
data class StoredTrailers(
    @SerialName("quicktime") val quicktime: List<String> = emptyList(),
    @SerialName("youtube") val youtube: List<StoredYoutubeTrailer> = emptyList(),
)

@Serializable
data class StoredYoutubeTrailer(
    @SerialName("name") val name: String? = null,
    @SerialName("size") val size: String? = null,
    @SerialName("source") val source: String? = null,
    @SerialName("type") val type: String? = null,
)

@Serializable
data class StoredVideos(
    @SerialName("results") val results: List<StoredVideo> = emptyList(),
)

@Serializable
data class StoredVideo(
    @SerialName("id") val id: String? = null,
    @SerialName("key") val key: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("site") val site: String? = null,
    @SerialName("size") val size: Int? = null,
    @SerialName("type") val type: String? = null,
)

@Serializable
data class StoredAvatar(
    @SerialName("gravatar") val gravatar: StoredGravatar? = null,
    @SerialName("tmdb") val tmdb: StoredTmdbAvatar? = null,
)

@Serializable
data class StoredGravatar(
    @SerialName("hash") val hash: String? = null,
)

@Serializable
data class StoredTmdbAvatar(
    @SerialName("avatar_path") val avatarPath: String? = null,
)

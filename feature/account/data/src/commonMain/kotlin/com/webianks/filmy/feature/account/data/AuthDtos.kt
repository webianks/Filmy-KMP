package com.webianks.filmy.feature.account.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class CreateRequestTokenDto(@SerialName("redirect_to") val redirectTo: String)

@Serializable
internal data class RequestTokenDto(@SerialName("request_token") val requestToken: String)

@Serializable
internal data class AccessTokenDto(@SerialName("access_token") val accessToken: String)

@Serializable
internal data class SessionIdDto(@SerialName("session_id") val sessionId: String)

@Serializable
internal data class AuthResponseDto(
    @SerialName("request_token") val requestToken: String? = null,
    @SerialName("access_token") val accessToken: String? = null,
    @SerialName("account_id") val accountId: String? = null,
    @SerialName("session_id") val sessionId: String? = null,
)

@Serializable
internal data class AccountDto(
    val id: Int? = null,
    val name: String? = null,
    val username: String? = null,
    @SerialName("iso_639_1") val iso6391: String? = null,
    @SerialName("iso_3166_1") val iso31661: String? = null,
    @SerialName("include_adult") val includeAdult: Boolean? = null,
    val avatar: AvatarDto? = null,
)

@Serializable
internal data class AvatarDto(
    val gravatar: GravatarDto? = null,
    val tmdb: TmdbAvatarDto? = null,
)

@Serializable
internal data class GravatarDto(val hash: String? = null)

@Serializable
internal data class TmdbAvatarDto(@SerialName("avatar_path") val avatarPath: String? = null)

@Serializable
internal data class TrendingPageDto(val results: List<PosterDto> = emptyList())

@Serializable
internal data class PosterDto(@SerialName("poster_path") val posterPath: String? = null)

@Serializable
internal data class IpLocationDto(
    val success: Boolean = false,
    @SerialName("country_code") val countryCode: String? = null,
)

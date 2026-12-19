package com.webianks.filmy.core.data.dtos

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VideosDto(
    @SerialName("results") val results: List<VideoDto> = emptyList(),
)

@Serializable
data class VideoDto(
    @SerialName("id") val id: String? = null,
    @SerialName("key") val key: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("site") val site: String? = null,
    @SerialName("size") val size: Int? = null,
    @SerialName("type") val type: String? = null,
)

@Serializable
data class TrailersDto(
    @SerialName("quicktime") val quicktime: List<String> = emptyList(),
    @SerialName("youtube") val youtube: List<YoutubeTrailerDto> = emptyList(),
)

@Serializable
data class YoutubeTrailerDto(
    @SerialName("name") val name: String? = null,
    @SerialName("size") val size: String? = null,
    /** The YouTube video id. */
    @SerialName("source") val source: String? = null,
    @SerialName("type") val type: String? = null,
)

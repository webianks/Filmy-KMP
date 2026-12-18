package com.webianks.filmy.core.data.mappers

import com.webianks.filmy.core.data.dtos.TrailersDto
import com.webianks.filmy.core.data.dtos.VideoDto
import com.webianks.filmy.core.data.dtos.VideosDto
import com.webianks.filmy.core.data.dtos.YoutubeTrailerDto
import com.webianks.filmy.core.model.Video

fun VideosDto.toModels(): List<Video> = results.mapNotNull { it.toModel() }

/** Null without a key or a site: there is nothing to play. */
fun VideoDto.toModel(): Video? = Video(
    key = key?.takeIf { it.isNotBlank() } ?: return null,
    name = name.orEmpty(),
    site = site?.takeIf { it.isNotBlank() } ?: return null,
    type = type,
)

/** The older shape lists only YouTube videos, so every one of them gets that site. */
fun TrailersDto.toModels(): List<Video> = youtube.mapNotNull { it.toModel() }

fun YoutubeTrailerDto.toModel(): Video? = Video(
    key = source?.takeIf { it.isNotBlank() } ?: return null,
    name = name.orEmpty(),
    site = Video.SITE_YOUTUBE,
    type = type,
)

package com.webianks.filmy.core.data.mappers

import com.webianks.filmy.core.data.dtos.TrailersDto
import com.webianks.filmy.core.data.dtos.VideosDto
import com.webianks.filmy.core.model.Video
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class VideoMappersTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun mapsVideosAndDropsOnesWithoutKeyOrSite() {
        val videos = json.decodeFromString<VideosDto>(
            """
            {"results": [
              {"key": "BdJKm16Co6M", "name": "Official Trailer", "site": "YouTube", "size": 1080, "type": "Trailer"},
              {"name": "No key", "site": "YouTube", "type": "Clip"},
              {"key": "abc", "name": "No site", "type": "Clip"}
            ]}
            """,
        ).toModels()

        assertEquals(listOf(Video("BdJKm16Co6M", "Official Trailer", Video.SITE_YOUTUBE, "Trailer")), videos)
    }

    @Test
    fun oldTrailersAreYoutubeVideos() {
        val videos = json.decodeFromString<TrailersDto>(
            """{"quicktime": [], "youtube": [{"name": "Teaser", "size": "HD", "source": "xyz", "type": "Teaser"}]}""",
        ).toModels()

        assertEquals(listOf(Video("xyz", "Teaser", Video.SITE_YOUTUBE, "Teaser")), videos)
    }
}

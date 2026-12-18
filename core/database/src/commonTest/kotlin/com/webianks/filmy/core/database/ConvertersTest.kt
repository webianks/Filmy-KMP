package com.webianks.filmy.core.database

import com.webianks.filmy.core.database.entity.StoredAvatar
import com.webianks.filmy.core.database.entity.StoredCollection
import com.webianks.filmy.core.database.entity.StoredGenre
import com.webianks.filmy.core.database.entity.StoredGravatar
import com.webianks.filmy.core.database.entity.StoredTmdbAvatar
import com.webianks.filmy.core.database.entity.StoredVideo
import com.webianks.filmy.core.database.entity.StoredVideos
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ConvertersTest {

    private val converters = Converters()

    @Test
    fun valuesRoundTrip() {
        val genres = listOf(StoredGenre(18, "Drama"), StoredGenre(53, "Thriller"))
        assertEquals(genres, converters.toGenres(converters.fromGenres(genres)))

        val ids = listOf(1, 2, 3)
        assertEquals(ids, converters.toIntList(converters.fromIntList(ids)))

        val videos = StoredVideos(listOf(StoredVideo(id = "a", key = "k", site = "YouTube", size = 1080)))
        assertEquals(videos, converters.toVideos(converters.fromVideos(videos)))

        val avatar = StoredAvatar(StoredGravatar("h"), StoredTmdbAvatar("/a.jpg"))
        assertEquals(avatar, converters.toAvatar(converters.fromAvatar(avatar)))
    }

    @Test
    fun readsJsonInTheShapeAndroidAppWrote() {
        assertEquals(
            StoredCollection(id = 10, name = "Saga", posterPath = "/p.jpg", backdropPath = null),
            converters.toCollection("""{"id":10,"name":"Saga","poster_path":"/p.jpg","extra":1}"""),
        )
        assertEquals(
            StoredAvatar(tmdb = StoredTmdbAvatar("/t.jpg")),
            converters.toAvatar("""{"gravatar":null,"tmdb":{"avatar_path":"/t.jpg"}}"""),
        )
    }

    @Test
    fun unreadableValuesReadAsNullOrEmpty() {
        assertNull(converters.toCollection("not json"))
        assertNull(converters.toTrailers(""))
        assertNull(converters.toVideos(null))
        assertTrue(converters.toGenres("{oops").isEmpty())
        assertTrue(converters.toIntList(null).isEmpty())
    }

    @Test
    fun nullValuesStayNull() {
        assertNull(converters.fromCollection(null))
        assertNull(converters.fromAvatar(null))
    }
}

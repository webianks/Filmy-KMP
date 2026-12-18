package com.webianks.filmy.core.data.mappers

import com.webianks.filmy.core.data.dtos.CreditsDto
import com.webianks.filmy.core.data.dtos.ExternalIdsDto
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CreditsMappersTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun decodesAndMapsCredits() {
        val dto = json.decodeFromString<CreditsDto>(
            """
            {
              "id": 550,
              "cast": [
                {"adult": false, "gender": 2, "id": 819, "known_for_department": "Acting",
                 "name": "Edward Norton", "original_name": "Edward Norton", "popularity": 7.8,
                 "profile_path": "/8nytsqL59SFJTVYVrN72k6qkGgJ.jpg", "cast_id": 4,
                 "character": "Narrator", "credit_id": "52fe4250c3a36847f80149f3", "order": 0},
                {"name": "No id, so dropped", "character": "Extra"}
              ],
              "crew": [
                {"id": 7467, "name": "David Fincher", "department": "Directing", "job": "Director",
                 "credit_id": "631f0289568463007bbe28a9", "some_new_field": true}
              ]
            }
            """,
        )

        val credits = dto.toModel()

        assertEquals(1, credits.cast.size)
        val narrator = credits.cast.single()
        assertEquals(819, narrator.id)
        assertEquals("Edward Norton", narrator.name)
        assertEquals("Narrator", narrator.character)
        assertEquals(0, narrator.order)
        assertEquals(false, narrator.adult)

        val director = credits.crew.single()
        assertEquals(7467, director.id)
        assertEquals("Director", director.job)
        assertEquals("Directing", director.department)
    }

    @Test
    fun blankCharacterAndJobBecomeNull() {
        val dto = json.decodeFromString<CreditsDto>(
            """{"cast": [{"id": 1, "character": " "}], "crew": [{"id": 2, "job": ""}]}""",
        )

        val credits = dto.toModel()

        assertNull(credits.cast.single().character)
        assertNull(credits.crew.single().job)
    }

    @Test
    fun blankExternalIdsBecomeNull() {
        val ids = json.decodeFromString<ExternalIdsDto>(
            """{"imdb_id": "tt0137523", "facebook_id": "", "instagram_id": null}""",
        ).toModel()

        assertEquals("tt0137523", ids.imdbId)
        assertNull(ids.facebookId)
        assertNull(ids.instagramId)
        assertNull(ids.twitterId)
    }
}

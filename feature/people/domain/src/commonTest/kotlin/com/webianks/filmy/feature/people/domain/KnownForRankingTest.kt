package com.webianks.filmy.feature.people.domain

import com.webianks.filmy.core.model.MediaType
import kotlin.test.Test
import kotlin.test.assertEquals

class KnownForRankingTest {

    private val talkShowGuestSpot = PersonCredit(
        id = 1, type = MediaType.TV, title = "The Tonight Show", character = "Self - Guest",
        popularity = 900.0, voteCount = 300, episodeCount = 4, genreIds = listOf(10767),
    )

    @Test
    fun `a film role outranks a trending talk show guest spot`() {
        val film = PersonCredit(
            id = 2, type = MediaType.MOVIE, title = "Inception", character = "Dom Cobb",
            popularity = 30.0, voteCount = 35000, order = 0,
        )

        val ranked = rankKnownFor(PersonCredits(cast = listOf(talkShowGuestSpot, film)), "Leonardo DiCaprio", "Acting")

        assertEquals(listOf("Inception", "The Tonight Show"), ranked.map { it.title })
    }

    @Test
    fun `a talk show the person hosts is not treated as a guest spot`() {
        val hosted = talkShowGuestSpot.copy(character = "Self - Host", episodeCount = 2000)
        val cameo = PersonCredit(
            id = 3, type = MediaType.MOVIE, title = "Jurassic World", character = "Jimmy Fallon",
            voteCount = 20000, order = 30,
        )

        val ranked = rankKnownFor(PersonCredits(cast = listOf(cameo, hosted)), "Jimmy Fallon", "Acting")

        assertEquals(listOf("The Tonight Show", "Jurassic World"), ranked.map { it.title })
    }

    @Test
    fun `crew work in the known-for department leads and wins the de-dupe for the same title`() {
        val cameoInOwnFilm = PersonCredit(
            id = 4, type = MediaType.MOVIE, title = "Following", character = "Man in crowd", voteCount = 1500, order = 12,
        )
        val directed = PersonCredit(
            id = 4, type = MediaType.MOVIE, title = "Following", job = "Director", department = "Directing", voteCount = 1500,
        )
        val produced = PersonCredit(
            id = 5, type = MediaType.MOVIE, title = "Man of Steel", job = "Producer", department = "Production", voteCount = 15000,
        )

        val ranked = rankKnownFor(
            PersonCredits(cast = listOf(cameoInOwnFilm), crew = listOf(produced, directed)),
            "Christopher Nolan",
            "Directing",
        )

        assertEquals(listOf("Following" to "Director", "Man of Steel" to "Producer"), ranked.map { it.title to it.role })
    }

    @Test
    fun `a one-episode guest role ranks below a series regular role`() {
        val guest = PersonCredit(
            id = 6, type = MediaType.TV, title = "The Simpsons", character = "Stradivarius Cain (voice)",
            voteCount = 10000, episodeCount = 1,
        )
        val lead = PersonCredit(
            id = 7, type = MediaType.TV, title = "Malcolm in the Middle", character = "Hal",
            voteCount = 4000, episodeCount = 151,
        )

        val ranked = rankKnownFor(PersonCredits(cast = listOf(guest, lead)), "Bryan Cranston", "Acting")

        assertEquals(listOf("Malcolm in the Middle", "The Simpsons"), ranked.map { it.title })
    }

    @Test
    fun `the same title as a movie and a show is kept twice`() {
        val movie = PersonCredit(id = 8, type = MediaType.MOVIE, title = "Fargo", character = "A", voteCount = 100)
        val show = PersonCredit(id = 8, type = MediaType.TV, title = "Fargo", character = "B", voteCount = 100, episodeCount = 10)

        assertEquals(2, rankKnownFor(PersonCredits(cast = listOf(movie, show)), "X", "Acting").size)
    }
}

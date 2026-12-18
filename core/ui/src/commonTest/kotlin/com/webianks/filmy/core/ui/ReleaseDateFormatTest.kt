package com.webianks.filmy.core.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * How the app uses [formatReleaseDate]: the movie, TV show and search preview mappers pass it
 * TMDB's `release_date` (or `first_air_date` for shows) and show the result under the poster.
 *
 * These hold in any locale, so they run on the JVM and the iOS simulator whatever language the
 * machine uses. The exact text per language is pinned in androidHostTest.
 *
 * Test names avoid commas: Kotlin/Native rejects them in backticked names, the JVM does not.
 */
class ReleaseDateFormatTest {

    @Test
    fun `a release date shows the day then the month name then the year`() {
        val text = formatReleaseDate("2010-07-16")
        val month = text.removePrefix("16 ").removeSuffix(" 2010")

        assertTrue(text.startsWith("16 ") && text.endsWith(" 2010"), text)
        assertTrue(month.isNotBlank() && month.none { it.isDigit() }, "month should be a name: $text")
    }

    @Test
    fun `single digit days keep a leading zero`() {
        assertTrue(formatReleaseDate("2026-01-05").startsWith("05 "))
    }

    @Test
    fun `an unreleased title has no date to show`() {
        // TMDB sends "" for titles without a release date yet.
        assertEquals("", formatReleaseDate(""))
    }

    @Test
    fun `text that is not a date shows nothing`() {
        assertEquals("", formatReleaseDate("not a date"))
        assertEquals("", formatReleaseDate("1999"))
    }

    @Test
    fun `dates that do not exist show nothing`() {
        assertEquals("", formatReleaseDate("1999-13-40"))
        assertEquals("", formatReleaseDate("2023-02-29"))
    }
}

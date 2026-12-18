package com.webianks.filmy.core.ui

import java.util.Locale
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The exact text in each language Filmy ships (values, -de, -es-rES, -hi-rIN, -nl-rNL).
 *
 * On Android the app's language is the default Locale (the per-app language picker sets it),
 * so these tests set it the same way. The expected strings are what the JVM's CLDR data gives
 * for "dd MMM yyyy". A device uses ICU instead and can differ slightly (a dot, a shorter
 * month), so treat these as the reference for host tests, not a promise about every phone.
 *
 * iOS has no equivalent here: NSLocale.currentLocale can't be changed from a test. If you want
 * per-language tests on iOS too, give the iOS actual a way to take the locale (for example an
 * internal function with a locale identifier) and test that from iosTest.
 */
class ReleaseDateFormatAndroidTest {

    private val originalLocale = Locale.getDefault()

    @AfterTest
    fun restoreLocale() {
        Locale.setDefault(originalLocale)
    }

    private fun formatIn(languageTag: String, raw: String): String {
        Locale.setDefault(Locale.forLanguageTag(languageTag))
        return formatReleaseDate(raw)
    }

    @Test
    fun `english shows short english month names`() {
        assertEquals("15 Oct 1999", formatIn("en-US", "1999-10-15"))
        assertEquals("05 Jan 2026", formatIn("en-US", "2026-01-05"))
        assertEquals("09 Mar 2024", formatIn("en-US", "2024-03-09"))
    }

    @Test
    fun `german shows german month names`() {
        assertEquals("15 Okt. 1999", formatIn("de-DE", "1999-10-15"))
        assertEquals("16 Juli 2010", formatIn("de-DE", "2010-07-16"))
        assertEquals("09 März 2024", formatIn("de-DE", "2024-03-09"))
    }

    @Test
    fun `spanish shows spanish month names`() {
        assertEquals("15 oct 1999", formatIn("es-ES", "1999-10-15"))
        assertEquals("05 ene 2026", formatIn("es-ES", "2026-01-05"))
        assertEquals("03 may 2024", formatIn("es-ES", "2024-05-03"))
    }

    @Test
    fun `hindi shows hindi month names with western digits`() {
        assertEquals("15 अक्तू॰ 1999", formatIn("hi-IN", "1999-10-15"))
        assertEquals("05 जन॰ 2026", formatIn("hi-IN", "2026-01-05"))
        assertEquals("09 मार्च 2024", formatIn("hi-IN", "2024-03-09"))
    }

    @Test
    fun `dutch shows dutch month names`() {
        assertEquals("15 okt 1999", formatIn("nl-NL", "1999-10-15"))
        assertEquals("03 mei 2024", formatIn("nl-NL", "2024-05-03"))
        assertEquals("09 mrt 2024", formatIn("nl-NL", "2024-03-09"))
    }
}

package com.webianks.filmy.feature.people.presentation.person

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PersonTitleCardTest {

    @Test
    fun aBrightPortraitStillGivesADarkCardWithLightBilling() {
        val colors = titleCardColors(background = Color(0xFFFFE28A), accent = Color(0xFFF2B8A0))

        assertTrue(colors.background.luminance() <= 0.08f)
        assertTrue(colors.accent.luminance() >= 0.45f)
        assertTrue(colors.text.luminance() > colors.accent.luminance())
    }

    @Test
    fun aDarkPortraitKeepsItsHueForTheBackdropAndLiftsTheAccent() {
        val colors = titleCardColors(background = Color(0xFF1B2A41), accent = Color(0xFF3A1F1F))

        assertTrue(colors.background.luminance() <= 0.08f)
        assertTrue(colors.accent.luminance() >= 0.45f)
    }

    @Test
    fun ageCountsWholeYearsUpToToday() {
        assertEquals(62, ageInYears("1963-12-18", null, today = LocalDate(2026, 10, 1)))
    }

    @Test
    fun ageTurnsOverOnTheBirthdayItself() {
        assertEquals(62, ageInYears("1963-12-18", null, today = LocalDate(2026, 12, 17)))
        assertEquals(63, ageInYears("1963-12-18", null, today = LocalDate(2026, 12, 18)))
    }

    @Test
    fun ageStopsAtTheDayOfDeath() {
        assertEquals(28, ageInYears("1979-04-04", "2008-01-22", today = LocalDate(2026, 10, 1)))
    }

    @Test
    fun ageIsNullWithoutAUsableBirthday() {
        val today = LocalDate(2026, 10, 1)
        assertNull(ageInYears(null, null, today))
        assertNull(ageInYears("1963", null, today))
    }
}

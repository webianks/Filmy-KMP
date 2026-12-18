package com.webianks.filmy.core.designsystem

import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.unit.dp
import com.webianks.filmy.core.designsystem.icon.Add
import com.webianks.filmy.core.designsystem.icon.AddCircleOutline
import com.webianks.filmy.core.designsystem.icon.ArrowBack
import com.webianks.filmy.core.designsystem.icon.Check
import com.webianks.filmy.core.designsystem.icon.CheckCircle
import com.webianks.filmy.core.designsystem.icon.Close
import com.webianks.filmy.core.designsystem.icon.DropdownMenu
import com.webianks.filmy.core.designsystem.icon.FilmyIcons
import com.webianks.filmy.core.designsystem.icon.History
import com.webianks.filmy.core.designsystem.icon.KeyboardArrowDown
import com.webianks.filmy.core.designsystem.icon.KeyboardArrowRight
import com.webianks.filmy.core.designsystem.icon.OpenInNew
import com.webianks.filmy.core.designsystem.icon.Person
import com.webianks.filmy.core.designsystem.icon.PhotoLibrary
import com.webianks.filmy.core.designsystem.icon.PrivacyTip
import com.webianks.filmy.core.designsystem.icon.Public
import com.webianks.filmy.core.designsystem.icon.Star
import com.webianks.filmy.core.designsystem.icon.StarBorder
import com.webianks.filmy.core.designsystem.icon.Tune
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FilmyIconsTest {

    private val icons = with(FilmyIcons) {
        listOf(
            Add, AddCircleOutline, ArrowBack, Check, CheckCircle, Close, DropdownMenu, History,
            KeyboardArrowDown, KeyboardArrowRight, OpenInNew, Person, PhotoLibrary, PrivacyTip,
            Public, Star, StarBorder, Tune,
        )
    }

    @Test
    fun everyIconIs24dpWithAPath() {
        icons.forEach { icon ->
            assertEquals(24.dp, icon.defaultWidth, icon.name)
            assertEquals(24f, icon.viewportWidth, icon.name)
            val path = icon.root.first() as VectorPath
            assertTrue(path.pathData.isNotEmpty(), icon.name)
        }
    }

    @Test
    fun onlyOpenInNewMirrorsForRightToLeft() {
        assertEquals(listOf("OpenInNew"), icons.filter { it.autoMirror }.map { it.name })
    }
}

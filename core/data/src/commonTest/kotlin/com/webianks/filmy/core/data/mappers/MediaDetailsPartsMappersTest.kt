package com.webianks.filmy.core.data.mappers

import com.webianks.filmy.core.data.dtos.CollectionDto
import com.webianks.filmy.core.data.dtos.GenreDto
import com.webianks.filmy.core.data.dtos.ProductionCountryDto
import com.webianks.filmy.core.data.dtos.SpokenLanguageDto
import com.webianks.filmy.core.data.dtos.TmdbListDto
import com.webianks.filmy.core.model.Genre
import com.webianks.filmy.core.model.ProductionCountry
import com.webianks.filmy.core.model.SpokenLanguage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MediaDetailsPartsMappersTest {

    @Test
    fun itemsWithoutTheirIdentifierAreDropped() {
        assertNull(GenreDto(id = null, name = "Drama").toModel())
        assertNull(CollectionDto(id = null, name = "Fight Club Collection").toModel())
        assertNull(ProductionCountryDto(iso31661 = "", name = "Nowhere").toModel())
        assertNull(SpokenLanguageDto(iso6391 = null, name = "English").toModel())
        assertNull(TmdbListDto(id = null, name = "Watch later").toModel())
    }

    @Test
    fun mapsWhatIsThere() {
        assertEquals(Genre(18, "Drama"), GenreDto(18, "Drama").toModel())
        assertEquals(ProductionCountry("US", "United States of America"), ProductionCountryDto("US", "United States of America").toModel())
        assertEquals(SpokenLanguage("en", "English", null), SpokenLanguageDto(englishName = "", iso6391 = "en", name = "English").toModel())
        assertEquals(0, TmdbListDto(id = 1, name = "Watch later", itemCount = null).toModel()?.itemCount)
    }
}

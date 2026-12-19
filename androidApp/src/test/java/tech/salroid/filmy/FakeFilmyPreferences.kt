package tech.salroid.filmy

import com.webianks.filmy.core.datastore.FilmyPreferences
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.Runs
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow

// FilmyPreferences' own behaviour is tested in core:datastore; this only feeds values in.
fun fakeFilmyPreferences(
    region: MutableStateFlow<String> = MutableStateFlow("US"),
    recentSearches: MutableStateFlow<List<String>> = MutableStateFlow(emptyList()),
): FilmyPreferences = mockk {
    every { this@mockk.region } returns region
    every { this@mockk.recentSearches } returns recentSearches
    coEvery { addRecentSearch(any()) } answers {
        val query = firstArg<String>().trim()
        if (query.isNotEmpty()) recentSearches.value = listOf(query) + recentSearches.value.filterNot { it.equals(query, ignoreCase = true) }
    }
    coEvery { removeRecentSearch(any()) } answers {
        recentSearches.value = recentSearches.value.filterNot { it.equals(firstArg<String>(), ignoreCase = true) }
    }
    coEvery { clearRecentSearches() } answers { recentSearches.value = emptyList() }
    coEvery { setRegion(any()) } answers { region.value = firstArg() }
    coEvery { setColdStartDone() } just Runs
}

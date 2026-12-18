package com.webianks.filmy.core.data

import com.webianks.filmy.core.datastore.FilmyPreferences
import com.webianks.filmy.core.datastore.currentLanguageTag
import com.webianks.filmy.core.network.RequestLocale
import kotlinx.coroutines.flow.first

/**
 * Joins core:network to core:datastore, which don't know each other: every TMDB request asks
 * for the user's region and the language the app is running in.
 */
internal class DataStoreRequestLocale(private val preferences: FilmyPreferences) : RequestLocale {
    override suspend fun region(): String = preferences.region.first()
    override suspend fun language(): String = currentLanguageTag()
}

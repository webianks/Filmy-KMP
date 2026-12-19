package com.webianks.filmy.feature.account.data

import com.webianks.filmy.core.datastore.FilmyPreferences
import com.webianks.filmy.core.model.ThemeMode
import com.webianks.filmy.feature.account.domain.AccountSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class DataStoreAccountSettingsRepository(
    private val preferences: FilmyPreferences,
) : AccountSettingsRepository {

    override val themeMode: Flow<ThemeMode> = preferences.themeMode

    override suspend fun setThemeMode(mode: ThemeMode) = preferences.setThemeMode(mode)

    override val region: Flow<String> = preferences.region

    override suspend fun setRegion(countryCode: String) = preferences.setRegion(countryCode)

    override val isOnboarded: Flow<Boolean> = preferences.isColdStart.map { !it }

    override suspend fun completeOnboarding(countryCode: String) {
        preferences.setRegion(countryCode)
        preferences.setColdStartDone()
    }
}

package com.webianks.filmy.feature.account.domain

import com.webianks.filmy.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface AccountSettingsRepository {
    val themeMode: Flow<ThemeMode>
    suspend fun setThemeMode(mode: ThemeMode)

    val region: Flow<String>
    suspend fun setRegion(countryCode: String)

    // False until onboarding is finished once.
    val isOnboarded: Flow<Boolean>
    suspend fun completeOnboarding(countryCode: String)
}

package com.webianks.filmy.feature.account.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.webianks.filmy.core.model.ThemeMode
import com.webianks.filmy.feature.account.domain.AccountSettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// The theme and region pickers on the account screen. The language picker stays platform code.
class SettingsViewModel(private val settings: AccountSettingsRepository) : ViewModel() {

    val themeMode: StateFlow<ThemeMode> = settings.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ThemeMode.FollowSystem)

    val region: StateFlow<String?> = settings.region
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settings.setThemeMode(mode) }
    }

    fun setRegion(countryCode: String) {
        viewModelScope.launch { settings.setRegion(countryCode) }
    }
}

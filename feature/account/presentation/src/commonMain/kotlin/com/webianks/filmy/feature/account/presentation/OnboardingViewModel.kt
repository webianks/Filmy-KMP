package com.webianks.filmy.feature.account.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.webianks.filmy.core.ui.ImageConfig
import com.webianks.filmy.feature.account.domain.AccountSettingsRepository
import com.webianks.filmy.feature.account.domain.OnboardingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class OnboardingViewModel(
    private val onboarding: OnboardingRepository,
    private val settings: AccountSettingsRepository,
) : ViewModel() {

    private val _posterUrls = MutableStateFlow<List<String>>(emptyList())
    val posterUrls: StateFlow<List<String>> = _posterUrls.asStateFlow()

    // The country to suggest, when the IP lookup could tell.
    private val _detectedCountry = MutableStateFlow<String?>(null)
    val detectedCountry: StateFlow<String?> = _detectedCountry.asStateFlow()

    // The saved region, else the device's: what the picker starts on.
    val storedRegion: StateFlow<String?> = settings.region
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    init {
        viewModelScope.launch {
            attempt {
                _posterUrls.value = onboarding.trendingPosterPaths().map { ImageConfig.BASE_URL + it }.shuffled()
            }
        }
        viewModelScope.launch { _detectedCountry.value = onboarding.detectCountry() }
    }

    // Suspends so the caller leaves the screen only once it's saved; leaving clears this ViewModel.
    suspend fun complete(countryCode: String) {
        settings.completeOnboarding(countryCode)
    }
}

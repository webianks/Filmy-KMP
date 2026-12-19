package com.webianks.filmy.feature.account.domain

interface OnboardingRepository {
    // Today's trending movie posters, for the welcome screen's backdrop. Throws DataException.
    suspend fun trendingPosterPaths(): List<String>

    // A best guess at the user's country from their IP address, null when it can't tell.
    suspend fun detectCountry(): String?
}

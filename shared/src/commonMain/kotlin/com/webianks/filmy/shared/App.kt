package com.webianks.filmy.shared

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.webianks.filmy.core.datastore.FilmyPreferences
import com.webianks.filmy.core.designsystem.theme.FilmyTheme
import com.webianks.filmy.core.model.ThemeMode
import org.koin.compose.koinInject

@Composable
fun App(
    showOnboarding: Boolean,
    darkTheme: Boolean,
    startOnCollection: Boolean = false,
) {
    FilmyTheme(darkTheme = darkTheme) {
        FilmyApp(showOnboarding = showOnboarding, startOnCollection = startOnCollection)
    }
}

@Composable
fun rememberDarkTheme(initial: ThemeMode): Boolean {
    val preferences = koinInject<FilmyPreferences>()
    val themeMode by preferences.themeMode.collectAsStateWithLifecycle(initial)
    return when (themeMode) {
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
        ThemeMode.FollowSystem -> isSystemInDarkTheme()
    }
}

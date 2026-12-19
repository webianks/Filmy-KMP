package com.webianks.filmy.shared

import androidx.compose.ui.window.ComposeUIViewController
import com.webianks.filmy.core.datastore.FilmyPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.koin.mp.KoinPlatform
import platform.UIKit.UIViewController

/**
 * iOS entry point into the shared Compose UI. Swift sees this top-level function as
 * `MainViewControllerKt.MainViewController()` (file name + "Kt"), and iosApp's
 * ContentView.swift wraps the returned UIViewController for SwiftUI.
 */
fun MainViewController(): UIViewController {
    val preferences = KoinPlatform.getKoin().get<FilmyPreferences>()
    val (startThemeMode, showOnboarding) = runBlocking {
        preferences.themeMode.first() to preferences.isColdStart.first()
    }
    return ComposeUIViewController {
        App(
            showOnboarding = showOnboarding,
            darkTheme = rememberDarkTheme(startThemeMode)
        )
    }
}

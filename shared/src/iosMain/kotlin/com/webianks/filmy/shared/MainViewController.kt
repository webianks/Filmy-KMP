package com.webianks.filmy.shared

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.window.ComposeUIViewController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.webianks.filmy.core.datastore.FilmyPreferences
import com.webianks.filmy.core.designsystem.theme.FilmyTheme
import com.webianks.filmy.core.model.ThemeMode
import com.webianks.filmy.feature.account.presentation.onboarding.OnboardingScreen
import com.webianks.filmy.shared.navigation.TopLevelDestinations
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.koin.compose.koinInject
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

// The rest serve iOS 26, where a native tab bar with Liquid Glass hosts one Compose view per tab.

fun shouldShowOnboarding(): Boolean = runBlocking { preferences().isColdStart.first() }

// In TopLevelDestinations order, which is the order of the tabs Swift builds.
fun tabTitles(): List<String> = runBlocking { TopLevelDestinations.map { getString(it.label) } }

fun OnboardingViewController(onDone: () -> Unit): UIViewController {
    val startThemeMode = runBlocking { preferences().themeMode.first() }
    return ComposeUIViewController {
        FilmyTheme(darkTheme = rememberDarkTheme(startThemeMode)) {
            OnboardingScreen(onDone = onDone)
        }
    }
}

/**
 * One tab, at [tabIndex] in TopLevelDestinations. [onTabBarVisibleChange] says whether its
 * current screen shows the tab bar; [onColorSchemeChange] gives the app's theme as dark (true),
 * light (false) or the system's (null), for the native bar to match.
 */
fun TabViewController(
    tabIndex: Int,
    onTabBarVisibleChange: (Boolean) -> Unit,
    onColorSchemeChange: (Boolean?) -> Unit,
): UIViewController {
    val startThemeMode = runBlocking { preferences().themeMode.first() }
    val nativeTab = NativeTab(TopLevelDestinations[tabIndex].graphRoute, onTabBarVisibleChange)
    return ComposeUIViewController {
        val themeMode by koinInject<FilmyPreferences>().themeMode.collectAsStateWithLifecycle(startThemeMode)
        LaunchedEffect(themeMode) {
            onColorSchemeChange(
                when (themeMode) {
                    ThemeMode.Light -> false
                    ThemeMode.Dark -> true
                    ThemeMode.FollowSystem -> null
                }
            )
        }
        FilmyTheme(darkTheme = rememberDarkTheme(startThemeMode)) {
            FilmyApp(showOnboarding = false, startOnCollection = false, nativeTab = nativeTab)
        }
    }
}

private fun preferences(): FilmyPreferences = KoinPlatform.getKoin().get()

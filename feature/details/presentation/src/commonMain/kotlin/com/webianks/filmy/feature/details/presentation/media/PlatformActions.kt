package com.webianks.filmy.feature.details.presentation.media

import androidx.compose.runtime.Composable

@Composable
internal expect fun rememberTrailerOpener(): (youtubeKey: String) -> Unit

// Ratings sites open inside the app rather than in the browser.
@Composable
internal expect fun rememberInAppBrowser(): (url: String) -> Unit

@Composable
internal expect fun rememberSharer(): (text: String, chooserTitle: String) -> Unit

// Dark status bar icons while the page's own background is behind them, light over the backdrop.
@Composable
internal expect fun StatusBarIconsEffect(darkIcons: Boolean)

// In the user's locale, such as 7,5 in German.
internal expect fun formatOneDecimal(value: Double): String

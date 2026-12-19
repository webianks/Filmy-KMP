package com.webianks.filmy.feature.details.presentation.media

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalUriHandler
import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterDecimalStyle
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication

@Composable
internal actual fun rememberTrailerOpener(): (youtubeKey: String) -> Unit {
    val uriHandler = LocalUriHandler.current
    return remember(uriHandler) { { key -> uriHandler.openUri("https://www.youtube.com/watch?v=$key") } }
}

@Composable
internal actual fun rememberInAppBrowser(): (url: String) -> Unit {
    val uriHandler = LocalUriHandler.current
    return remember(uriHandler) { { url -> uriHandler.openUri(url) } }
}

@Composable
internal actual fun rememberSharer(): (text: String, chooserTitle: String) -> Unit = remember {
    { text, _ ->
        val sheet = UIActivityViewController(activityItems = listOf(text), applicationActivities = null)
        UIApplication.sharedApplication.keyWindow?.rootViewController
            ?.presentViewController(sheet, animated = true, completion = null)
    }
}

@Composable
internal actual fun StatusBarIconsEffect(darkIcons: Boolean) = Unit

internal actual fun formatOneDecimal(value: Double): String {
    val formatter = NSNumberFormatter().apply {
        numberStyle = NSNumberFormatterDecimalStyle
        minimumFractionDigits = 1u
        maximumFractionDigits = 1u
    }
    return formatter.stringFromNumber(NSNumber(value)) ?: value.toString()
}

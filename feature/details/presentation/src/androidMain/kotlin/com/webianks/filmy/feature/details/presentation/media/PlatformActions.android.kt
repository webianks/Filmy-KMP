package com.webianks.filmy.feature.details.presentation.media

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import java.util.Locale

@Composable
internal actual fun rememberTrailerOpener(): (youtubeKey: String) -> Unit {
    val context = LocalContext.current
    return remember(context) {
        { key ->
            val app = Intent(Intent.ACTION_VIEW, "vnd.youtube:$key".toUri())
            if (app.resolveActivity(context.packageManager) != null) {
                context.startActivity(app)
            } else {
                context.startActivity(Intent(Intent.ACTION_VIEW, "https://www.youtube.com/watch?v=$key".toUri()))
            }
        }
    }
}

@Composable
internal actual fun rememberInAppBrowser(): (url: String) -> Unit {
    val context = LocalContext.current
    return remember(context) {
        { url -> CustomTabsIntent.Builder().build().launchUrl(context, url.toUri()) }
    }
}

@Composable
internal actual fun rememberSharer(): (text: String, chooserTitle: String) -> Unit {
    val context = LocalContext.current
    return remember(context) {
        { text, chooserTitle ->
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(send, chooserTitle))
        }
    }
}

@Composable
internal actual fun StatusBarIconsEffect(darkIcons: Boolean) {
    val view = LocalView.current
    val window = view.context.findActivity()?.window ?: return
    val themeDarkIcons = !isDarkTheme()
    val controller = remember(window, view) { WindowCompat.getInsetsController(window, view) }
    LifecycleResumeEffect(controller, darkIcons, themeDarkIcons) {
        controller.isAppearanceLightStatusBars = darkIcons
        onPauseOrDispose { controller.isAppearanceLightStatusBars = themeDarkIcons }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

internal actual fun formatOneDecimal(value: Double): String = String.format(Locale.getDefault(), "%.1f", value)

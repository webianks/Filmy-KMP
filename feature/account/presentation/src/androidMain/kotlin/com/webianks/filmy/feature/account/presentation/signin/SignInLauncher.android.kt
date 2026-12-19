package com.webianks.filmy.feature.account.presentation.signin

import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri

@Composable
internal actual fun rememberApprovalPageOpener(): (url: String) -> Unit {
    val context = LocalContext.current
    return remember(context) {
        { url -> CustomTabsIntent.Builder().build().launchUrl(context, url.toUri()) }
    }
}

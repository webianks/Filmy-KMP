package com.webianks.filmy.feature.account.presentation.signin

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler

// Phase 3 replaces this with ASWebAuthenticationSession.
@Composable
internal actual fun rememberApprovalPageOpener(): (url: String) -> Unit {
    val uriHandler = LocalUriHandler.current
    return uriHandler::openUri
}

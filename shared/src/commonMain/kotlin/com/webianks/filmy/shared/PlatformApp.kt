package com.webianks.filmy.shared

import androidx.compose.runtime.Composable

// openSettings is set where the system owns the app's language (iOS): the row opens it instead of the picker.
internal class AppLanguage(
    val tag: String?,
    val set: (tag: String?) -> Unit,
    val openSettings: (() -> Unit)? = null,
)

@Composable
internal expect fun rememberAppLanguage(): AppLanguage

@Composable
internal expect fun rememberAppVersionName(): String

@Composable
internal expect fun rememberAppSharer(): (text: String, chooserTitle: String) -> Unit

internal expect val appShareLink: String?

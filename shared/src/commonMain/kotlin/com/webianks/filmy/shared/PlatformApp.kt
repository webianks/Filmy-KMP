package com.webianks.filmy.shared

import androidx.compose.runtime.Composable

internal class AppLanguage(val tag: String?, val set: (tag: String?) -> Unit)

@Composable
internal expect fun rememberAppLanguage(): AppLanguage

@Composable
internal expect fun rememberAppVersionName(): String

@Composable
internal expect fun rememberAppSharer(): (text: String, chooserTitle: String) -> Unit

internal expect val appShareLink: String?

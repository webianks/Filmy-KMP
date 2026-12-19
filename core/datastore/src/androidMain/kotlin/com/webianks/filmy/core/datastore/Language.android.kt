package com.webianks.filmy.core.datastore

import androidx.appcompat.app.AppCompatDelegate
import java.util.Locale

actual fun currentLanguageTag(): String {
    val appLocales = AppCompatDelegate.getApplicationLocales()
    val device = Locale.getDefault()
    return resolveApiLanguageTag(
        appLanguageTag = if (appLocales.isEmpty) null else appLocales.toLanguageTags(),
        deviceLanguage = device.language,
        deviceCountry = device.country,
    )
}

internal actual fun deviceCountryCode(): String? = Locale.getDefault().country

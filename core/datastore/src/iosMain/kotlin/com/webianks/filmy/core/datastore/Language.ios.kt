package com.webianks.filmy.core.datastore

import platform.Foundation.NSLocale
import platform.Foundation.countryCode
import platform.Foundation.currentLocale
import platform.Foundation.languageCode
import platform.Foundation.preferredLanguages

// iOS sets an app's own language in Settings, which puts it first in preferredLanguages, so
// there is no in-app override to map.
actual fun currentLanguageTag(): String {
    val preferred =
        NSLocale.preferredLanguages.firstOrNull() as? String // "de-DE", "en", "zh-Hans-CN"
    return resolveApiLanguageTag(
        appLanguageTag = null,
        deviceLanguage = preferred?.substringBefore('-') ?: NSLocale.currentLocale.languageCode,
        deviceCountry = deviceCountryCode().orEmpty(),
    )
}

internal actual fun deviceCountryCode(): String? = NSLocale.currentLocale.countryCode

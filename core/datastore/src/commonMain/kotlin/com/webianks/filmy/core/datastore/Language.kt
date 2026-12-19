package com.webianks.filmy.core.datastore

import com.webianks.filmy.core.model.SupportedLanguages

/**
 * The TMDB `language` tag for the language the app runs in right now: the app's own
 * language if the user picked one, otherwise the device's.
 */
expect fun currentLanguageTag(): String

/** The device's ISO 3166-1 country code, or null or blank when it has none. */
internal expect fun deviceCountryCode(): String?

/**
 * [appLanguageTag] is the app's own language override, null or empty when it follows the
 * device. An override maps to its [SupportedLanguages] apiTag (so "de" asks TMDB for "de-DE"),
 * or is used as it is. Without one, the device language is formatted as "xx-XX", using the
 * language code again when the device has no country.
 */
fun resolveApiLanguageTag(
    appLanguageTag: String?,
    deviceLanguage: String,
    deviceCountry: String
): String {
    if (!appLanguageTag.isNullOrEmpty()) {
        return SupportedLanguages.firstOrNull { it.appTag == appLanguageTag }?.apiTag
            ?: appLanguageTag
    }
    return "$deviceLanguage-${deviceCountry.ifBlank { deviceLanguage.uppercase() }}"
}

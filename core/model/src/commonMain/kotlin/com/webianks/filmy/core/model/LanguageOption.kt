package com.webianks.filmy.core.model

/**
 * A language the app can be switched to.
 *
 * @property appTag the tag the app's locale is set to, matching a resource folder. Null for
 * "System Default", which clears the override.
 * @property apiTag the TMDB-ready tag sent as the `language` query parameter.
 * @property nativeName always in the language's own script, whatever the app's language.
 */
data class LanguageOption(
    val appTag: String?,
    val apiTag: String,
    val nativeName: String,
)

val SupportedLanguages: List<LanguageOption> = listOf(
    LanguageOption(appTag = null, apiTag = "en-US", nativeName = "System Default"),
    LanguageOption(appTag = "en", apiTag = "en-US", nativeName = "English"),
    LanguageOption(appTag = "de", apiTag = "de-DE", nativeName = "Deutsch"),
    LanguageOption(appTag = "es-ES", apiTag = "es-ES", nativeName = "Español"),
    LanguageOption(appTag = "hi-IN", apiTag = "hi-IN", nativeName = "हिन्दी"),
    LanguageOption(appTag = "nl-NL", apiTag = "nl-NL", nativeName = "Nederlands"),
)

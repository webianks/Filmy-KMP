package com.webianks.filmy.core.model

data class SpokenLanguage(
    /** ISO 639-1 language code, such as "en". */
    val languageCode: String,
    /** The language's name in itself, such as "Deutsch". Can be blank. */
    val name: String,
    val englishName: String?,
)

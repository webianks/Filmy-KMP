package com.webianks.filmy.core.ui

import java.util.Locale

actual fun countryName(code: String): String =
    runCatching { Locale.Builder().setRegion(code).build().displayCountry }.getOrDefault(code)

internal actual fun isoCountryCodes(): List<String> = Locale.getISOCountries().toList()

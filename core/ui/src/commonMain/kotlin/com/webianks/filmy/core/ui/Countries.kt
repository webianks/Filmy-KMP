package com.webianks.filmy.core.ui

internal data class CountryOption(val code: String, val name: String)

// The country's name in the language the app runs in.
expect fun countryName(code: String): String

internal expect fun isoCountryCodes(): List<String>

internal fun allCountryOptions(): List<CountryOption> = isoCountryCodes()
    .map { code -> CountryOption(code, countryName(code)) }
    .filter { it.name.isNotBlank() }
    .sortedBy { it.name }

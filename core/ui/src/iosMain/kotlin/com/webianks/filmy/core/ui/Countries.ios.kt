package com.webianks.filmy.core.ui

import platform.Foundation.NSLocale
import platform.Foundation.NSLocaleCountryCode
import platform.Foundation.currentLocale
import platform.Foundation.ISOCountryCodes

actual fun countryName(code: String): String =
    NSLocale.currentLocale.displayNameForKey(NSLocaleCountryCode, code).orEmpty()

internal actual fun isoCountryCodes(): List<String> = NSLocale.ISOCountryCodes.filterIsInstance<String>()

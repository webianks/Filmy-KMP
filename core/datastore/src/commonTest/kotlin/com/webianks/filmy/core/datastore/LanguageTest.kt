package com.webianks.filmy.core.datastore

import kotlin.test.Test
import kotlin.test.assertEquals

/** androidApp's LanguageOptionTest, without LocaleListCompat. */
class LanguageTest {

    @Test
    fun anOverrideMapsToItsSupportedApiTag() {
        assertEquals("de-DE", resolveApiLanguageTag("de", deviceLanguage = "en", deviceCountry = "US"))
    }

    @Test
    fun aRegionQualifiedOverrideIsUsedDirectly() {
        assertEquals("hi-IN", resolveApiLanguageTag("hi-IN", deviceLanguage = "en", deviceCountry = "US"))
    }

    @Test
    fun anUnsupportedOverrideIsUsedAsItIs() {
        assertEquals("fr-FR", resolveApiLanguageTag("fr-FR", deviceLanguage = "en", deviceCountry = "US"))
    }

    @Test
    fun withoutAnOverrideTheDeviceLocaleIsUsed() {
        assertEquals("fr-CA", resolveApiLanguageTag(null, deviceLanguage = "fr", deviceCountry = "CA"))
        assertEquals("fr-CA", resolveApiLanguageTag("", deviceLanguage = "fr", deviceCountry = "CA"))
    }

    @Test
    fun aDeviceWithoutACountryRepeatsTheLanguage() {
        assertEquals("eo-EO", resolveApiLanguageTag(null, deviceLanguage = "eo", deviceCountry = ""))
    }
}

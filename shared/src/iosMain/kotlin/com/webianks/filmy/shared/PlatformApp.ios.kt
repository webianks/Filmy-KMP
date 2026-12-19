package com.webianks.filmy.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSBundle
import platform.Foundation.NSUserDefaults
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication

private const val APP_LANGUAGE_KEY = "filmy.appLanguage"
private const val APPLE_LANGUAGES_KEY = "AppleLanguages"

@Composable
internal actual fun rememberAppLanguage(): AppLanguage {
    val defaults = NSUserDefaults.standardUserDefaults
    return AppLanguage(
        tag = defaults.stringForKey(APP_LANGUAGE_KEY),
        set = { tag ->
            if (tag == null) {
                defaults.removeObjectForKey(APP_LANGUAGE_KEY)
                defaults.removeObjectForKey(APPLE_LANGUAGES_KEY)
            } else {
                defaults.setObject(tag, APP_LANGUAGE_KEY)
                defaults.setObject(listOf(tag), APPLE_LANGUAGES_KEY)
            }
        },
    )
}

@Composable
internal actual fun rememberAppVersionName(): String = remember {
    NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: ""
}

@Composable
internal actual fun rememberAppSharer(): (text: String, chooserTitle: String) -> Unit = remember {
    { text, _ ->
        val sheet = UIActivityViewController(activityItems = listOf(text), applicationActivities = null)
        UIApplication.sharedApplication.keyWindow?.rootViewController
            ?.presentViewController(sheet, animated = true, completion = null)
    }
}

internal actual val appShareLink: String? = null

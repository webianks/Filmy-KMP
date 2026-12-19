package com.webianks.filmy.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.webianks.filmy.core.model.SupportedLanguages
import com.webianks.filmy.core.ui.presentShareSheet
import platform.Foundation.NSBundle
import platform.Foundation.NSURL
import platform.Foundation.NSUserDefaults
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString

// iOS keeps the app's own language in Settings and stores it as AppleLanguages in the app's
// domain; with none there the app follows the system.
@Composable
internal actual fun rememberAppLanguage(): AppLanguage = remember {
    AppLanguage(
        tag = appLanguageTag(),
        set = {},
        openSettings = {
            NSURL.URLWithString(UIApplicationOpenSettingsURLString)?.let {
                UIApplication.sharedApplication.openURL(it, options = emptyMap<Any?, Any>(), completionHandler = null)
            }
        },
    )
}

private fun appLanguageTag(): String? {
    val bundleId = NSBundle.mainBundle.bundleIdentifier ?: return null
    val chosen = NSUserDefaults.standardUserDefaults.persistentDomainForName(bundleId)
        ?.get("AppleLanguages") as? List<*>
    val language = (chosen?.firstOrNull() as? String)?.substringBefore('-') ?: return null
    return SupportedLanguages.firstOrNull { it.appTag?.substringBefore('-') == language }?.appTag
}

@Composable
internal actual fun rememberAppVersionName(): String = remember {
    NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: ""
}

@Composable
internal actual fun rememberAppSharer(): (text: String, chooserTitle: String) -> Unit = remember {
    { text, _ -> presentShareSheet(text) }
}

internal actual val appShareLink: String? = null

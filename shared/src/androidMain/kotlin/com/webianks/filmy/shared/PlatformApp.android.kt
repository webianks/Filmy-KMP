package com.webianks.filmy.shared

import android.content.Intent
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.os.LocaleListCompat

@Composable
internal actual fun rememberAppLanguage(): AppLanguage {
    val locales = AppCompatDelegate.getApplicationLocales()
    return AppLanguage(
        tag = if (locales.isEmpty) null else locales.toLanguageTags(),
        set = { tag ->
            AppCompatDelegate.setApplicationLocales(
                if (tag == null) LocaleListCompat.getEmptyLocaleList() else LocaleListCompat.forLanguageTags(tag)
            )
        },
    )
}

@Composable
internal actual fun rememberAppVersionName(): String {
    val context = LocalContext.current
    return remember(context) {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    }
}

@Composable
internal actual fun rememberAppSharer(): (text: String, chooserTitle: String) -> Unit {
    val context = LocalContext.current
    return remember(context) {
        { text, chooserTitle ->
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(send, chooserTitle))
        }
    }
}

internal actual val appShareLink: String? = "https://play.google.com/store/apps/details?id=tech.salroid.filmy"

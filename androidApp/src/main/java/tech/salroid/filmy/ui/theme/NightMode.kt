package tech.salroid.filmy.ui.theme

import androidx.appcompat.app.AppCompatDelegate
import com.webianks.filmy.core.model.ThemeMode

val ThemeMode.nightMode: Int
    get() = when (this) {
        ThemeMode.Light -> AppCompatDelegate.MODE_NIGHT_NO
        ThemeMode.Dark -> AppCompatDelegate.MODE_NIGHT_YES
        ThemeMode.FollowSystem -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
    }

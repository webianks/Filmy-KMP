package tech.salroid.filmy

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.webianks.filmy.shared.startFilmyKoinAndroid
import dagger.hilt.android.HiltAndroidApp
import tech.salroid.filmy.utility.PreferenceHelper

@HiltAndroidApp
class FilmyApplication : Application() {

    override fun onCreate() {
        // First, so whatever runs next can already ask Koin. Hilt starts in super.onCreate().
        startFilmyKoinAndroid(this, isDebug = BuildConfig.DEBUG)

        when (PreferenceHelper.getCurrentThemeMode(this)) {
            getString(R.string.mode_night_no) -> AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
            )
            getString(R.string.mode_night_yes) -> AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_YES
            )
            else -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        }
        super.onCreate()
    }
}
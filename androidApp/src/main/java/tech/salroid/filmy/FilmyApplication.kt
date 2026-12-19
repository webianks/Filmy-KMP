package tech.salroid.filmy

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.webianks.filmy.core.datastore.FilmyPreferences
import com.webianks.filmy.shared.di.initKoin
import dagger.hilt.android.HiltAndroidApp
import org.koin.android.ext.koin.androidContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.koin.core.context.GlobalContext
import tech.salroid.filmy.ui.theme.nightMode

@HiltAndroidApp
class FilmyApplication : Application() {

    override fun onCreate() {
        // First, so whatever runs next can already ask Koin. Hilt starts in super.onCreate().
        initKoin {
            androidContext(this@FilmyApplication)
        }

        val themeMode = runBlocking { GlobalContext.get().get<FilmyPreferences>().themeMode.first() }
        AppCompatDelegate.setDefaultNightMode(themeMode.nightMode)
        super.onCreate()
    }
}
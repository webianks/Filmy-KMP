package tech.salroid.filmy

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.webianks.filmy.core.datastore.FilmyPreferences
import com.webianks.filmy.core.domain.library.LibraryRepository
import com.webianks.filmy.shared.di.initKoin
import org.koin.android.ext.koin.androidContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.koin.core.context.GlobalContext
import tech.salroid.filmy.ui.theme.nightMode
import tech.salroid.filmy.ui.widget.WidgetRefresher

class FilmyApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        initKoin {
            androidContext(this@FilmyApplication)
        }

        val themeMode = runBlocking { GlobalContext.get().get<FilmyPreferences>().themeMode.first() }
        AppCompatDelegate.setDefaultNightMode(themeMode.nightMode)
        super.onCreate()

        appScope.launch {
            GlobalContext.get().get<LibraryRepository>().watchStateChanges.collect {
                WidgetRefresher.refresh(this@FilmyApplication)
            }
        }
    }
}
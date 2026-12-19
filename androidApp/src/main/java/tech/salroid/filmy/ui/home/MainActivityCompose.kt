package tech.salroid.filmy.ui.home

import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.webianks.filmy.core.datastore.FilmyPreferences
import com.webianks.filmy.shared.App
import com.webianks.filmy.shared.rememberDarkTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import tech.salroid.filmy.ui.theme.nightMode

@AndroidEntryPoint
class MainActivityCompose : AppCompatActivity() {

    @Inject
    lateinit var preferences: FilmyPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen().setKeepOnScreenCondition { false }
        super.onCreate(savedInstanceState)

        val throughShortcut = intent.getBooleanExtra("throughShortcut", false)
        // Read before the first frame, so it has the right theme and start screen.
        val startThemeMode = runBlocking { preferences.themeMode.first() }
        val showOnboarding = runBlocking { preferences.isColdStart.first() }

        // A no-op when the mode hasn't changed; otherwise AppCompat recreates the activity.
        lifecycleScope.launch {
            preferences.themeMode.collect { AppCompatDelegate.setDefaultNightMode(it.nightMode) }
        }

        setContent {
            val darkTheme = rememberDarkTheme(startThemeMode)

            val statusBarStyle =
                if (darkTheme) {
                    SystemBarStyle.dark(Color.Transparent.toArgb())
                } else {
                    SystemBarStyle.light(
                        Color.Transparent.toArgb(),
                        Color.Transparent.toArgb()
                    )
                }

            enableEdgeToEdge(
                statusBarStyle = statusBarStyle,
                navigationBarStyle = SystemBarStyle.auto(
                    Color.Transparent.toArgb(),
                    Color.Transparent.toArgb(),
                ) { !darkTheme },
            )
            App(
                showOnboarding = showOnboarding,
                darkTheme = darkTheme,
                startOnCollection = throughShortcut
            )
        }
    }
}
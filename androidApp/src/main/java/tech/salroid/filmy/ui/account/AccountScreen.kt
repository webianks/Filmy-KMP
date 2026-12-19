package tech.salroid.filmy.ui.account

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.webianks.filmy.core.model.ThemeMode
import com.webianks.filmy.feature.account.domain.Profile
import com.webianks.filmy.feature.account.presentation.SettingsViewModel
import com.webianks.filmy.feature.account.presentation.account.AccountLoginCard
import com.webianks.filmy.feature.account.presentation.account.LoginCard
import com.webianks.filmy.feature.settings.presentation.settings.SettingsScreen
import org.koin.compose.viewmodel.koinViewModel
import tech.salroid.filmy.BuildConfig
import tech.salroid.filmy.ui.theme.AppTheme
import tech.salroid.filmy.utility.FilmyUtility

@Composable
fun AccountScreen(
    onAboutClick: () -> Unit,
    onLicenseClick: () -> Unit,
    onMyListsClick: () -> Unit,
    modifier: Modifier = Modifier,
    settingsViewModel: SettingsViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val themeMode by settingsViewModel.themeMode.collectAsStateWithLifecycle()
    val region by settingsViewModel.region.collectAsStateWithLifecycle()
    val appLocales = AppCompatDelegate.getApplicationLocales()

    SettingsScreen(
        themeMode = themeMode,
        languageTag = if (appLocales.isEmpty) null else appLocales.toLanguageTags(),
        region = region.orEmpty(),
        versionName = BuildConfig.VERSION_NAME,
        onThemeModeChange = settingsViewModel::setThemeMode,
        onLanguageChange = { appTag ->
            AppCompatDelegate.setApplicationLocales(
                if (appTag == null) LocaleListCompat.getEmptyLocaleList() else LocaleListCompat.forLanguageTags(appTag)
            )
        },
        onRegionChange = settingsViewModel::setRegion,
        onMyListsClick = onMyListsClick,
        onLicensesClick = onLicenseClick,
        onAboutClick = onAboutClick,
        onShareClick = { FilmyUtility.startSharingIntent(context) },
        modifier = modifier,
        header = { AccountLoginCard() },
    )
}

@Composable
private fun AccountScreenPreviewContent(profile: Profile?, isLoading: Boolean) {
    AppTheme {
        SettingsScreen(
            themeMode = ThemeMode.FollowSystem,
            languageTag = null,
            region = "US",
            versionName = BuildConfig.VERSION_NAME,
            onThemeModeChange = {},
            onLanguageChange = {},
            onRegionChange = {},
            onMyListsClick = {},
            onLicensesClick = {},
            onAboutClick = {},
            onShareClick = {},
            header = { LoginCard(profile = profile, onLoginClick = {}, onLogoutClick = {}, isLoading = isLoading) },
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AccountScreenPreview() {
    AccountScreenPreviewContent(profile = Profile(id = 1, name = "John Doe", username = "johndoe123", tmdbAvatarPath = null, gravatarHash = null), isLoading = false)
}

@Preview(showBackground = true)
@Composable
fun AccountScreenLoadingPreview() {
    AccountScreenPreviewContent(profile = null, isLoading = true)
}

@Preview(showBackground = true)
@Composable
fun AccountScreenLoggedOutPreview() {
    AccountScreenPreviewContent(profile = null, isLoading = false)
}

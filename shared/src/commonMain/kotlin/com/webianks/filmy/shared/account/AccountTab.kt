package com.webianks.filmy.shared.account

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.webianks.filmy.core.designsystem.theme.FilmyTheme
import com.webianks.filmy.core.model.ThemeMode
import com.webianks.filmy.feature.account.domain.Profile
import com.webianks.filmy.feature.account.presentation.SettingsViewModel
import com.webianks.filmy.feature.account.presentation.account.AccountLoginCard
import com.webianks.filmy.feature.account.presentation.account.LoginCard
import com.webianks.filmy.feature.settings.presentation.settings.SettingsScreen
import com.webianks.filmy.shared.appShareLink
import com.webianks.filmy.shared.rememberAppLanguage
import com.webianks.filmy.shared.rememberAppSharer
import com.webianks.filmy.shared.rememberAppVersionName
import com.webianks.filmy.shared.resources.Res
import com.webianks.filmy.shared.resources.share_app_message
import com.webianks.filmy.shared.resources.share_with
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun AccountTab(
    onAboutClick: () -> Unit,
    onLicenseClick: () -> Unit,
    onMyListsClick: () -> Unit,
    modifier: Modifier = Modifier,
    settingsViewModel: SettingsViewModel = koinViewModel(),
) {
    val themeMode by settingsViewModel.themeMode.collectAsStateWithLifecycle()
    val region by settingsViewModel.region.collectAsStateWithLifecycle()
    val language = rememberAppLanguage()
    val share = rememberAppSharer()
    val shareMessage = stringResource(Res.string.share_app_message)
    val shareWith = stringResource(Res.string.share_with)

    SettingsScreen(
        themeMode = themeMode,
        languageTag = language.tag,
        region = region.orEmpty(),
        versionName = rememberAppVersionName(),
        onThemeModeChange = settingsViewModel::setThemeMode,
        onLanguageChange = language.set,
        onLanguageClick = language.openSettings,
        onRegionChange = settingsViewModel::setRegion,
        onMyListsClick = onMyListsClick,
        onLicensesClick = onLicenseClick,
        onAboutClick = onAboutClick,
        onShareClick = { share(shareAppText(shareMessage), shareWith) },
        modifier = modifier,
        header = { AccountLoginCard() },
    )
}

internal fun shareAppText(message: String): String =
    listOfNotNull(message, "*filmy*", appShareLink).joinToString("\n")

@Composable
private fun AccountTabPreviewContent(profile: Profile?, isLoading: Boolean) {
    FilmyTheme {
        SettingsScreen(
            themeMode = ThemeMode.FollowSystem,
            languageTag = null,
            region = "US",
            versionName = "4.0.0",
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
fun AccountTabPreview() {
    AccountTabPreviewContent(
        profile = Profile(id = 1, name = "John Doe", username = "johndoe123", tmdbAvatarPath = null, gravatarHash = null),
        isLoading = false,
    )
}

@Preview(showBackground = true)
@Composable
fun AccountTabLoadingPreview() {
    AccountTabPreviewContent(profile = null, isLoading = true)
}

@Preview(showBackground = true)
@Composable
fun AccountTabLoggedOutPreview() {
    AccountTabPreviewContent(profile = null, isLoading = false)
}

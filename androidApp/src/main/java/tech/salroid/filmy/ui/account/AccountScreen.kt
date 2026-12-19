package tech.salroid.filmy.ui.account

import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContract
import androidx.appcompat.app.AppCompatDelegate
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.core.os.LocaleListCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil3.compose.AsyncImage
import com.webianks.filmy.core.model.ThemeMode
import com.webianks.filmy.feature.settings.presentation.settings.SettingsScreen
import tech.salroid.filmy.BuildConfig
import tech.salroid.filmy.R
import tech.salroid.filmy.data.local.db.entity.Profile
import tech.salroid.filmy.ui.home.LoginViewModel
import tech.salroid.filmy.ui.theme.AppTheme
import tech.salroid.filmy.utility.FilmyUtility
import tech.salroid.filmy.utility.PreferenceHelper

@Composable
fun AccountScreen(
    onAboutClick: () -> Unit,
    onLicenseClick: () -> Unit,
    onMyListsClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiStateProfile by viewModel.uiStateProfile.collectAsState()
    val uiStateToken by viewModel.uiStateToken.collectAsState()
    val isLoggingOut by viewModel.isLoggingOut.collectAsState()
    val isAuthenticating by viewModel.isAuthenticating.collectAsState()

    var showLogoutDialog by remember { mutableStateOf(false) }

    val customTabLauncher = rememberLauncherForActivityResult(
        contract = object : ActivityResultContract<String, Int>() {
            override fun createIntent(context: Context, input: String): Intent {
                val customTabsIntent = CustomTabsIntent.Builder().build().intent
                customTabsIntent.data = input.toUri()
                return customTabsIntent
            }

            override fun parseResult(resultCode: Int, intent: Intent?): Int = resultCode
        }
    ) { }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (viewModel.requestToken != null && viewModel.sessionId == null) {
                    viewModel.getAccessToken()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(uiStateToken) {
        uiStateToken?.requestToken?.let { token ->
            if (viewModel.accessToken == null) {
                val url = "https://www.themoviedb.org/auth/access?request_token=$token"
                customTabLauncher.launch(url)
            }
        }
    }

    var themeMode by remember { mutableStateOf(PreferenceHelper.getCurrentThemeMode(context).toThemeMode()) }
    var region by remember { mutableStateOf(PreferenceHelper.getSelectedCountry(context)) }
    val appLocales = AppCompatDelegate.getApplicationLocales()

    SettingsScreen(
        themeMode = themeMode,
        languageTag = if (appLocales.isEmpty) null else appLocales.toLanguageTags(),
        region = region,
        versionName = BuildConfig.VERSION_NAME,
        onThemeModeChange = { mode ->
            themeMode = mode
            PreferenceHelper.setThemeMode(context, mode.storedValue)
            AppCompatDelegate.setDefaultNightMode(mode.nightMode)
        },
        onLanguageChange = { appTag ->
            AppCompatDelegate.setApplicationLocales(
                if (appTag == null) LocaleListCompat.getEmptyLocaleList() else LocaleListCompat.forLanguageTags(appTag)
            )
        },
        onRegionChange = { code ->
            region = code
            PreferenceHelper.setSelectedCountry(context, code)
        },
        onMyListsClick = onMyListsClick,
        onLicensesClick = onLicenseClick,
        onAboutClick = onAboutClick,
        onShareClick = { FilmyUtility.startSharingIntent(context) },
        modifier = modifier,
        header = {
            LoginCard(
                profile = uiStateProfile,
                onLoginClick = { viewModel.getRequestToken() },
                onLogoutClick = { showLogoutDialog = true },
                isLoading = isAuthenticating || isLoggingOut,
            )
        },
    )

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            text = { Text(stringResource(R.string.logout_confirmation)) },
            confirmButton = {
                Button(onClick = { showLogoutDialog = false }) {
                    Text(stringResource(android.R.string.cancel))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout()
                    }
                ) {
                    Text(stringResource(R.string.yes))
                }
            }
        )
    }
}

// androidApp still keeps the theme in SharedPreferences, as AppCompatDelegate's mode names.
private fun String?.toThemeMode(): ThemeMode = when (this) {
    "MODE_NIGHT_NO" -> ThemeMode.Light
    "MODE_NIGHT_YES" -> ThemeMode.Dark
    else -> ThemeMode.FollowSystem
}

private val ThemeMode.storedValue: String
    get() = when (this) {
        ThemeMode.Light -> "MODE_NIGHT_NO"
        ThemeMode.Dark -> "MODE_NIGHT_YES"
        ThemeMode.FollowSystem -> "MODE_NIGHT_FOLLOW_SYSTEM"
    }

private val ThemeMode.nightMode: Int
    get() = when (this) {
        ThemeMode.Light -> AppCompatDelegate.MODE_NIGHT_NO
        ThemeMode.Dark -> AppCompatDelegate.MODE_NIGHT_YES
        ThemeMode.FollowSystem -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
    }

@Composable
fun LoginCard(
    profile: Profile?,
    onLoginClick: () -> Unit,
    onLogoutClick: () -> Unit,
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 32.dp)
            .dropShadow(
                shape = RoundedCornerShape(12.dp),
                shadow = Shadow(
                    radius = 16.dp,
                    spread = 0.dp,
                    offset = DpOffset(0.dp, 4.dp),
                    alpha = 0.06f,
                    color = MaterialTheme.colorScheme.scrim
                )
            ),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val avatarUrl = profile?.let {
                    it.avatar?.tmdb?.avatarPath?.let { path ->
                        stringResource(R.string.member_profile_url, path)
                    } ?: it.avatar?.gravatar?.getCompleteUrl()
                }

                AsyncImage(
                    model = avatarUrl,
                    contentDescription = null,
                    placeholder = painterResource(R.drawable.default_avatar),
                    error = painterResource(R.drawable.default_avatar),
                    modifier = Modifier
                        .size(62.dp)
                        .padding(4.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(
                    modifier = Modifier.weight(1.0f)
                ) {
                    Text(
                        text = profile?.name ?: stringResource(R.string.login_message),
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.alpha(0.9f)
                    )
                    Text(
                        text = profile?.username ?: stringResource(R.string.login_message_benefit),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.alpha(0.6f)
                    )

                    if (profile == null) {
                        Button(
                            onClick = onLoginClick,
                            modifier = Modifier
                                .padding(top = 8.dp)
                                .width(100.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            enabled = !isLoading
                        ) {
                            Text(text = stringResource(R.string.login_now))
                        }
                    }
                }

                if (profile != null) {
                    IconButton(
                        onClick = onLogoutClick,
                        enabled = !isLoading
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_logout),
                            contentDescription = stringResource(R.string.logout),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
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
    AccountScreenPreviewContent(profile = Profile(name = "John Doe", username = "johndoe123"), isLoading = false)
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

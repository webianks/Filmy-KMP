package com.webianks.filmy.feature.settings.presentation.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.webianks.filmy.core.designsystem.icon.FilmyIcons
import com.webianks.filmy.core.designsystem.icon.PrivacyTip
import com.webianks.filmy.core.designsystem.icon.Public
import com.webianks.filmy.core.designsystem.resources.ic_language_24dp
import com.webianks.filmy.core.designsystem.theme.FilmyTheme
import com.webianks.filmy.core.model.SupportedLanguages
import com.webianks.filmy.core.model.ThemeMode
import com.webianks.filmy.core.ui.LocalBottomBarInset
import com.webianks.filmy.core.ui.component.RegionPickerDialog
import com.webianks.filmy.core.ui.countryName
import com.webianks.filmy.feature.settings.presentation.resources.Res
import com.webianks.filmy.feature.settings.presentation.resources.about
import com.webianks.filmy.feature.settings.presentation.resources.cancel
import com.webianks.filmy.feature.settings.presentation.resources.dark_mode
import com.webianks.filmy.feature.settings.presentation.resources.ic_article
import com.webianks.filmy.feature.settings.presentation.resources.ic_collections_bookmark_24dp
import com.webianks.filmy.feature.settings.presentation.resources.ic_document
import com.webianks.filmy.feature.settings.presentation.resources.ic_face
import com.webianks.filmy.feature.settings.presentation.resources.language
import com.webianks.filmy.feature.settings.presentation.resources.license
import com.webianks.filmy.feature.settings.presentation.resources.my_lists
import com.webianks.filmy.feature.settings.presentation.resources.privacy_policy
import com.webianks.filmy.feature.settings.presentation.resources.region
import com.webianks.filmy.feature.settings.presentation.resources.shareappdetails
import com.webianks.filmy.feature.settings.presentation.resources.summary_dark
import com.webianks.filmy.feature.settings.presentation.resources.summary_light
import com.webianks.filmy.feature.settings.presentation.resources.summary_system_default
import com.webianks.filmy.feature.settings.presentation.resources.theme
import com.webianks.filmy.feature.settings.presentation.resources.twotone_share_24
import com.webianks.filmy.feature.settings.presentation.resources.version
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.webianks.filmy.core.designsystem.resources.Res as DesignRes

private const val PRIVACY_POLICY_URL = "https://salroid.github.io/Filmy/privacy-policy/"

// The settings tab. [header] sits above the settings, for the sign-in card.
@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    languageTag: String?,
    region: String,
    versionName: String,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLanguageChange: (String?) -> Unit,
    onRegionChange: (String) -> Unit,
    onMyListsClick: () -> Unit,
    onLicensesClick: () -> Unit,
    onAboutClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier,
    // Replaces the language picker where the system owns the app's language.
    onLanguageClick: (() -> Unit)? = null,
    header: @Composable () -> Unit = {},
) {
    val uriHandler = LocalUriHandler.current
    var showThemeDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showRegionDialog by remember { mutableStateOf(false) }

    // "System Default" is the one entry that follows the app's language; the others are
    // always in their own script.
    val languageSummary = SupportedLanguages.firstOrNull { it.appTag == languageTag }
        ?.takeIf { it.appTag != null }?.nativeName
        ?: stringResource(Res.string.summary_system_default)
    val regionSummary = remember(region) { countryName(region) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState()),
    ) {
        header()

        Column(modifier = Modifier.padding(8.dp)) {
            PreferenceItem(
                title = stringResource(Res.string.theme),
                summary = stringResource(themeMode.label),
                icon = painterResource(Res.drawable.dark_mode),
                onClick = { showThemeDialog = true },
            )
            PreferenceItem(
                title = stringResource(Res.string.language),
                summary = languageSummary,
                icon = painterResource(DesignRes.drawable.ic_language_24dp),
                onClick = onLanguageClick ?: { showLanguageDialog = true },
            )
            PreferenceItem(
                title = stringResource(Res.string.region),
                summary = regionSummary,
                icon = rememberVectorPainter(FilmyIcons.Public),
                onClick = { showRegionDialog = true },
            )
            PreferenceItem(
                title = stringResource(Res.string.my_lists),
                icon = painterResource(Res.drawable.ic_collections_bookmark_24dp),
                onClick = onMyListsClick,
            )
            PreferenceItem(
                title = stringResource(Res.string.license),
                icon = painterResource(Res.drawable.ic_article),
                onClick = onLicensesClick,
            )
            PreferenceItem(
                title = stringResource(Res.string.privacy_policy),
                icon = rememberVectorPainter(FilmyIcons.PrivacyTip),
                onClick = { uriHandler.openUri(PRIVACY_POLICY_URL) },
            )
            PreferenceItem(
                title = stringResource(Res.string.version),
                summary = versionName,
                icon = painterResource(Res.drawable.ic_document),
                onClick = {},
            )
            PreferenceItem(
                title = stringResource(Res.string.shareappdetails),
                icon = painterResource(Res.drawable.twotone_share_24),
                onClick = onShareClick,
            )
            PreferenceItem(
                title = stringResource(Res.string.about),
                icon = painterResource(Res.drawable.ic_face),
                onClick = onAboutClick,
            )
        }
        Spacer(modifier = Modifier.height(LocalBottomBarInset.current))
    }

    if (showThemeDialog) {
        ChoiceDialog(
            title = stringResource(Res.string.theme),
            onDismiss = { showThemeDialog = false },
        ) {
            listOf(ThemeMode.Light, ThemeMode.Dark, ThemeMode.FollowSystem).forEach { mode ->
                ChoiceRow(
                    label = stringResource(mode.label),
                    selected = mode == themeMode,
                    onClick = {
                        showThemeDialog = false
                        onThemeModeChange(mode)
                    },
                )
            }
        }
    }

    if (showLanguageDialog) {
        ChoiceDialog(
            title = stringResource(Res.string.language),
            onDismiss = { showLanguageDialog = false },
        ) {
            SupportedLanguages.forEach { option ->
                ChoiceRow(
                    label = if (option.appTag == null) {
                        stringResource(Res.string.summary_system_default)
                    } else {
                        option.nativeName
                    },
                    selected = option.appTag == languageTag,
                    onClick = {
                        showLanguageDialog = false
                        onLanguageChange(option.appTag)
                    },
                )
            }
        }
    }

    if (showRegionDialog) {
        RegionPickerDialog(
            selectedCountry = region,
            onDismiss = { showRegionDialog = false },
            onCountrySelected = { code ->
                showRegionDialog = false
                onRegionChange(code)
            },
        )
    }
}

private val ThemeMode.label: StringResource
    get() = when (this) {
        ThemeMode.Light -> Res.string.summary_light
        ThemeMode.Dark -> Res.string.summary_dark
        ThemeMode.FollowSystem -> Res.string.summary_system_default
    }

@Composable
private fun PreferenceItem(
    title: String,
    icon: Painter,
    onClick: () -> Unit,
    summary: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick, role = Role.Button)
            .semantics(mergeDescendants = true) {}
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            if (summary != null) {
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.alpha(0.6f),
                )
            }
        }
    }
}

@Composable
private fun ChoiceDialog(
    title: String,
    onDismiss: () -> Unit,
    choices: @Composable () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, style = MaterialTheme.typography.titleLarge) },
        text = { Column(Modifier.selectableGroup()) { choices() } },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.cancel))
            }
        },
    )
}

@Composable
private fun ChoiceRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 16.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    FilmyTheme {
        SettingsScreen(
            themeMode = ThemeMode.FollowSystem,
            languageTag = null,
            region = "US",
            versionName = "3.2.0",
            onThemeModeChange = {},
            onLanguageChange = {},
            onRegionChange = {},
            onMyListsClick = {},
            onLicensesClick = {},
            onAboutClick = {},
            onShareClick = {},
        )
    }
}

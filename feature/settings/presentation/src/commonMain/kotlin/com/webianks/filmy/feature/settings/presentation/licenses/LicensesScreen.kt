package com.webianks.filmy.feature.settings.presentation.licenses

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.webianks.filmy.core.designsystem.icon.ArrowBack
import com.webianks.filmy.core.designsystem.icon.FilmyIcons
import com.webianks.filmy.core.designsystem.resources.back
import com.webianks.filmy.core.designsystem.theme.FilmyTheme
import com.webianks.filmy.feature.settings.presentation.resources.Res
import com.webianks.filmy.feature.settings.presentation.resources.license
import com.webianks.filmy.feature.settings.presentation.resources.newtmdb
import com.webianks.filmy.feature.settings.presentation.resources.open_source_libraries
import com.webianks.filmy.feature.settings.presentation.resources.powered_by_tmdb
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.webianks.filmy.core.designsystem.resources.Res as DesignRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LicensesScreen(onBackClick: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(Res.string.license)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(FilmyIcons.ArrowBack, contentDescription = stringResource(DesignRes.string.back))
                    }
                },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(Res.drawable.newtmdb),
                contentDescription = stringResource(Res.string.powered_by_tmdb),
                modifier = Modifier
                    .height(88.dp)
                    .padding(16.dp),
            )

            Text(
                text = stringResource(Res.string.open_source_libraries),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 8.dp),
            )
            OpenSourceLicenses.forEach { license ->
                OpenSourceLicenseRow(license)
            }
        }
    }
}

@Composable
private fun OpenSourceLicenseRow(license: OpenSourceLicense) {
    val uriHandler = LocalUriHandler.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClickLabel = license.url,
                role = Role.Button,
                onClick = { uriHandler.openUri(license.url) },
            )
            .padding(vertical = 8.dp),
    ) {
        Text(text = license.name, style = MaterialTheme.typography.bodyLarge)
        Text(
            text = license.license,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LicensesScreenPreview() {
    FilmyTheme {
        LicensesScreen(onBackClick = {})
    }
}

package com.webianks.filmy.feature.settings.presentation.about

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.webianks.filmy.core.designsystem.icon.ArrowBack
import com.webianks.filmy.core.designsystem.icon.FilmyIcons
import com.webianks.filmy.core.designsystem.resources.back
import com.webianks.filmy.core.designsystem.resources.default_avatar
import com.webianks.filmy.core.designsystem.theme.FilmyTheme
import com.webianks.filmy.feature.settings.presentation.resources.Res
import com.webianks.filmy.feature.settings.presentation.resources.about_screen_title
import com.webianks.filmy.feature.settings.presentation.resources.bio_salroid
import com.webianks.filmy.feature.settings.presentation.resources.bio_webianks
import com.webianks.filmy.feature.settings.presentation.resources.default_banner_min
import com.webianks.filmy.feature.settings.presentation.resources.email
import com.webianks.filmy.feature.settings.presentation.resources.github
import com.webianks.filmy.feature.settings.presentation.resources.name_salroid
import com.webianks.filmy.feature.settings.presentation.resources.name_webianks
import com.webianks.filmy.feature.settings.presentation.resources.website
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.webianks.filmy.core.designsystem.resources.Res as DesignRes

private const val IMAGES_URL = "https://d1s4mfv15j0tj6.cloudfront.net/android"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBackClick: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(Res.string.about_screen_title)) },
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            DeveloperCard(
                name = stringResource(Res.string.name_webianks),
                bio = stringResource(Res.string.bio_webianks),
                bannerUrl = "$IMAGES_URL/banner_webianks.jpg",
                profileUrl = "$IMAGES_URL/profile_webianks.jpeg",
                email = "webianks@gmail.com",
                githubUrl = "https://github.com/webianks",
                websiteUrl = "http://webianks.in",
            )

            DeveloperCard(
                name = stringResource(Res.string.name_salroid),
                bio = stringResource(Res.string.bio_salroid),
                bannerUrl = "$IMAGES_URL/banner_salroid.jpg",
                profileUrl = "$IMAGES_URL/profile_salroid.jpeg",
                email = "gupta.sajal631@gmail.com",
                githubUrl = "https://github.com/salroid",
                websiteUrl = "https://www.salroid.me",
            )
        }
    }
}

@Composable
private fun DeveloperCard(
    name: String,
    bio: String,
    bannerUrl: String,
    profileUrl: String,
    email: String,
    githubUrl: String,
    websiteUrl: String,
) {
    val uriHandler = LocalUriHandler.current

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
    ) {
        Column {
            Box(modifier = Modifier.height(175.dp)) {
                AsyncImage(
                    model = bannerUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(Res.drawable.default_banner_min),
                )

                AsyncImage(
                    model = profileUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(start = 16.dp, top = 55.dp)
                        .size(120.dp)
                        .border(4.dp, MaterialTheme.colorScheme.surface, CircleShape)
                        .padding(4.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(DesignRes.drawable.default_avatar),
                )
            }

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, fontSize = 20.sp),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = bio, style = MaterialTheme.typography.bodyMedium)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                // A device without an email app can't open mailto: links.
                TextButton(
                    onClick = { runCatching { uriHandler.openUri("mailto:$email") } },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(stringResource(Res.string.email), fontWeight = FontWeight.Bold)
                }

                TextButton(onClick = { uriHandler.openUri(githubUrl) }, modifier = Modifier.weight(1f)) {
                    Text(stringResource(Res.string.github), fontWeight = FontWeight.Bold)
                }

                TextButton(onClick = { uriHandler.openUri(websiteUrl) }, modifier = Modifier.weight(1f)) {
                    Text(stringResource(Res.string.website), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AboutScreenPreview() {
    FilmyTheme {
        AboutScreen(onBackClick = {})
    }
}

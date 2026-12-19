package com.webianks.filmy.feature.people.presentation.person

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.webianks.filmy.core.designsystem.icon.FilmyIcons
import com.webianks.filmy.core.designsystem.icon.Person
import com.webianks.filmy.core.designsystem.theme.FilmyTheme
import com.webianks.filmy.core.ui.formatReleaseDate
import com.webianks.filmy.feature.people.domain.PersonDetails
import com.webianks.filmy.feature.people.presentation.component.personRoleLabel
import com.webianks.filmy.feature.people.presentation.resources.Res
import com.webianks.filmy.feature.people.presentation.resources.person_age
import com.webianks.filmy.feature.people.presentation.resources.person_birthplace
import com.webianks.filmy.feature.people.presentation.resources.person_born
import com.webianks.filmy.feature.people.presentation.resources.person_credits
import com.webianks.filmy.feature.people.presentation.resources.person_died
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt
import kotlin.time.Clock

private const val COLOR_SHIFT_DURATION_MS = 400
private val RULE_STROKE_WIDTH = 1.dp
private val RULE_DASH_LENGTH = 4.dp
private val RULE_DASH_GAP = 4.dp

// The day ages are counted up to; null means today. Previews pin it so their screenshots
// don't change on a birthday.
internal val LocalAgeReferenceDate = staticCompositionLocalOf<LocalDate?> { null }

internal val PreviewAgeReferenceDate = LocalDate(2026, 6, 1)

internal val PersonTitleCardShape = RoundedCornerShape(24.dp)

// Widescreen, like the frame a title card is projected on.
internal const val PersonTitleCardAspectRatio = 16f / 9f
internal val PersonTitleCardMaxWidth = 560.dp

// The person's header, laid out like a film title card: their portrait fading into black on
// one side, their name and vital details billed beside it.
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PersonTitleCard(
    person: PersonDetails,
    creditCount: Int,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val fallbackColors = remember(scheme) { scheme.titleCardColors() }
    // Previews never load the portrait, so they start settled on the fallback.
    val startSettled = LocalInspectionMode.current

    // Null until the portrait has given its colours or failed to load, so the card never
    // flashes one set of colours before another.
    var resolvedColors by remember(person.profilePath, fallbackColors) {
        mutableStateOf(if (startSettled) fallbackColors else null)
    }
    val colors = resolvedColors ?: fallbackColors
    var portraitMissing by remember(person.profilePath) { mutableStateOf(startSettled) }
    val placeholderColor = scheme.surfaceContainerHigh
    val colorShift = tween<Color>(COLOR_SHIFT_DURATION_MS)
    val backdropTop by animateColorAsState(
        if (resolvedColors == null) placeholderColor else colors.background, colorShift, label = "card_backdrop_top",
    )
    val backdropBottom by animateColorAsState(
        if (resolvedColors == null) placeholderColor else colors.backgroundEdge, colorShift, label = "card_backdrop_bottom",
    )

    val reveal = remember(person.profilePath) { Animatable(if (startSettled) 1f else 0f) }
    val isResolved = resolvedColors != null
    LaunchedEffect(isResolved) {
        if (isResolved) {
            reveal.animateTo(1f, tween(durationMillis = 900, easing = FastOutSlowInEasing))
        }
    }

    Row(
        modifier = modifier
            .widthIn(max = PersonTitleCardMaxWidth)
            .fillMaxWidth()
            // At least 16:9, taller only when the billing needs it.
            .layout { measurable, constraints ->
                val minHeight = (constraints.maxWidth / PersonTitleCardAspectRatio).roundToInt()
                val placeable = measurable.measure(constraints.copy(minHeight = minHeight))
                layout(placeable.width, placeable.height) { placeable.place(0, 0) }
            }
            .height(IntrinsicSize.Min)
            .clip(PersonTitleCardShape)
            .background(Brush.verticalGradient(listOf(backdropTop, backdropBottom)))
            .semantics(mergeDescendants = true) {},
    ) {
        Box(
            modifier = Modifier
                .weight(0.36f)
                .fillMaxHeight()
                .clipToBounds()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.horizontalGradient(0.5f to Color.Black, 1f to Color.Transparent),
                        blendMode = BlendMode.DstIn,
                    )
                },
        ) {
            AsyncImage(
                model = "https://image.tmdb.org/t/p/w500${person.profilePath}",
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val scale = 1.12f - 0.12f * reveal.value
                        scaleX = scale
                        scaleY = scale
                        alpha = reveal.value
                    },
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                onError = {
                    portraitMissing = true
                    resolvedColors = fallbackColors
                },
                onSuccess = { state ->
                    scope.launch {
                        resolvedColors = portraitColors(state.result.image) ?: fallbackColors
                    }
                },
            )
            if (portraitMissing) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = reveal.value }
                        .background(colors.accent.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = FilmyIcons.Person,
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth(0.5f).aspectRatio(1f),
                        tint = colors.accent.copy(alpha = 0.6f),
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(0.64f)
                .fillMaxHeight()
                .padding(start = 8.dp, end = 16.dp, top = 14.dp, bottom = 14.dp)
                .graphicsLayer {
                    alpha = reveal.value
                    translationX = (1f - reveal.value) * 24.dp.toPx()
                },
            verticalArrangement = Arrangement.Center,
        ) {
            person.knownForDepartment?.takeIf { it.isNotBlank() }?.let { department ->
                Text(
                    text = personRoleLabel(department).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 3.sp,
                    color = colors.accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            Text(
                text = person.name.uppercase(),
                fontFamily = MaterialTheme.typography.titleLarge.fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 26.sp,
                letterSpacing = 1.sp,
                color = colors.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(8.dp))
            val ruleColor = colors.accent.copy(alpha = 0.25f)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(RULE_STROKE_WIDTH),
            ) {
                drawLine(
                    color = ruleColor,
                    start = Offset(0f, size.height / 2),
                    end = Offset(size.width, size.height / 2),
                    strokeWidth = size.height,
                    pathEffect = PathEffect.dashPathEffect(
                        floatArrayOf(RULE_DASH_LENGTH.toPx(), RULE_DASH_GAP.toPx()),
                    ),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            val birthday = person.birthday?.takeIf { it.isNotBlank() }
            val deathday = person.deathday?.takeIf { it.isNotBlank() }
            val ageReferenceDate = LocalAgeReferenceDate.current
            val age = remember(birthday, deathday, ageReferenceDate) {
                ageInYears(birthday, deathday, ageReferenceDate ?: Clock.System.todayIn(TimeZone.currentSystemDefault()))
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                birthday?.let {
                    BillingFact(stringResource(Res.string.person_born), it.readableDate(), colors)
                }
                deathday?.let {
                    BillingFact(stringResource(Res.string.person_died), it.readableDate(), colors)
                }
                age?.let {
                    BillingFact(stringResource(Res.string.person_age), it.toString(), colors)
                }
                if (creditCount > 0) {
                    BillingFact(stringResource(Res.string.person_credits), creditCount.toString(), colors)
                }
            }

            person.placeOfBirth?.takeIf { it.isNotBlank() }?.let { place ->
                Spacer(modifier = Modifier.height(6.dp))
                BillingFact(stringResource(Res.string.person_birthplace), place, colors)
            }
        }
    }
}

@Composable
private fun BillingFact(label: String, value: String, colors: TitleCardColors) {
    Column {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp,
            letterSpacing = 1.5.sp,
            color = colors.mutedText,
            maxLines = 1,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.Medium,
            color = colors.text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun String.readableDate(): String = formatReleaseDate(this).ifEmpty { this }

// Whole years from birthday to deathday, or to today while alive. Null without a usable birthday.
internal fun ageInYears(birthday: String?, deathday: String?, today: LocalDate): Int? {
    val born = birthday.toLocalDateOrNull() ?: return null
    val end = deathday.toLocalDateOrNull() ?: today
    val hadBirthdayThisYear = end.month > born.month || (end.month == born.month && end.day >= born.day)
    val age = end.year - born.year - if (hadBirthdayThisYear) 0 else 1
    return age.takeIf { it >= 0 }
}

private fun String?.toLocalDateOrNull(): LocalDate? = this?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

@Preview
@Composable
fun PersonTitleCardPreview() {
    FilmyTheme {
        CompositionLocalProvider(LocalAgeReferenceDate provides PreviewAgeReferenceDate) {
            PersonTitleCard(
                person = PersonDetails(
                    id = 287,
                    name = "Brad Pitt",
                    biography = null,
                    birthday = "1963-12-18",
                    deathday = null,
                    placeOfBirth = "Shawnee, Oklahoma, USA",
                    profilePath = null,
                    knownForDepartment = "Acting",
                    homepage = null,
                    imdbId = null,
                ),
                creditCount = 87,
            )
        }
    }
}

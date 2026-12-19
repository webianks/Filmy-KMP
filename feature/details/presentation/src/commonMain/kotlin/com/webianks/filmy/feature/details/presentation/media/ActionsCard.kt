package com.webianks.filmy.feature.details.presentation.media

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.webianks.filmy.core.designsystem.icon.FilmyIcons
import com.webianks.filmy.core.designsystem.icon.Star
import com.webianks.filmy.core.designsystem.icon.StarBorder
import com.webianks.filmy.core.designsystem.shiftedUntil
import com.webianks.filmy.feature.details.presentation.resources.ic_check
import com.webianks.filmy.feature.details.presentation.resources.ic_round_bookmark_add_24
import com.webianks.filmy.feature.details.presentation.resources.ic_round_bookmark_added_24
import com.webianks.filmy.feature.details.presentation.DetailsUiState
import com.webianks.filmy.feature.details.presentation.resources.Res
import com.webianks.filmy.feature.details.presentation.resources.add_to_list
import com.webianks.filmy.feature.details.presentation.resources.add_to_watchlist
import com.webianks.filmy.feature.details.presentation.resources.ic_collections_bookmark_24dp
import com.webianks.filmy.feature.details.presentation.resources.in_list
import com.webianks.filmy.feature.details.presentation.resources.rate
import com.webianks.filmy.feature.details.presentation.resources.watched
import com.webianks.filmy.feature.details.presentation.resources.watched_question
import com.webianks.filmy.feature.details.presentation.resources.watchlisted
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// Roughly a 4.5:1 contrast against the near-white / near-black page.
private const val MAX_TINT_LUMINANCE_ON_LIGHT = 0.16f
private const val MIN_TINT_LUMINANCE_ON_DARK = 0.35f

@Composable
internal fun ActionsCard(
    state: DetailsUiState,
    palette: PosterPalette?,
    onWatchedToggle: () -> Unit,
    onWatchlistToggle: () -> Unit,
    onRateClick: () -> Unit,
    onAddToListClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = isDarkTheme()
    // Selected items have to stand out from the page and the grey unselected ones, so the colour
    // comes from the palette's deep end on a light page and its bright end on a dark one.
    val tint = remember(palette, isDark) {
        if (isDark) {
            (palette?.lightVibrant ?: palette?.vibrant)
                ?.shiftedUntil(Color.White) { it.luminance() >= MIN_TINT_LUMINANCE_ON_DARK }
        } else {
            (palette?.darkVibrant ?: palette?.vibrant ?: palette?.darkMuted)
                ?.shiftedUntil(Color.Black) { it.luminance() <= MAX_TINT_LUMINANCE_ON_LIGHT }
        }
    } ?: MaterialTheme.colorScheme.primary

    val unselectedColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
    val haptic = LocalHapticFeedback.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 24.dp, start = 16.dp, end = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val check = painterResource(Res.drawable.ic_check)
        ActionItem(
            isSelected = state.isWatched,
            onIcon = check,
            offIcon = check,
            label = stringResource(if (state.isWatched) Res.string.watched else Res.string.watched_question),
            selectedColor = tint,
            unselectedColor = unselectedColor,
            onClick = {
                haptic.performHapticFeedback(
                    if (!state.isWatched) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff,
                )
                onWatchedToggle()
            },
            isToggle = true,
            modifier = Modifier.weight(1f),
        )

        ActionDivider()

        ActionItem(
            isSelected = state.isWatchlist,
            onIcon = painterResource(Res.drawable.ic_round_bookmark_added_24),
            offIcon = painterResource(Res.drawable.ic_round_bookmark_add_24),
            label = stringResource(if (state.isWatchlist) Res.string.watchlisted else Res.string.add_to_watchlist),
            selectedColor = tint,
            unselectedColor = unselectedColor,
            onClick = {
                haptic.performHapticFeedback(
                    if (!state.isWatchlist) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff,
                )
                onWatchlistToggle()
            },
            isToggle = true,
            modifier = Modifier.weight(1f),
        )

        ActionDivider()

        ActionItem(
            isSelected = state.userRating != null,
            onIcon = rememberVectorPainter(FilmyIcons.Star),
            offIcon = rememberVectorPainter(FilmyIcons.StarBorder),
            label = state.userRating?.let { "★ $it" } ?: stringResource(Res.string.rate),
            selectedColor = tint,
            unselectedColor = unselectedColor,
            onClick = onRateClick,
            modifier = Modifier.weight(1f),
        )

        ActionDivider()

        val bookmark = painterResource(Res.drawable.ic_collections_bookmark_24dp)
        ActionItem(
            isSelected = state.isInList,
            onIcon = bookmark,
            offIcon = bookmark,
            label = stringResource(if (state.isInList) Res.string.in_list else Res.string.add_to_list),
            selectedColor = tint,
            unselectedColor = unselectedColor,
            onClick = onAddToListClick,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ActionDivider() {
    VerticalDivider(
        modifier = Modifier.height(24.dp),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
    )
}

@Composable
private fun ActionItem(
    isSelected: Boolean,
    onIcon: Painter,
    offIcon: Painter,
    label: String,
    selectedColor: Color,
    unselectedColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isToggle: Boolean = false,
) {
    val color by animateColorAsState(
        targetValue = if (isSelected) selectedColor else unselectedColor,
        label = "color_anim",
    )

    // A small bounce when the item becomes selected, but not for one already selected on opening.
    var hasComposedOnce by remember { mutableStateOf(false) }
    val scale = remember { Animatable(1f) }
    LaunchedEffect(isSelected) {
        if (isSelected && hasComposedOnce) {
            scale.animateTo(1.35f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessHigh))
            scale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow))
        }
        hasComposedOnce = true
    }

    Column(
        modifier = modifier
            .then(
                if (isToggle) {
                    Modifier.toggleable(
                        value = isSelected,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(),
                        role = Role.Checkbox,
                        onValueChange = { onClick() },
                    )
                } else {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(),
                        role = Role.Button,
                        onClick = onClick,
                    )
                },
            )
            .semantics(mergeDescendants = true) {}
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = if (isSelected) onIcon else offIcon,
            contentDescription = null,
            tint = color,
            modifier = Modifier
                .size(22.dp)
                .scale(scale.value),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

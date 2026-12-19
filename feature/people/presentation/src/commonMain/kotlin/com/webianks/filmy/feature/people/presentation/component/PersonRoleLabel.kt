package com.webianks.filmy.feature.people.presentation.component

import androidx.compose.runtime.Composable
import com.webianks.filmy.feature.people.presentation.resources.Res
import com.webianks.filmy.feature.people.presentation.resources.person_role_acting
import com.webianks.filmy.feature.people.presentation.resources.person_role_art
import com.webianks.filmy.feature.people.presentation.resources.person_role_camera
import com.webianks.filmy.feature.people.presentation.resources.person_role_costume_makeup
import com.webianks.filmy.feature.people.presentation.resources.person_role_creator
import com.webianks.filmy.feature.people.presentation.resources.person_role_crew
import com.webianks.filmy.feature.people.presentation.resources.person_role_directing
import com.webianks.filmy.feature.people.presentation.resources.person_role_editing
import com.webianks.filmy.feature.people.presentation.resources.person_role_lighting
import com.webianks.filmy.feature.people.presentation.resources.person_role_production
import com.webianks.filmy.feature.people.presentation.resources.person_role_sound
import com.webianks.filmy.feature.people.presentation.resources.person_role_visual_effects
import com.webianks.filmy.feature.people.presentation.resources.person_role_writing
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

// TMDB's known_for_department ("Directing") as a role ("Director"); unknown ones show as sent.
@Composable
internal fun personRoleLabel(department: String): String =
    departmentRole(department)?.let { stringResource(it) } ?: department

private fun departmentRole(department: String): StringResource? = when (department.trim().lowercase()) {
    "acting" -> Res.string.person_role_acting
    "directing" -> Res.string.person_role_directing
    "writing" -> Res.string.person_role_writing
    "production" -> Res.string.person_role_production
    "editing" -> Res.string.person_role_editing
    "camera" -> Res.string.person_role_camera
    "sound" -> Res.string.person_role_sound
    "art" -> Res.string.person_role_art
    "costume & make-up" -> Res.string.person_role_costume_makeup
    "visual effects" -> Res.string.person_role_visual_effects
    "lighting" -> Res.string.person_role_lighting
    "crew" -> Res.string.person_role_crew
    "creator" -> Res.string.person_role_creator
    else -> null
}

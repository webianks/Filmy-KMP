package com.webianks.filmy.core.ui

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// The height of a bar floating over a tab's bottom edge, such as iOS 26's glass tab bar. Tab
// lists add it to their bottom padding so they scroll under the bar but can still reach the end.
val LocalBottomBarInset = compositionLocalOf { 0.dp }

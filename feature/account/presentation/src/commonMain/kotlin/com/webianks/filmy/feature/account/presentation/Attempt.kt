package com.webianks.filmy.feature.account.presentation

import com.webianks.filmy.core.domain.crash_reporting.reportNonFatal
import kotlinx.coroutines.CancellationException

// Runs block, reporting a failure instead of throwing it. False when it failed.
internal suspend fun attempt(block: suspend () -> Unit): Boolean = try {
    block()
    true
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    e.reportNonFatal()
    false
}

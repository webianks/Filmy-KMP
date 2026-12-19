package com.webianks.filmy.feature.details.presentation

import com.webianks.filmy.core.domain.crash_reporting.reportNonFatal
import kotlinx.coroutines.CancellationException

// Runs block, reporting a failure instead of throwing it. Null when it failed.
internal suspend fun <T> attempt(block: suspend () -> T): T? = try {
    block()
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    e.reportNonFatal()
    null
}

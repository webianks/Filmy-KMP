package com.webianks.filmy.core.ui

import kotlinx.datetime.LocalDate

/**
 * Formats a TMDB `release_date` or `first_air_date` for display: "15 Oct 1999", with the month
 * in the user's language ("15 Okt. 1999" in German).
 *
 * Returns "" for anything that isn't a real yyyy-MM-dd date, including the empty string TMDB
 * sends for unreleased titles.
 */
fun formatReleaseDate(raw: String): String {
    val date = runCatching { LocalDate.parse(raw) }.getOrNull() ?: return ""
    return formatDayShortMonthYear(date)
}

/**
 * [date] as "dd MMM yyyy" in the current locale, on the Gregorian calendar.
 *
 * Platform code because kotlinx-datetime has no localized month names: Android formats with
 * java.text, iOS with NSDateFormatter.
 */
internal expect fun formatDayShortMonthYear(date: LocalDate): String

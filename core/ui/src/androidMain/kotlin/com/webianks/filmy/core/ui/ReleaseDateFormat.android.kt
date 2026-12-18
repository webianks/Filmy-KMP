package com.webianks.filmy.core.ui

import java.text.SimpleDateFormat
import java.util.GregorianCalendar
import java.util.Locale
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number

// java.text rather than java.time: java.time needs API 26 (or core library desugaring), and
// minSdk is 24. SimpleDateFormat isn't thread-safe, so each call makes its own.
// The calendar and the formatter both use the default time zone, so the day can't shift.
internal actual fun formatDayShortMonthYear(date: LocalDate): String {
    val calendar = GregorianCalendar(date.year, date.month.number - 1, date.day)
    return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(calendar.time)
}

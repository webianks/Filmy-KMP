package com.webianks.filmy.core.ui

import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSDateComponents
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.currentLocale

// Gregorian on purpose: an iPhone can be set to the Buddhist or Japanese calendar, and
// "yyyy" would then print 2567 for 2024. The calendar and the formatter share the same
// calendar and the default time zone, so the day can't shift.
internal actual fun formatDayShortMonthYear(date: LocalDate): String {
    val gregorian = checkNotNull(NSCalendar.calendarWithIdentifier(NSCalendarIdentifierGregorian))
    val components = NSDateComponents().apply {
        year = date.year.toLong()
        month = date.month.number.toLong()
        day = date.day.toLong()
    }
    val nsDate = gregorian.dateFromComponents(components) ?: return ""
    val formatter = NSDateFormatter().apply {
        calendar = gregorian
        locale = NSLocale.currentLocale
        dateFormat = "dd MMM yyyy"
    }
    return formatter.stringFromDate(nsDate)
}

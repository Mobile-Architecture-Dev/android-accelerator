package com.androidaccelerator.p19.ch01.bill

import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSCalendarUnitHour
import platform.Foundation.NSDate
import platform.Foundation.NSTimeZone
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.timeZoneWithName

actual fun hourOfDay(epochSeconds: Long, timeZone: String): Int {
    val calendar = NSCalendar(calendarIdentifier = NSCalendarIdentifierGregorian)
    calendar.timeZone = requireNotNull(NSTimeZone.timeZoneWithName(timeZone)) { "unknown time zone $timeZone" }
    val date = NSDate.dateWithTimeIntervalSince1970(epochSeconds.toDouble())
    return calendar.component(NSCalendarUnitHour, fromDate = date).toInt()
}

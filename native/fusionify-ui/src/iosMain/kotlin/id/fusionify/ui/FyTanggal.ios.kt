package id.fusionify.ui

import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate

// Selalu kalender Masehi, walau iPhone-nya memakai kalender Buddha atau Hijriah
internal actual fun tanggalPerangkat(): FyTanggal {
    val k = NSCalendar(calendarIdentifier = NSCalendarIdentifierGregorian)
    val c = k.components(NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay, fromDate = NSDate())
    return FyTanggal(c.year.toInt(), c.month.toInt(), c.day.toInt())
}

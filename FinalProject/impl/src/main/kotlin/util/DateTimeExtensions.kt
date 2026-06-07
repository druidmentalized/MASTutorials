package mas.finalproject.util

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.number

internal fun LocalDate.fmt(): String {
    val m = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")[month.number - 1]
    return "$day $m $year"
}

internal fun LocalTime.fmt() = "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"

internal fun DayOfWeek.abbr() = when (this) {
    DayOfWeek.MONDAY -> "Mon"
    DayOfWeek.TUESDAY -> "Tue"
    DayOfWeek.WEDNESDAY -> "Wed"
    DayOfWeek.THURSDAY -> "Thu"
    DayOfWeek.FRIDAY -> "Fri"
    DayOfWeek.SATURDAY -> "Sat"
    DayOfWeek.SUNDAY -> "Sun"
}

internal fun timesOverlap(s1: LocalTime, e1: LocalTime, s2: LocalTime, e2: LocalTime) = s1 < e2 && s2 < e1

internal fun datesOverlap(s1: LocalDate, e1: LocalDate?, s2: LocalDate, e2: LocalDate?): Boolean {
    val firstEndsAfterSecondStarts = e1 == null || s2 <= e1
    val secondEndsAfterFirstStarts = e2 == null || s1 <= e2
    return firstEndsAfterSecondStarts && secondEndsAfterFirstStarts
}

internal fun parseTime(s: String): LocalTime {
    val parts = s.split(":")
    return LocalTime(parts[0].toInt(), parts[1].toInt())
}

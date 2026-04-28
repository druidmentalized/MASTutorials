package org.project.course.place

interface LiveCourse {
    val address: String
    fun printAttendanceInfo(): String = "Attend in person: $address"
}

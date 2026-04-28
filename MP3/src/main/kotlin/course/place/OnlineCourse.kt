package org.project.course.place

interface OnlineCourse {
    val platformUrl: String
    fun printAttendanceInfo(): String = "Attend online: $platformUrl"
}

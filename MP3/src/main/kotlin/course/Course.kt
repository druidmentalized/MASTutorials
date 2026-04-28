package org.project.course

import org.project.course.availability.Availability

abstract class Course(val title: String, var availability: Availability) {
    abstract fun printAttendanceInfo(): String
    fun generateCertificate() = availability.generateCertificate(title)
}

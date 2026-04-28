package org.project.course.place

import org.project.course.Course
import org.project.course.availability.Availability

class OutdoorCourse(
    override val address: String,
    title: String,
    availability: Availability
) : Course(title, availability), LiveCourse {
    override fun printAttendanceInfo(): String = super.printAttendanceInfo()
}

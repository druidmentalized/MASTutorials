package org.project.course.place

import org.project.course.Course
import org.project.course.availability.Availability

class WebCourse(
    override val platformUrl: String,
    title: String,
    availability: Availability
) : Course(title, availability), OnlineCourse {
    override fun printAttendanceInfo(): String = super.printAttendanceInfo()
}

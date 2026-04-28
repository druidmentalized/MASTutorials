package org.project.course.place

import org.project.course.Course
import org.project.course.availability.Availability

class HybridCourse(
    override val platformUrl: String,
    override val address: String,
    val onsiteRatio: OnsiteRatio,
    title: String,
    availability: Availability,
) : Course(title, availability), OnlineCourse, LiveCourse {
    @JvmInline
    value class OnsiteRatio(val value: Double) {
        init {
            require(value in 0.0..1.0) { "OnsiteRatio must be in 0.0..1.0" }
        }
    }

    override fun printAttendanceInfo(): String =
        "Possibilities to attend this course: " + super<OnlineCourse>.printAttendanceInfo() + "|" + super<LiveCourse>.printAttendanceInfo()
}

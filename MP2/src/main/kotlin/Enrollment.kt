package org.project

import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

class Enrollment(
    val course: Course,
    val learner: Learner,
    val enrolledAt: LocalDateTime = LocalDateTime.now(),
    val completedAt: LocalDateTime? = null,
) {
    init {
        require(learner.enrollments.none { it.course == course }) { "Learner ${learner.name} is already enrolled in ${course.title}" }
        require(course.enrollments.none { it.learner == learner }) { "Learner ${learner.name} is already enrolled in ${course.title}" }
        course.addEnrollment(this)
        learner.addEnrollment(this)
    }

    val daysSpent: Long? get() = completedAt?.let { ChronoUnit.DAYS.between(enrolledAt, it) }

    fun remove() {
        course.removeEnrollment(this)
        learner.removeEnrollment(this)
    }
}

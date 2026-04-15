package org.project

import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

data class Enrollment(
    val course: Course,
    val learner: Learner,
    val completedAt: LocalDateTime? = null,
    val enrolledAt: LocalDateTime = LocalDateTime.now(),
) {
    init {
        require(learner.enrollments.none { it.course == course }) { "Learner ${learner.name} is already enrolled in ${course.title}" }
        course.addEnrollment(this)
        learner.addEnrollment(this)
    }

    val daysSpent: Long? get() = completedAt?.let { ChronoUnit.DAYS.between(enrolledAt, it) }

    fun remove() {
        course.removeEnrollment(this)
        learner.removeEnrollment(this)
    }
}

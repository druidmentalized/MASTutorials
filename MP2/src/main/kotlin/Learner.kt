package org.project

import java.time.LocalDateTime

class Learner(
    val name: String,
    var isVip: Boolean = false,
    val email: String? = null,
    val registeredAt: LocalDateTime = LocalDateTime.now()
) {
    private val _enrollments: MutableSet<Enrollment> = mutableSetOf()
    val enrollments: Set<Enrollment> get() = _enrollments

    fun enrollToCourse(course: Course) = Enrollment(course, this)

    internal fun addEnrollment(enrollment: Enrollment) {
        require(enrollment.learner == this) { "This learner belongs to ${enrollment.learner}, you can not assign it there" }
        _enrollments.add(enrollment)
    }

    internal fun removeEnrollment(enrollment: Enrollment) {
        if (_enrollments.remove(enrollment)) enrollment.remove();
    }
}

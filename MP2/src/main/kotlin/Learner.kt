package org.project

import java.time.LocalDateTime

data class Learner(
    val name: String,
    var isVip: Boolean = false,
    val email: String? = null,
    val registeredAt: LocalDateTime = LocalDateTime.now()
) {
    private val _enrollments: MutableSet<Enrollment> = mutableSetOf()
    val enrollments: Set<Enrollment> get() = _enrollments

    fun enrollToCourse(course: Course) = Enrollment(course, this)
    fun addEnrollment(enrollment: Enrollment) = _enrollments.add(enrollment)
    fun removeEnrollment(enrollment: Enrollment) = _enrollments.remove(enrollment)
}

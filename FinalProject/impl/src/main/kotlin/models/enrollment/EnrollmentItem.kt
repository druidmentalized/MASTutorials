package mas.finalproject.models.enrollment

import mas.finalproject.persistence.entities.Enrollment

data class EnrollmentItem(val studentName: String, val passed: Boolean)

fun Enrollment.toItem() = EnrollmentItem(student.user.name, passed)

fun Iterable<Enrollment>.toItems() = map { it.toItem() }
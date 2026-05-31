package mas.finalproject.service

import mas.finalproject.domain.enrollment.EnrollmentItem
import mas.finalproject.persistence.entities.CourseRun
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

fun getEnrollmentsForRun(runId: Int): List<EnrollmentItem> = transaction {
    val run = CourseRun.findById(runId) ?: return@transaction emptyList()
    run.enrollments.map { EnrollmentItem(it.student.user.name, it.passed) }
}


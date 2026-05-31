package mas.finalproject.service

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import mas.finalproject.domain.enrollment.EnrollmentItem
import mas.finalproject.domain.run.RunConstraintCheck
import mas.finalproject.persistence.entities.CourseRun
import mas.finalproject.persistence.entities.course.Course
import mas.finalproject.persistence.entities.user.Instructor
import mas.finalproject.persistence.tables.courses.runs.RunStatus
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

fun getEnrollmentsForRun(runId: Int): List<EnrollmentItem> = transaction {
    val run = CourseRun.findById(runId) ?: return@transaction emptyList()
    run.enrollments.map { EnrollmentItem(it.student.user.name, it.passed) }
}

fun createRun(
    courseId: Int,
    instructorId: Int,
    startedAt: LocalDate,
    endedAt: LocalDate?,
    startTime: LocalTime,
    endTime: LocalTime,
    days: List<DayOfWeek>,
    maxPeople: Int,
    room: String?
) = transaction {
    val course = Course.findById(courseId)!!
    val instructor = Instructor.findById(instructorId)!!
    CourseRun.new {
        this.course = course
        this.instructor = instructor
        this.startedAt = startedAt
        this.endedAt = endedAt
        this.startTime = startTime
        this.endTime = endTime
        this.days = days
        this.maxPeople = maxPeople
        this.status = RunStatus.SCHEDULED
        this.room = room
    }
}

fun checkRunConstraints(
    courseId: Int,
    instructorId: Int,
    days: List<DayOfWeek>,
    startTime: LocalTime,
    endTime: LocalTime,
    isLive: Boolean
): RunConstraintCheck {
    if (days.isEmpty()) return RunConstraintCheck.NoDaysSelected

    val freeInstructors = freeInstructorsFor(courseId, days, startTime, endTime)

    return when {
        freeInstructors.isEmpty() -> RunConstraintCheck.NoFreeInstructors(days, startTime, endTime)
        freeInstructors.none { it.id == instructorId } -> {
            val conflictingName = getQualifiedInstructors(courseId).find { it.id == instructorId }?.name ?: "Instructor"
            RunConstraintCheck.InstructorConflict(conflictingName, freeInstructors)
        }
        isLive -> RunConstraintCheck.NeedsRoomSelection
        else -> RunConstraintCheck.Ready
    }
}

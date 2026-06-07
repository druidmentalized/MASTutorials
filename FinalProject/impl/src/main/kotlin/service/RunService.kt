package mas.finalproject.service

import mas.finalproject.models.enrollment.EnrollmentItem
import mas.finalproject.models.enrollment.toItems
import mas.finalproject.models.run.RunConstraintCheck
import mas.finalproject.models.run.RunInput
import mas.finalproject.persistence.entities.CourseRun
import mas.finalproject.persistence.entities.course.Course
import mas.finalproject.persistence.entities.user.Instructor
import mas.finalproject.persistence.tables.courses.runs.RunStatus
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

fun getEnrollmentsForRun(runId: Int): List<EnrollmentItem> = transaction {
    CourseRun.findById(runId)?.enrollments?.toItems() ?: emptyList()
}

fun createRun(courseId: Int, input: RunInput) = transaction {
    val course = Course.findById(courseId) ?: error("Course $courseId not found")
    val instructor = Instructor.findById(input.instructorId) ?: error("Instructor $input not found")

    CourseRun.new {
        this.course = course
        this.instructor = instructor
        this.startedAt = input.startedAt
        this.endedAt = input.endedAt
        this.startTime = input.startTime
        this.endTime = input.endTime
        this.days = input.days
        this.maxPeople = input.maxPeople
        this.status = RunStatus.SCHEDULED
        this.room = input.room
    }
}

fun checkRunConstraints(courseId: Int, input: RunInput, isLive: Boolean): RunConstraintCheck {
    if (input.days.isEmpty()) return RunConstraintCheck.NoDaysSelected

    val freeInstructors = freeInstructorsFor(courseId, input.days, input.startTime, input.endTime)

    return when {
        freeInstructors.isEmpty() -> RunConstraintCheck.NoFreeInstructors(input.days, input.startTime, input.endTime)

        freeInstructors.none { it.id == input.instructorId } -> {
            val conflictingName = getQualifiedInstructors(courseId)
                .find { it.id == input.instructorId }?.name ?: "Instructor"
            RunConstraintCheck.InstructorConflict(conflictingName, freeInstructors)
        }

        isLive -> RunConstraintCheck.NeedsRoomSelection
        else -> RunConstraintCheck.Ready
    }
}
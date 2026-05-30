package mas.finalproject.persistence.tables.courses.runs

import mas.finalproject.persistence.entities.CourseRun.Companion.DEFAULT_MAX_PEOPLE
import mas.finalproject.persistence.tables.courses.Courses
import mas.finalproject.persistence.tables.users.Instructors
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.datetime.date
import org.jetbrains.exposed.v1.datetime.time

object CoursesRuns : IntIdTable("courses_runs") {
    val startedAt = date("started_at")
    val endedAt = date("ended_at").nullable()
    val startTime = time("start_time")
    val endTime = time("end_time")
    val daysRaw = varchar("days_raw", 255)
    val room = varchar("room", 255).nullable()
    val maxPeople = integer("max_people").default(DEFAULT_MAX_PEOPLE)
    val status = enumerationByName("status", 255, RunStatus::class)
    val courseId = reference("course_id", Courses, onDelete = ReferenceOption.RESTRICT)
    val instructorId = reference("instructor_id", Instructors, onDelete = ReferenceOption.RESTRICT)
}
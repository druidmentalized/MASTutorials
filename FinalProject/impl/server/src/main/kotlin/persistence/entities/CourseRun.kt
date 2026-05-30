package mas.finalproject.persistence.entities

import kotlinx.datetime.DayOfWeek
import mas.finalproject.persistence.entities.course.Course
import mas.finalproject.persistence.entities.course.LiveCourse
import mas.finalproject.persistence.entities.user.Instructor
import mas.finalproject.persistence.entities.user.Student
import mas.finalproject.persistence.tables.Enrollments
import mas.finalproject.persistence.tables.courses.runs.CoursesRuns
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass

class CourseRun(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<CourseRun>(CoursesRuns) {
        const val DEFAULT_MAX_PEOPLE = 20

        override fun new(init: CourseRun.() -> Unit) =
            super.new(init).also { it.validate() }
        override fun new(id: Int?, init: CourseRun.() -> Unit) =
            super.new(id, init).also { it.validate() }
    }

    val startedAt by CoursesRuns.startedAt
    var endedAt by CoursesRuns.endedAt
    val startTime by CoursesRuns.startTime
    val endTime by CoursesRuns.endTime
    val room by CoursesRuns.room
    var status by CoursesRuns.status
    var maxPeople by CoursesRuns.maxPeople

    private val daysRaw by CoursesRuns.daysRaw
    val days: List<DayOfWeek>
        get() = daysRaw
            .split(",")
            .map { DayOfWeek.valueOf(it) }

    var course by Course referencedOn CoursesRuns.courseId
    var instructor by Instructor referencedOn CoursesRuns.instructorId
    var students by Student via Enrollments

    fun calculateSuccessRate() {
        // TODO: implement
        error("Not implemented yet")
    }

    private fun validate() {
        require(days.isNotEmpty()) { "Courses run must have at least one day" }
        require(maxPeople > 0) { "Group limit must be positive" }

        when (course) {
            is LiveCourse if room == null -> error("Live courses must have a room specified.")
            !is LiveCourse if room != null -> error("Only live courses can have a room assignment.")
        }
    }
}
package mas.finalproject.persistence.entities

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import mas.finalproject.persistence.entities.course.Course
import mas.finalproject.persistence.entities.course.LiveCourse
import mas.finalproject.persistence.entities.user.Instructor
import mas.finalproject.persistence.tables.Enrollments
import mas.finalproject.persistence.tables.courses.runs.CoursesRuns
import mas.finalproject.persistence.tables.courses.runs.RunStatus
import mas.finalproject.util.datesOverlap
import mas.finalproject.util.timesOverlap
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass

class CourseRun(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<CourseRun>(CoursesRuns) {
        const val DEFAULT_MAX_PEOPLE = 20
        val ACTIVE_STATUSES = setOf(RunStatus.ONGOING, RunStatus.SCHEDULED)

        override fun new(init: CourseRun.() -> Unit) = super.new(init).also { it.validate() }
        override fun new(id: Int?, init: CourseRun.() -> Unit) = super.new(id, init).also { it.validate() }

        fun roomTaken(
            room: String,
            days: List<DayOfWeek>,
            startTime: LocalTime,
            endTime: LocalTime,
            startedAt: LocalDate,
            endedAt: LocalDate?,
            excludeRunId: EntityID<Int>? = null
        ): Boolean {
            val otherRunsInRoom = find { CoursesRuns.room eq room }
            return otherRunsInRoom.any { other ->
                other.id != excludeRunId
                        &&
                other.status in ACTIVE_STATUSES
                        &&
                days.intersect(other.days.toSet()).isNotEmpty()
                        &&
                timesOverlap(startTime, endTime, other.startTime, other.endTime)
                        &&
                datesOverlap(startedAt, endedAt, other.startedAt, other.endedAt)
            }
        }
    }

    var startedAt by CoursesRuns.startedAt
    var endedAt by CoursesRuns.endedAt
    var startTime by CoursesRuns.startTime
    var endTime by CoursesRuns.endTime
    var room by CoursesRuns.room
    var status by CoursesRuns.status
    var maxPeople by CoursesRuns.maxPeople

    private var daysRaw by CoursesRuns.daysRaw
    var days: List<DayOfWeek>
        get() = daysRaw.split(",").map { DayOfWeek.valueOf(it) }
        set(value) {
            daysRaw = value.joinToString(",") { it.name }
        }

    var course by Course referencedOn CoursesRuns.courseId
    var instructor by Instructor referencedOn CoursesRuns.instructorId
    val enrollments by Enrollment referrersOn Enrollments.courseRunId

    fun addEnrollment(enrollment: Enrollment) {
        if (enrollment.courseRun == this) return
        enrollment.courseRun = this
    }

    fun runCourse() {
        status = RunStatus.SCHEDULED
    }

    fun closeEnrollments() {
        require(status == RunStatus.SCHEDULED) { "Can only close enrollments on a scheduled run" }
        status = RunStatus.ONGOING
    }

    fun cancel() {
        require(
            status in setOf(
                RunStatus.SCHEDULED,
                RunStatus.ONGOING
            )
        ) { "Can only cancel a scheduled or ongoing run" }
        status = RunStatus.CANCELLED
    }

    fun endCourse() {
        require(status == RunStatus.ONGOING) { "Can only end an ongoing run" }
        require(endedAt != null) { "endedAt must be set to end the course" }
        status = RunStatus.COMPLETED
    }

    fun archiveRun() {
        require(status == RunStatus.COMPLETED) { "Can only archive a completed run" }
        status = RunStatus.ARCHIVED
    }

    fun calculateSuccessRate(): Double {
        val all = enrollments.toList()
        if (all.isEmpty()) return 0.0
        return all.count { it.passed }.toDouble() / all.size
    }

    private fun validate() {
        require(days.isNotEmpty()) { "Courses run must have at least one day" }
        require(maxPeople > 0) { "Group limit must be positive" }
        require(endedAt?.let{ startedAt < endedAt!! } ?: true) { "Course start time can't be later than its end time"}
        require(instructor in course.qualifiedInstructors) { "Instructor is not qualified for this course" }
        require(instructor.freeFor(days, startTime, endTime, startedAt, endedAt, excludeRunId = id)) { "Instructor already has a course run at this time" }

        when (course) {
            !is LiveCourse if room != null -> error("Only live courses can have a room assignment.")
            is LiveCourse if room == null -> error("Live courses must have a room specified.")
            is LiveCourse if roomTaken(room!!, days, startTime, endTime, startedAt, endedAt, excludeRunId = id) -> error("This live room is already booked at this time")
        }
    }

}
package mas.finalproject.service

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime
import mas.finalproject.domain.course.CourseItem
import mas.finalproject.domain.instructor.InstructorItem
import mas.finalproject.domain.run.RunItem
import mas.finalproject.persistence.entities.CourseRun
import mas.finalproject.persistence.entities.course.Course
import mas.finalproject.persistence.entities.course.LiveCourse
import mas.finalproject.persistence.tables.courses.runs.CoursesRuns
import mas.finalproject.util.abbr
import mas.finalproject.util.fmt
import mas.finalproject.util.timesOverlap
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

fun listCourses(): List<CourseItem> = transaction {
    Course.all().map { CourseItem(it.id.value, it.title, it is LiveCourse, it.availability) }
}

fun getCourse(id: Int): CourseItem = transaction {
    val c = Course.findById(id) ?: error("Course $id not found")
    CourseItem(c.id.value, c.title, c is LiveCourse, c.availability)
}

fun getRunsForCourse(courseId: Int): List<RunItem> = transaction {
    val course = Course.findById(courseId) ?: return@transaction emptyList()

    course.courseRuns.map { run ->
        val dateRange = "${run.startedAt.fmt()} – ${run.endedAt?.fmt() ?: "?"}"
        val daysLine = run.days.joinToString(", ") { it.abbr() }
        val timeRange = "${run.startTime.fmt()}–${run.endTime.fmt()}"

        RunItem(
            id = run.id.value,
            dateRange = dateRange,
            status = run.status,
            scheduleLabel = "$daysLine · $timeRange · ${run.instructor.user.name}"
        )
    }
}

fun getQualifiedInstructors(courseId: Int): List<InstructorItem> = transaction {
    val course = Course.findById(courseId) ?: return@transaction emptyList()
    course.qualifiedInstructors.map { InstructorItem(it.id.value, it.user.name) }
}

fun freeInstructorsFor(
    courseId: Int,
    days: List<DayOfWeek>,
    startTime: LocalTime,
    endTime: LocalTime
): List<InstructorItem> = transaction {
    val course = Course.findById(courseId) ?: return@transaction emptyList()
    course.qualifiedInstructors
        .filter { instructor ->
            instructor.coursesRuns.none { run ->
                run.status in CourseRun.ACTIVE_STATUSES &&
                days.intersect(run.days.toSet()).isNotEmpty() &&
                timesOverlap(startTime, endTime, run.startTime, run.endTime)
            }
        }
        .map { InstructorItem(it.id.value, it.user.name) }
}

fun isRoomTaken(room: String, days: List<DayOfWeek>, startTime: LocalTime, endTime: LocalTime): Boolean = transaction {
    CourseRun.find { CoursesRuns.room eq room }.any { run ->
        run.status in CourseRun.ACTIVE_STATUSES &&
        days.intersect(run.days.toSet()).isNotEmpty() &&
        timesOverlap(startTime, endTime, run.startTime, run.endTime)
    }
}

